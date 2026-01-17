package com.rabbitholecapital.renkotrend.model.message;

import lombok.Data;

@Data
public class SymbolSubscriptionMessage implements Message {

    private String schema;
    private String sTypeIn;
    private String symbol;

    public SymbolSubscriptionMessage(String schema, String sTypeIn, String symbol) {
        this.schema = schema;
        this.sTypeIn = sTypeIn;
        this.symbol = symbol;
    }

    public String getMessage() {
        return "schema=" + this.getSchema() + "|stype_in=" + this.getSTypeIn() + "|symbols=" + this.getSymbol() + "\n";
    }

    @Override
    public String toString() {
        return "SymbolSubscription{" +
                "schema='" + schema + '\'' +
                ", stypeIn='" + sTypeIn + '\'' +
                ", symbol='" + symbol + '\'' +
                '}';
    }

}
