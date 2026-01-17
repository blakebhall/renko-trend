package com.rabbitholecapital.renkotrend.thread;

import com.rabbitholecapital.renkotrend.socket.SocketConnection;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Date;

@Slf4j
public class SocketHeartbeatThread extends Thread {

    private SocketConnection socketConnection;

    public SocketHeartbeatThread(SocketConnection socketConnection) {
        this.socketConnection = socketConnection;
    }

    @Override
    public void run() {
        super.run();
        String heartBeatString = "{\"Type\":3,\"CurrentDateTime\":" + (int) (System.currentTimeMillis() / 1000L) + "} ";
        byte[] heartBeatBytes = new byte[(heartBeatString.getBytes().length) + 1];
        ByteBuffer heartBeatBuffer = ByteBuffer.wrap(heartBeatBytes);
        heartBeatBuffer.put(heartBeatString.getBytes());

        OutputStream outputStream = null;

        while(true){
            try {
                //we will keep alive after 45 seconds
                Thread.sleep(45000);
                if(socketConnection.getSocket().isClosed()){
                    return;
                }
                outputStream = socketConnection.getSocket().getOutputStream();
//                System.out.println(heartBeatString);
                log.atInfo().log("Sending SierraChart Heartbeat: " + new Date(System.currentTimeMillis()).toString());
                outputStream.write(heartBeatBuffer.array());
                outputStream.flush();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        }
    }
}
