package com.rabbitholecapital.renkotrend.model.message;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.model.dto.HD;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SecurityDefinitionMessage {

    @SerializedName("hd")
    @Expose
    private HD hd;

    @SerializedName("stype_in_symbol")
    @Expose
    private String sTypeInSymbol;

    @SerializedName("stype_out_symbol")
    @Expose
    private String sTypeOutSymbol;

    @SerializedName("start_ts")
    @Expose
    private String startTs;

    @SerializedName("end_ts")
    @Expose
    private String endTs;

    @SerializedName("ts_out")
    @Expose
    private String tsOut;

}
