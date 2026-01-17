package com.rabbitholecapital.renkotrend.model.message;

import com.google.common.hash.Hashing;
import lombok.Data;

import java.nio.charset.StandardCharsets;

@Data
public class AuthenticationMessage implements Message{

    private String dataset;
    private String apiKey;
    private String cram;

    public AuthenticationMessage(String dataset, String apiKey, String cramRaw) {
        this.dataset = dataset;
        this.apiKey = apiKey;
        this.cram = cramRaw.replace("cram=", "");
    }

    @Override
    public String getMessage() {
        String cramResponse = this.getCram() + "|" + this.getApiKey();
        String cramHash = Hashing.sha256().hashString(cramResponse, StandardCharsets.UTF_8).toString();
        String cramAuthValue = "auth=" + cramHash + "-" + this.getApiKey().substring(this.getApiKey().length() - 5) + "|dataset=" + this.getDataset()
                + "|encoding=json|ts_out=1\n";
        return cramAuthValue;
    }
}
