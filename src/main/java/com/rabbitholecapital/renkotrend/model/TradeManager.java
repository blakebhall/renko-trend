package com.rabbitholecapital.renkotrend.model;

import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.model.dto.OrderUpdateDTO;
import com.rabbitholecapital.renkotrend.model.dto.RabbitHoleTradeDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
public class TradeManager {

    private final Set<BrokerageAccount> brokerageAccounts = new HashSet<>();
    private final Map<String, RabbitHoleTradeDTO> activeRabbitHoleTradeDTOS = new HashMap<>();
    private final Map<String, RabbitHoleTradeDTO> pendingCloseRabbitHoleTradeDTOS = new HashMap<>();
    private final Map<String, RabbitHoleTradeDTO> closedRabbitHoleTradeDTOS = new HashMap<>();
    private final Map<String, SierraTrade> pendingTradeLegDTOList = new HashMap<>();
    private final Map<String, SierraTrade> filledTradeLegDTOList = new HashMap<>();
    private final List<Object> messagesToSendToSierraChart = new ArrayList<>();
    private RabbitHoleTradeDTO currentTrade;

    public TradeManager() {
    }

    public synchronized Map<String, SierraTrade> getPendingTradeLegDTOList() {
        return this.pendingTradeLegDTOList;
    }

    public synchronized void addSierraTradeToPendingTradeLegDTOList(SierraTrade sierraTrade) {
        this.pendingTradeLegDTOList.put(sierraTrade.getUuid(), sierraTrade);
    }

    public synchronized void removeSierraTradeToPendingTradeLegDTOList(SierraTrade sierraTrade) {
        this.pendingTradeLegDTOList.remove(sierraTrade.getUuid());
    }

    public synchronized Map<String, SierraTrade> getFilledTradeLegDTOList() {
        return this.filledTradeLegDTOList;
    }

    public synchronized void addSierraTradeToFilledTradeLegDTOList(SierraTrade sierraTrade) {
        this.filledTradeLegDTOList.put(sierraTrade.getUuid(), sierraTrade);
    }

    public synchronized void removeSierraTradeToFilledTradeLegDTOList(SierraTrade sierraTrade) {
        this.filledTradeLegDTOList.remove(sierraTrade);
    }

    public synchronized Set<BrokerageAccount> getBrokerageAccounts() {
        return this.brokerageAccounts;
    }

    public synchronized void addBrokerageAccount(BrokerageAccount brokerageAccount){
        this.brokerageAccounts.add(brokerageAccount);
    }

    public synchronized void removeBrokerageAccount(BrokerageAccount brokerageAccount){
        this.brokerageAccounts.remove(brokerageAccount);
    }

    public synchronized Map<String, RabbitHoleTradeDTO> getActiveRabbitHoleTradeDTOS(){
        return this.activeRabbitHoleTradeDTOS;
    }

    public synchronized RabbitHoleTradeDTO getActiveRabbitHoleTradeDTO(String key){
        if(this.activeRabbitHoleTradeDTOS.containsKey(key)) {
            return this.activeRabbitHoleTradeDTOS.get(key);
        }
        return null;
    }

    public synchronized void addActiveRabbitHoleTradeDTO(RabbitHoleTradeDTO rabbitHoleTradeDTO){
        boolean containsKey = this.activeRabbitHoleTradeDTOS.containsKey(rabbitHoleTradeDTO.getUuid());
        if(!containsKey){
            this.activeRabbitHoleTradeDTOS.put(rabbitHoleTradeDTO.getUuid(), rabbitHoleTradeDTO);
        }else{
            this.activeRabbitHoleTradeDTOS.get(rabbitHoleTradeDTO.getUuid()).compareAndUpdate(rabbitHoleTradeDTO);
        }

    }

    public synchronized void removeActiveRabbitHoleTradeDTO(RabbitHoleTradeDTO rabbitHoleTradeDTO){
        this.activeRabbitHoleTradeDTOS.remove(rabbitHoleTradeDTO.getUuid());
    }

