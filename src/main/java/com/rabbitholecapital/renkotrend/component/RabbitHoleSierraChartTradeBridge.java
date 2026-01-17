package com.rabbitholecapital.renkotrend.component;


import com.rabbitholecapital.renkotrend.model.TradeManager;
import com.rabbitholecapital.renkotrend.sierra.LoginRequest;
import com.rabbitholecapital.renkotrend.socket.SierraChartToRabbitHoleTrader;
import com.rabbitholecapital.renkotrend.socket.SocketConnection;
import com.rabbitholecapital.renkotrend.socket.TradeBridgeToSierraChartSocket;
import com.rabbitholecapital.renkotrend.thread.CalculateTradeLegThread;
import com.rabbitholecapital.renkotrend.thread.ProcessClosedTradeThread;
import com.rabbitholecapital.renkotrend.thread.SocketHeartbeatThread;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class RabbitHoleSierraChartTradeBridge extends Thread{

    public static Integer NUMBER_OF_CONTRACTS = 1;
    public static String RABBIT_HOLE_TRADER_ENDPOINT = "";
    public static String BROKERAGE_ACCOUNT_NUMBER = "23064254";
    public static boolean SEND_TRADES_TO_SIERRA_CHART = true;

    public static volatile TradeManager TRADE_MANAGER = new TradeManager();

    public static boolean LOGGED_IN = false;



    public RabbitHoleSierraChartTradeBridge() {
    }

    @Override
    public void run() {

        log.info("Starting up SierraChart Trade Bridge...");
        SocketConnection sierraChartSocket = null;
        SocketConnection rabbitHoleTraderSocket = null;

        try {
            sierraChartSocket = new SocketConnection("127.0.0.1", 11099);

            LoginRequest sierraChartLoginRequest = new LoginRequest(sierraChartSocket.getSocket());
            boolean loggedInSierraChart = sierraChartLoginRequest.login();


            //TODO: need to make multiple attempts if the login is rejected


            SocketHeartbeatThread sierraChartSocketHeartbeatThread = new SocketHeartbeatThread(sierraChartSocket);
            sierraChartSocketHeartbeatThread.start();

            SierraChartToRabbitHoleTrader sierraChartToRabbitHoleTrader = new SierraChartToRabbitHoleTrader(sierraChartSocket);
            sierraChartToRabbitHoleTrader.start();

            TradeBridgeToSierraChartSocket tradeBridgeToSierraChartSocket = new TradeBridgeToSierraChartSocket(sierraChartSocket);
            tradeBridgeToSierraChartSocket.start();

            CalculateTradeLegThread calculateTradeLegThread = new CalculateTradeLegThread();
            calculateTradeLegThread.start();

            ProcessClosedTradeThread processClosedTradeThread = new ProcessClosedTradeThread(sierraChartSocket);
            processClosedTradeThread.start();

//            TradeMonkeyTestingThread tradeMonkeyTestingThread = new TradeMonkeyTestingThread();
//            tradeMonkeyTestingThread.start();


            while(true){
//                System.out.println("Server Running...");
                Thread.sleep(15*1000);

                //TODO: add logic to reconnect disconnected sockets
                //TODO: add logic to report all things are good to RabbitHoleTrader.com

            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

    }

}
