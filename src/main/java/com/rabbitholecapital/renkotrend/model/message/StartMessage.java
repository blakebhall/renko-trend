package com.rabbitholecapital.renkotrend.model.message;

import lombok.Data;

@Data
public class StartMessage implements Message {

    @Override
    public String getMessage() {
        return "start_session=1\n";
    }

}