    public synchronized Map<String, RabbitHoleTradeDTO> getPendingCloseRabbitHoleTradeDTOS(){
        return this.pendingCloseRabbitHoleTradeDTOS;
    }

    public synchronized void addPendingCloseRabbitHoleTradeDTO(RabbitHoleTradeDTO rabbitHoleTradeDTO){
        //if we don't know about the trade we dont need to worry about closing it
        boolean containsKey = this.pendingCloseRabbitHoleTradeDTOS.containsKey(rabbitHoleTradeDTO.getUuid());
        if(!containsKey){
            RabbitHoleTradeDTO currentActiveTrade = this.activeRabbitHoleTradeDTOS.get(rabbitHoleTradeDTO.getUuid());
            if(currentActiveTrade != null){
                currentActiveTrade.compareAndUpdate(rabbitHoleTradeDTO);
                this.pendingCloseRabbitHoleTradeDTOS.put(rabbitHoleTradeDTO.getUuid(), currentActiveTrade);
                log.atInfo().log("Adding Trade to Pending Closing trade {}", rabbitHoleTradeDTO.getUuid());
            }
        }else{
            this.pendingCloseRabbitHoleTradeDTOS.get(rabbitHoleTradeDTO.getUuid()).compareAndUpdate(rabbitHoleTradeDTO);
        }
    }

    public synchronized void removePendingCloseRabbitHoleTradeDTO(RabbitHoleTradeDTO rabbitHoleTradeDTO){
        this.pendingCloseRabbitHoleTradeDTOS.remove(rabbitHoleTradeDTO.getUuid());
    }

    public synchronized Map<String, RabbitHoleTradeDTO> getClosedRabbitHoleTradeDTOS(){
        return this.closedRabbitHoleTradeDTOS;
    }

    public synchronized void addClosedRabbitHoleTradeDTO(RabbitHoleTradeDTO rabbitHoleTradeDTO){
        this.closedRabbitHoleTradeDTOS.put(rabbitHoleTradeDTO.getUuid(), rabbitHoleTradeDTO);
    }

    public synchronized void removeClosedRabbitHoleTradeDTO(RabbitHoleTradeDTO rabbitHoleTradeDTO){
        this.closedRabbitHoleTradeDTOS.remove(rabbitHoleTradeDTO);
    }

    public synchronized void updateTradeLegListFromSierraChart(OrderUpdateDTO orderUpdateDTO){
        //find the trade that has been filled and move the SierraTrade to
        SierraTrade sierraTradeToUpdate = null;
        SierraTrade sierraTradeClosedToUpdate = null;
        for(Map.Entry<String, SierraTrade> sierraTradeEntry : RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingTradeLegDTOList().entrySet()){

            SierraTrade sierraTrade = sierraTradeEntry.getValue();

            if(sierraTrade.getTradeLeg() != null && sierraTrade.getTradeLeg().getClientOrderId().equals(orderUpdateDTO.getClientOrderId())){
                sierraTrade.getTradeLeg().setOrderStatus(orderUpdateDTO.getOrderStatus());

                if(orderUpdateDTO.getServerOrderID() != null && !orderUpdateDTO.getServerOrderID().isEmpty()){
                    sierraTrade.getTradeLeg().setServerOrderId(orderUpdateDTO.getServerOrderID());
                }

                if(sierraTrade.getTradeLeg().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__FILLED) || sierraTrade.getTradeLeg().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__CANCELLED)){
                    //if the order is filled or cancelled we will move it to the filled bucket
                    log.atInfo().log("Order {} is filled or cancelled", sierraTrade.getTradeLeg().getClientOrderId());
                    addSierraTradeToFilledTradeLegDTOList(sierraTrade);
                    sierraTradeToUpdate = sierraTrade;
                }

            }

