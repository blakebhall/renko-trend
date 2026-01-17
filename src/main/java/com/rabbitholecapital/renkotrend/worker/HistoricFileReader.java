package com.rabbitholecapital.renkotrend.worker;

import com.github.luben.zstd.ZstdInputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rabbitholecapital.renkotrend.adapter.ZonedDateTimeUtcAdapter;
import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import com.rabbitholecapital.renkotrend.model.*;
import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import com.rabbitholecapital.renkotrend.model.dto.TradesDTO;
import com.rabbitholecapital.renkotrend.service.MarketDataService;
import com.rabbitholecapital.renkotrend.service.StrategyService;
import com.rabbitholecapital.renkotrend.service.TradeService;
import com.rabbitholecapital.renkotrend.util.ContractUtil;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import com.rabbitholecapital.renkotrend.util.FileWriterUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//@Component
@Slf4j
public class HistoricFileReader {

    private List<String> filesToIgnore = List.of("condition.json", "metadata.json", "manifest.json", "symbology.json");
    private final MarketDataService marketDataService;
    private final StrategyService strategyService;
    private final TradeService tradeService;

    public HistoricFileReader(MarketDataService marketDataService, StrategyService strategyService, TradeService tradeService) {
        this.tradeService = tradeService;
        this.marketDataService = marketDataService;
        this.strategyService = strategyService;
        List<Path> filePaths = null;
        try {
//            filePaths = listFiles("/Users/blake.hall/source/data/market-data/NQ-Limited");
//            filePaths = listFiles("/Users/blake.hall/source/data/market-data/NQ");
            filePaths = listFiles("/Users/blake.hall/source/data/bulk-data-raw/GLBX-20251028-CUEG7G8D4W");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        readFiles(filePaths);
        printTradeManifest();
    }

    public static List<Path> listFiles(String directoryPath) throws IOException {
        List<Path> fileList = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(directoryPath))) {
            for (Path entry : stream) {
                if (Files.isRegularFile(entry)) {
                    fileList.add(entry);
                }
            }
        }
        return fileList;
    }

    public boolean validateSymbol(Path entry) {
        String fileName = entry.getFileName().toString();
        if(!fileName.contains("json.zst")) {
            return false;
        }
        String dateString = fileName.substring(10, 18);
        ZonedDateTime fileDate = DateUtil.parseFileDate(dateString);

        String contractSymbol = ContractUtil.getContractByDate(fileDate, "NQ");

        return fileName.contains(contractSymbol + ".json");
    }

    public void readFiles(List<Path> filePaths) {
        log.atInfo().log("Starting Historic File Read");

        for(Path path : filePaths) {
            if(!validateSymbol(path)) {
                log.atInfo().log("Skipping File: " + path.toString());
                continue;
            }

            try {
                readFile(path.toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        log.atInfo().log("Historic File Read Complete");
    }

    private void readFile(String filenameWithPath) throws IOException {
        if(!Files.exists(Path.of(filenameWithPath))) {
            return;
        }
        log.atInfo().log("Processing File: " + filenameWithPath);
        InputStream compressedStream = new FileInputStream(filenameWithPath);
        InputStream decompressedStream = new ZstdInputStream(compressedStream);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(decompressedStream));
        String line;
        Gson gson = new Gson();
        String securitySymbol = null;

        while ((line = bufferedReader.readLine()) != null) {
            if(line.startsWith("date") || line.startsWith("time")) {
                continue;
            }
            HistoricalCandleDTO historicalCandleDTO = gson.fromJson(line, HistoricalCandleDTO.class);
            if(!Objects.equals(historicalCandleDTO.getSymbol(), "NQZ5")) {
                continue;
            }
            marketDataService.processCandle(historicalCandleDTO);
            strategyService.evaluate(historicalCandleDTO);
            tradeService.process(historicalCandleDTO);
            securitySymbol = historicalCandleDTO.getSymbol();
        }
        log.atInfo().log("Candles Processed for: " + filenameWithPath);
        printTradeDetails(securitySymbol);
        marketDataService.clearSecurities();
    }

    private void printTradeDetails(String securitySymbol) {
        if(securitySymbol == null) {
            return;
        }
        Security security = SecurityManager.getInstance().getSecurities().get(securitySymbol);
        if(security.getOldTrades() != null && !security.getOldTrades().isEmpty()) {
            SecurityManager.getInstance().addTrades(security.getOldTrades());
        }
        String fileOutputDirectory = "/Users/blake.hall/source/data/backtest-outputs/one-candle-gap/";
        String fileDateString = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen());
        String fileNameWithPath = fileOutputDirectory + securitySymbol + "_" + fileDateString + "_trades.json";
        TradesDTO tradesDTO = new TradesDTO();
        tradesDTO.setTrades(security.getOldTrades());
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(ZonedDateTime.class, new ZonedDateTimeUtcAdapter())
                .setPrettyPrinting()
                .create();
        String tradesString = gson.toJson(tradesDTO);
        FileWriterUtil.writeFile(fileNameWithPath, tradesString);
        log.atInfo().log("Trades Written to: " + fileNameWithPath);

    }

    private void printTradeManifest() {
        List<Trade> allTrades = SecurityManager.getInstance().getTrades();
//        allTrades.sort(Comparator.comparing(Trade::getOpenDateTime));
        String fileOutputDirectory = "/Users/blake.hall/source/data/backtest-outputs/one-candle-gap/";
        String securitySymbol = allTrades.get(0).getSymbol();
        String fileNameWithPath = fileOutputDirectory + securitySymbol + "_" + "trades.csv";
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("symbol, openDateTimeDetected, openDateTime, closeDateTime, openPrice, closePrice, targetPrice, stopLoss, tradeDirection, tradeStatus, ProfitLoss, GapSize, Win");

        for(Trade trade : allTrades) {
            stringBuilder.append("\n");
            stringBuilder.append(trade.getSymbol()).append(", ");
            stringBuilder.append(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(trade.getDetectionDate())).append(", ");
            if(trade.getOpenDateTime() != null) {
                stringBuilder.append(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(trade.getOpenDateTime())).append(", ");
            } else {
                stringBuilder.append("null").append(", ");
            }
            if(trade.getClosedDateTime() != null) {
                stringBuilder.append(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(trade.getClosedDateTime())).append(", ");
            } else {
                stringBuilder.append("null").append(", ");
            }
            stringBuilder.append(trade.getOpenPrice()).append(", ");
            stringBuilder.append(trade.getClosedPrice()).append(", ");
            stringBuilder.append(trade.getTargetPrice()).append(", ");
            stringBuilder.append(trade.getStopLossPrice()).append(", ");
            stringBuilder.append(trade.getTradeDirection()).append(", ");
            stringBuilder.append(trade.getTradeStatus()).append(", ");
            stringBuilder.append(trade.getProfitLoss()).append(", ");
            stringBuilder.append(trade.getGap()).append(", ");
            if(trade.getProfitLoss() > 0) {
                stringBuilder.append("1");
            } else {
                stringBuilder.append("0");
            }
        }
        FileWriterUtil.writeFile(fileNameWithPath, stringBuilder.toString());
        log.atInfo().log("Trade Manifest Written to: " + fileNameWithPath);

    }
}
