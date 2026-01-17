package com.rabbitholecapital.renkotrend.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SymbolMetaDataCollection {

    private List<SymbolMetaData> contracts = new ArrayList<>();

}
