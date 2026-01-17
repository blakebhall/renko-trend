package com.rabbitholecapital.renkotrend.sierra;

import com.google.gson.Gson;
import com.rabbitholecapital.renkotrend.sierra.dto.LoginResponse;
import com.rabbitholecapital.renkotrend.sierra.utility.SierraUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Data
@Slf4j
public class LoginRequest {

    private Socket socket;
    private String username;
    private String password;
    private int retryCount = 0;
    private int maxRetry = 5;

    public LoginRequest(Socket socket) {
        this.socket = socket;
    }


    public boolean login() throws IOException {
        boolean loggedIn = false;
        this.retryCount++;

        InputStreamReader inputStreamReader = new InputStreamReader(this.getSocket().getInputStream(),"UTF-8");
        BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

        String loginRequestString = "{\"Type\":1,\"HeartbeatIntervalInSeconds\":45\", \"ClientName\": \"Rabbit Hole Capital\" }";
        byte[] loginRequestBytes = new byte[(loginRequestString.getBytes().length) + 1];
        ByteBuffer loginRequestBuffer = ByteBuffer.wrap(loginRequestBytes);
        loginRequestBuffer.put(loginRequestString.getBytes());

        log.info("Sending Login Request: " + ZonedDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")));

        this.getSocket().getOutputStream().write(loginRequestBuffer.array());
        this.getSocket().getOutputStream().flush();

        String line = SierraUtils.readLine(bufferedReader);

        Gson gson = new Gson();
        LoginResponse loginResponse = gson.fromJson(line, LoginResponse.class);

        if(loginResponse.getResult().equals(1)){
            log.info("Logged in to Sierra Chart: " + ZonedDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")));
            loggedIn = true;
        }else{
            if(this.retryCount <= this.maxRetry){
                login();
            }else{
                log.error("Unable to Connect to Sierra Chart");
            }
        }
        return loggedIn;
    }

}
