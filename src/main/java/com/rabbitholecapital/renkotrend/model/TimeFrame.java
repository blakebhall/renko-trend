package com.rabbitholecapital.renkotrend.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum TimeFrame {

    MONTHLY, WEEKLY, DAILY, FOUR_HOUR, ONE_HOUR, THIRTY_MIN, FIFTEEN_MIN, FIVE_MIN, ONE_MIN;

    private static final List<TimeFrame> VALUES = new ArrayList<>();

    public static TimeFrame previous(TimeFrame timeFrame) {
        if(VALUES.isEmpty()) {
            Collections.addAll(VALUES, TimeFrame.values());
        }
        int previousIndex = VALUES.indexOf(timeFrame);
        return previousIndex > 0 ? VALUES.get(previousIndex - 1) : null;
    }
}
