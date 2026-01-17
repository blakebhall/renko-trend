package com.rabbitholecapital.renkotrend.socket;

import com.google.gson.Gson;
import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.model.SierraTrade;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Iterator;
import java.util.Map;

public class TradeBridgeToSierraChartSocket extends Thread {

    private SocketConnection sierraChartSocketConnection;

    public TradeBridgeToSierraChartSocket(SocketConnection sierraChartSocketConnection) {
        this.sierraChartSocketConnection = sierraChartSocketConnection;
    }

    @Override
    public void run() {
        super.run();

        OutputStream sierraChartOutputStream = null;
        Gson gson = new Gson();

        String request;
        byte[] messageBytes;
        ByteBuffer messageByteBuffer;

        while(true){

            try{
                sierraChartOutputStream = this.sierraChartSocketConnection.getSocket().getOutputStream();

                synchronized(RabbitHoleSierraChartTradeBridge.TRADE_MANAGER){

                    for(Map.Entry<String, SierraTrade> sierraTradeEntry : RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingTradeLegDTOList().entrySet()){
                        SierraTrade sierraTrade = sierraTradeEntry.getValue();

                        Instant instant = Instant.now();

                        //loop through all the trade legs and send them to sierra chart

                        if(sierraTrade.getTradeLeg() != null && sierraTrade.getTradeLeg().submitTrade()){
                            request = gson.toJson(sierraTrade.getTradeLeg());
                            sierraTrade.getTradeLeg().setLastSubmissionDateTime(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));

                            messageBytes = new byte[(request.getBytes().length) + 1];
                            messageByteBuffer = ByteBuffer.wrap(messageBytes);
                            messageByteBuffer.put(request.getBytes());

                            sierraChartOutputStream.write(messageByteBuffer.array());
                            sierraChartOutputStream.flush();
                            System.out.println("Sent Trade Leg Order (Single Order) Message to Sierra Chart: " + request);
                        }

                        if(sierraTrade.getStopLoss() != null && sierraTrade.getStopLoss().submitTrade()){
                            request = gson.toJson(sierraTrade.getStopLoss());
                            sierraTrade.getStopLoss().setLastSubmissionDateTime(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));

                            messageBytes = new byte[(request.getBytes().length) + 1];
                            messageByteBuffer = ByteBuffer.wrap(messageBytes);
                            messageByteBuffer.put(request.getBytes());

                            sierraChartOutputStream.write(messageByteBuffer.array());
                            sierraChartOutputStream.flush();
                            System.out.println("Sent Stop Loss Order (Single Order) Message to Sierra Chart: " + request);
                        }

                        if(sierraTrade.getCloseTradeLeg() != null && sierraTrade.getCloseTradeLeg().submitTrade()){
                            request = gson.toJson(sierraTrade.getCloseTradeLeg());
                            sierraTrade.getCloseTradeLeg().setLastSubmissionDateTime(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));

                            messageBytes = new byte[(request.getBytes().length) + 1];
                            messageByteBuffer = ByteBuffer.wrap(messageBytes);
                            messageByteBuffer.put(request.getBytes());

                            sierraChartOutputStream.write(messageByteBuffer.array());
                            sierraChartOutputStream.flush();
                            System.out.println("Sent Trade Leg Close (Single Order) Message to Sierra Chart: " + request);
                        }


                        if(sierraTrade.getSubmitNewOCOOrderDTO() != null && sierraTrade.getSubmitNewOCOOrderDTO().submitTrade()){
                            request = gson.toJson(sierraTrade.getSubmitNewOCOOrderDTO());
                            sierraTrade.getSubmitNewOCOOrderDTO().setLastSubmissionDateTime(ZonedDateTime.ofInstant(instant, ZoneOffset.UTC));

                            messageBytes = new byte[(request.getBytes().length) + 1];
                            messageByteBuffer = ByteBuffer.wrap(messageBytes);
                            messageByteBuffer.put(request.getBytes());

                            sierraChartOutputStream.write(messageByteBuffer.array());
                            sierraChartOutputStream.flush();
                            System.out.println("Sent OCO Trade Message to Sierra Chart: " + request);
                        }


                    }

                    Iterator<Object> iterator = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getMessagesToSendToSierraChart().iterator();
                    while (iterator.hasNext()) {
                        Object object = iterator.next();

                        request = gson.toJson(object);
                        messageBytes = new byte[(request.getBytes().length) + 1];
                        messageByteBuffer = ByteBuffer.wrap(messageBytes);
                        messageByteBuffer.put(request.getBytes());

                        sierraChartOutputStream.write(messageByteBuffer.array());
                        sierraChartOutputStream.flush();
                        System.out.println("Sent Object to Sierra Chart: " + request);

                        iterator.remove();
                    }

                }



            } catch (IOException e) {
                e.printStackTrace();
            }


        }

    }
}
