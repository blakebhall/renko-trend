package com.rabbitholecapital.renkotrend.sierra.utility;

import java.io.BufferedReader;
import java.io.IOException;

public class SierraUtils {

    public static String readLine(BufferedReader buff) throws IOException {
        int c = buff.read();
        // if EOF
        if (c == -1){
            return null;
        }
        StringBuilder builder = new StringBuilder("");
        // Check if new line or EOF
        while (c != -1 && c != 0){
            builder.append((char) c);
            c = buff.read();
        }
        return builder.toString();
    }

}
