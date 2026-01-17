package com.rabbitholecapital.renkotrend.model;

import com.rabbitholecapital.renkotrend.model.dto.TradeAccountResponseDTO;
import lombok.Data;

@Data
public class BrokerageAccount {

    private String accountNumber;
    private Double balance;
    private Double maximumMargin;
    private Integer maxNumberOfContracts;


    public BrokerageAccount() {
    }

    public static BrokerageAccount transformTradeAccountResponseDTOToBrokerageAccount(TradeAccountResponseDTO tradeAccountResponseDTO){
        BrokerageAccount brokerageAccount = new BrokerageAccount();
        //TODO: add logic to make to convert

        return  brokerageAccount;
    }
}
