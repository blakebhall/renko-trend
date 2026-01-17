package com.rabbitholecapital.renkotrend.manager;

import com.rabbitholecapital.renkotrend.model.Security;
import com.rabbitholecapital.renkotrend.model.Trade;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class SecurityManager {

    private static volatile SecurityManager instance;
    private Map<String, Security> securities;
    private List<Trade> trades;

    private SecurityManager() {
        if (instance != null) {
            throw new RuntimeException("Use getInstance() to get the single instance.");
        }
        this.securities = new HashMap<>();
        this.trades = new ArrayList<>();
    }

    public static SecurityManager getInstance() {
        if (instance == null) { // First check
            synchronized (SecurityManager.class) { // Synchronize for thread safety
                if (instance == null) { // Second check (double-checked locking)
                    instance = new SecurityManager();
                }
            }
        }
        return instance;
    }

    public Map<String, Security> getSecurities() {
        return securities;
    }

    public void addSecurity(String symbol, Security security) {
        this.securities.put(symbol, security);
    }

    public void addTrades(List<Trade> trades) {
        this.trades.addAll(trades);
    }
}
