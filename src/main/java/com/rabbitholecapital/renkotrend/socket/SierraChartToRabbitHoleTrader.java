package com.rabbitholecapital.renkotrend.socket;

import com.google.gson.Gson;
import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.model.dto.OrderUpdateDTO;
import com.rabbitholecapital.renkotrend.sierra.utility.SierraUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Slf4j
public class SierraChartToRabbitHoleTrader extends Thread {

    private SocketConnection sierraChartSocketConnection;

    public SierraChartToRabbitHoleTrader(SocketConnection sierraChartSocketConnection){
        this.sierraChartSocketConnection = sierraChartSocketConnection;
    }

    @Override
    public void run() {
        super.run();

        BufferedReader sierraChartBufferedReader = null;
        Gson gson = new Gson();

        while(true){
            try{
                sierraChartBufferedReader = new BufferedReader(new InputStreamReader(this.sierraChartSocketConnection.getSocket().getInputStream()));


                String line = SierraUtils.readLine(sierraChartBufferedReader);
                while(line != null){

                    if(line.length() > 11 && line.substring(0, 11).equals("{\"Type\":301")){
                        OrderUpdateDTO orderUpdateDTO = gson.fromJson(line, OrderUpdateDTO.class);
                        RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.updateTradeLegListFromSierraChart(orderUpdateDTO);

                    } else if(line.contains("\"Type\":3")) {
                        log.atInfo().log("Received SC Heartbeat Response: " + line);
                    } else {
                        log.atInfo().log("Received Unknown Response: " + line);
                    }

                    //TODO: DEAL WITH INCOMING MESSAGES


                    //this is the line that looks for more messages from Sierra Chart
                    line = SierraUtils.readLine(sierraChartBufferedReader);

                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }

    }
}
