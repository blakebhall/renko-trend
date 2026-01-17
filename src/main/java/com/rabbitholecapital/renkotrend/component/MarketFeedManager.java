package com.rabbitholecapital.renkotrend.component;

import com.github.luben.zstd.ZstdInputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rabbitholecapital.renkotrend.adapter.ZonedDateTimeUtcAdapter;
import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import com.rabbitholecapital.renkotrend.model.Security;
import com.rabbitholecapital.renkotrend.model.TimeFrame;
import com.rabbitholecapital.renkotrend.model.Trade;
import com.rabbitholecapital.renkotrend.model.dto.HD;
import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import com.rabbitholecapital.renkotrend.model.dto.TradesDTO;
import com.rabbitholecapital.renkotrend.model.message.*;
import com.rabbitholecapital.renkotrend.service.MarketDataService;
import com.rabbitholecapital.renkotrend.service.StrategyService;
import com.rabbitholecapital.renkotrend.service.TradeService;
import com.rabbitholecapital.renkotrend.thread.HeartbeatThread;
import com.rabbitholecapital.renkotrend.transformer.TickToHistoricCandleTransformer;
import com.rabbitholecapital.renkotrend.util.FileWriterUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.Socket;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Component
@Slf4j
public class MarketFeedManager {

    public static String apiKey;
    public static Map<String, SecurityDefinitionMessage> SECURITY_MAP = new HashMap<>();
    public static Map<Integer, SecurityDefinitionMessage> SECURITY_DEFINITION_MAP = new HashMap<>();

    private final MarketDataService marketDataService;
    private final StrategyService strategyService;
    private final TradeService tradeService;

    private Socket socket;
    private String dataset;
    private String datasetCode;
    private String hostname;
    private Integer port;
    private PrintWriter output;
    private BufferedReader input;
    private Gson gson;
    private Boolean keepListeningForMessages;
    private HeartbeatThread heartbeatThread;
    public static ZonedDateTime LAST_HEARTBEAT_DATETIME;


    public MarketFeedManager(@Value("${databento.apikey}") String apiKey, @Value("${databento.dataset}") String dataset, @Value("${databento.datasetCode}") String datasetCode,
                             @Value("${databento.hostname}") String hostname, @Value("${databento.port}") Integer port,
                             MarketDataService marketDataService, StrategyService strategyService, TradeService tradeService
    ) {
        this.marketDataService = marketDataService;
        this.strategyService = strategyService;
        this.tradeService = tradeService;
        this.apiKey = apiKey;
        this.dataset = dataset;
        this.datasetCode = datasetCode;
        this.hostname = hostname;
        this.port = port;
        this.gson = new Gson();
        this.keepListeningForMessages = true;

        RabbitHoleSierraChartTradeBridge rabbitHoleSierraChartTradeBridge = new RabbitHoleSierraChartTradeBridge();
        rabbitHoleSierraChartTradeBridge.start();

        log.info("Data Feed Starting Up");
        //TODO: build in retry logic if the socket fails, we also need to figure out heartbeat so that we can keep the socket connection open
        try {
            updateHeartbeatMessageTimeStamp();
//            this.heartbeatThread = new HeartbeatThread(this.socket);
//            this.heartbeatThread.start();
//            setupConnection();
            runLocalFileTest();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
//            try {
//                this.socket.close();
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
        }

    }

    public void setupConnection() throws IOException {
        this.socket = new Socket(this.getSocketUrl(), this.getPort());
        output = new PrintWriter(this.getSocket().getOutputStream(), true);
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        inboundMessageLoop(input);
    }

    public void resetConnection() throws IOException {
        this.socket.close();
    }

    public boolean initializeAuthentication() {
//        output.write();
        return false;
    }

    public void inboundMessageLoop(BufferedReader input) throws IOException {
        String inputLine;
        while ((inputLine = input.readLine()) != null && this.keepListeningForMessages) {
//            System.out.println(inputLine);
            handleMessage(inputLine);
        }
    }

    public String getSocketUrl() {
        return this.getDatasetCode() + "." + this.getHostname();
    }