            if(sierraTrade.getStopLoss() != null && sierraTrade.getStopLoss().getClientOrderId().equals(orderUpdateDTO.getClientOrderId())){
                sierraTrade.getStopLoss().setOrderStatus(orderUpdateDTO.getOrderStatus());

                if(orderUpdateDTO.getServerOrderID() != null && !orderUpdateDTO.getServerOrderID().isEmpty()){
                    sierraTrade.getStopLoss().setServerOrderId(orderUpdateDTO.getServerOrderID());
                }

            }

            if(sierraTrade.getCloseTradeLeg() != null && sierraTrade.getCloseTradeLeg().getClientOrderId().equals(orderUpdateDTO.getClientOrderId())){
                sierraTrade.getCloseTradeLeg().setOrderStatus(orderUpdateDTO.getOrderStatus());

                if(orderUpdateDTO.getServerOrderID() != null && !orderUpdateDTO.getServerOrderID().isEmpty()){
                    sierraTrade.getCloseTradeLeg().setServerOrderId(orderUpdateDTO.getServerOrderID());
                }

                if(sierraTrade.getCloseTradeLeg().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__FILLED) || sierraTrade.getCloseTradeLeg().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__CANCELLED)){
                    //if the order is filled or cancelled we will move it to the filled bucket
                    addSierraTradeToFilledTradeLegDTOList(sierraTrade);
                    sierraTradeClosedToUpdate = sierraTrade;
                }

            }

        }
        //this has to be outside the loop so we don't cause a ConcurrentModificationException
        if(sierraTradeToUpdate != null){
            removeSierraTradeToPendingTradeLegDTOList(sierraTradeToUpdate);
        }
        if(sierraTradeClosedToUpdate != null){
            removeSierraTradeToPendingTradeLegDTOList(sierraTradeClosedToUpdate);
        }


        for(Map.Entry<String, SierraTrade> sierraTradeEntry : RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getFilledTradeLegDTOList().entrySet()){

            SierraTrade sierraTrade = sierraTradeEntry.getValue();

            if(sierraTrade.getTradeLeg() != null && sierraTrade.getTradeLeg().getClientOrderId().equals(orderUpdateDTO.getClientOrderId())){
                sierraTrade.getTradeLeg().setOrderStatus(orderUpdateDTO.getOrderStatus());

                if(orderUpdateDTO.getServerOrderID() != null && !orderUpdateDTO.getServerOrderID().isEmpty()){
                    sierraTrade.getTradeLeg().setServerOrderId(orderUpdateDTO.getServerOrderID());
                }
            }

            if(sierraTrade.getStopLoss() != null && sierraTrade.getStopLoss().getClientOrderId().equals(orderUpdateDTO.getClientOrderId())){
                sierraTrade.getStopLoss().setOrderStatus(orderUpdateDTO.getOrderStatus());

                if(orderUpdateDTO.getServerOrderID() != null && !orderUpdateDTO.getServerOrderID().isEmpty()){
                    sierraTrade.getStopLoss().setServerOrderId(orderUpdateDTO.getServerOrderID());
                }
            }

            if(sierraTrade.getCloseTradeLeg() != null && sierraTrade.getCloseTradeLeg().getClientOrderId().equals(orderUpdateDTO.getClientOrderId())){
                sierraTrade.getCloseTradeLeg().setOrderStatus(orderUpdateDTO.getOrderStatus());

                if(orderUpdateDTO.getServerOrderID() != null && !orderUpdateDTO.getServerOrderID().isEmpty()){
                    sierraTrade.getCloseTradeLeg().setServerOrderId(orderUpdateDTO.getServerOrderID());
                }
            }
        }
    }

    public synchronized List<Object> getMessagesToSendToSierraChart() {
        return messagesToSendToSierraChart;
    }

    public synchronized void addMessagesToSendToSierraChart(Object messagesToSendToSierraChart) {
        this.messagesToSendToSierraChart.add(messagesToSendToSierraChart);
    }

    public synchronized RabbitHoleTradeDTO getCurrentTrade() {
        return currentTrade;
    }

    public synchronized void setCurrentTrade(RabbitHoleTradeDTO currentTrade) {
        this.currentTrade = currentTrade;
    }
}
