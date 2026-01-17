package com.rabbitholecapital.renkotrend.thread;

import com.rabbitholecapital.renkotrend.component.MarketFeedManager;
import com.rabbitholecapital.renkotrend.exception.HeartbeatException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.net.Socket;
import java.time.ZonedDateTime;

@Data
@Slf4j
public class HeartbeatThread extends Thread {

    private Socket socket;
    private Boolean runThread = true;
    private Integer seconds = 20;

    public HeartbeatThread(Socket socket) {
        super();
        this.socket = socket;
        log.info("Starting Heartbeat Monitoring");
    }

    @Override
    public void run() {
        try {
            runThreadLoop();
        } catch (HeartbeatException e) {
            e.printStackTrace();
        }
    }

    private void runThreadLoop() throws HeartbeatException {
        while(this.runThread) {
            ZonedDateTime checkpointDateTime = ZonedDateTime.now().minusSeconds(20);
            log.info("Heartbeat: " + MarketFeedManager.LAST_HEARTBEAT_DATETIME + ", Checkpoint: " + checkpointDateTime);
            if(MarketFeedManager.LAST_HEARTBEAT_DATETIME.isBefore(checkpointDateTime)) {
                log.info("Heartbeat failure, restarting Socket Connection");
                throw new HeartbeatException("Heartbeat was older than " + this.seconds + " " + "Heartbeat: " + MarketFeedManager.LAST_HEARTBEAT_DATETIME + ", Checkpoint: " + checkpointDateTime);
            }

            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