    public void handleMessage(String message) {
        updateHeartbeatMessageTimeStamp();

        if(message.contains("\"rtype\":1")) {
            TickMessage tickMessage = gson.fromJson(message, TickMessage.class);
            if(tickMessage.getAction().equals("T")) {
                HistoricalCandleDTO historicalCandleDTO = new TickToHistoricCandleTransformer(tickMessage).transform();
                marketDataService.processCandle(historicalCandleDTO);
                strategyService.evaluate(historicalCandleDTO);
                tradeService.process(historicalCandleDTO);
//            fileService.saveMessageToFile(SECURITY_DEFINITION_MAP.get(tickMessage.getHd().getInstrumentId()).getSTypeInSymbol(), tickMessage.getHd().getDateTime(), message);
//                log.debug("Message Parsed received at: " + tickMessage.getDateReceived().toString());
            }


        } else if(message.contains("\"rtype\":22")) {
            SecurityDefinitionMessage securityDefinitionMessage = gson.fromJson(message, SecurityDefinitionMessage.class);
            if(!SECURITY_DEFINITION_MAP.containsKey(securityDefinitionMessage.getHd().getInstrumentId())) {
                SECURITY_DEFINITION_MAP.put(securityDefinitionMessage.getHd().getInstrumentId(), securityDefinitionMessage);
            }
            if(!SECURITY_MAP.containsKey(securityDefinitionMessage.getSTypeInSymbol())) {
                SECURITY_MAP.put(securityDefinitionMessage.getSTypeInSymbol(), securityDefinitionMessage);
            }
//            fileService.saveMessageToFile(securityDefinitionMessage.getSTypeOutSymbol(), securityDefinitionMessage.getHd().getDateTime(), message);
            log.info("Security Definition Message added to Map for InstrumentId: " + securityDefinitionMessage.getHd().getInstrumentId() + " Symbol: " + securityDefinitionMessage.getSTypeOutSymbol());
        } else if(message.substring(0,4).equals("cram")) {
            AuthenticationMessage authenticationMessage = new AuthenticationMessage(this.getDataset(), this.apiKey, message);
            String authMessageString = authenticationMessage.getMessage();
            log.info("Auth Message: " + authMessageString);
            output.write(authMessageString);
            output.flush();
        } else if(message.substring(0,9).equals("success=1")) {
            SymbolSubscriptionMessage subscriptionMessage = new SymbolSubscriptionMessage("mbp-1", "raw_symbol", "NQZ5");
            String subMessage = subscriptionMessage.getMessage();
            log.info("Subscription: " + subMessage);
            output.write(subMessage);
            output.write(new StartMessage().getMessage());
            output.flush();
        } else if(message.contains("\"rtype\":23")) {
            HeartbeatMessage heartbeatMessage = gson.fromJson(message, HeartbeatMessage.class);
            log.info("Heartbeat: " + heartbeatMessage.getDateReceived());
        }
    }

    private void updateHeartbeatMessageTimeStamp() {
        LAST_HEARTBEAT_DATETIME = ZonedDateTime.now();
    }

    private void runLocalFileTest() throws IOException {
//        String directoryToRun = "/Users/blake.hall/Documents/data-download/large-test";
        String directoryToRun = "/Users/blake.hall/source/data/market-data/NQ/mbp-1/";
        List<Path> listOfFiles = listFiles(directoryToRun);
        List<Trade> allTrades = new ArrayList<>();

        for(Path path : listOfFiles) {
            if(path.toString().contains(".DS_Store")) {
                continue;
            }
            String filenameWithPath = path.toString();
            log.atInfo().log("Starting Reading file: " + filenameWithPath);
            int startIndex = filenameWithPath.indexOf("mbp-1.");
            String symbol = filenameWithPath.substring(startIndex + 6, startIndex + 10);
            SecurityDefinitionMessage securityDefinitionMessage = new SecurityDefinitionMessage();
            InputStream compressedStream = new FileInputStream(filenameWithPath);
            InputStream decompressedStream = new ZstdInputStream(compressedStream);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(decompressedStream));
            //TODO: rework this so we can run many files through here

            String message = bufferedReader.readLine();
            if(message.contains("\"rtype\":1")) {
                TickMessage tickMessage = gson.fromJson(message, TickMessage.class);

                HD hd = new HD();
                hd.setInstrumentId(tickMessage.getHd().getInstrumentId());
                securityDefinitionMessage.setHd(hd);
                securityDefinitionMessage.setSTypeInSymbol(symbol);
                securityDefinitionMessage.setSTypeOutSymbol(symbol);

                if(!SECURITY_DEFINITION_MAP.containsKey(securityDefinitionMessage.getHd().getInstrumentId())) {
                    SECURITY_DEFINITION_MAP.put(securityDefinitionMessage.getHd().getInstrumentId(), securityDefinitionMessage);
                }
                if(!SECURITY_MAP.containsKey(securityDefinitionMessage.getSTypeInSymbol())) {
                    SECURITY_MAP.put(securityDefinitionMessage.getSTypeInSymbol(), securityDefinitionMessage);
                }
            }

            inboundMessageLoop(bufferedReader);
            bufferedReader.close();
            decompressedStream.close();
            compressedStream.close();
            log.info("File Read Complete for " + filenameWithPath);
            printTradeDetails(securityDefinitionMessage.getSTypeInSymbol());
            allTrades.addAll(SecurityManager.getInstance().getTrades());
            SecurityManager.getInstance().getSecurities().clear();
        }

        printTradeManifest(allTrades);
    }

    private void printTradeDetails(String securitySymbol) {
        Security security = com.rabbitholecapital.renkotrend.manager.SecurityManager.getInstance().getSecurities().get(securitySymbol);
        SecurityManager.getInstance().addTrades(security.getOldTrades());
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

    private void printTradeManifest(List<Trade> allTrades) {
//        allTrades.sort(Comparator.comparing(Trade::getOpenDateTime));
        String fileOutputDirectory = "/Users/blake.hall/source/data/backtest-outputs/one-candle-gap/";
        String securitySymbol = allTrades.get(0).getSymbol();
        String fileNameWithPath = fileOutputDirectory + securitySymbol + "_" + "trades.csv";
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("symbol, openDateTimeDetected, openDateTime, closeDateTime, openPrice, closePrice, targetPrice, stopLoss, tradeDirection, tradeStatus, ProfitLoss, GapSize, Win, Inverted");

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
            if(trade.isInverted()) {
                stringBuilder.append(", 1");
            } else {
                stringBuilder.append(", 0");
            }
        }
        FileWriterUtil.writeFile(fileNameWithPath, stringBuilder.toString());
        log.atInfo().log("Trade Manifest Written to: " + fileNameWithPath);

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

}
