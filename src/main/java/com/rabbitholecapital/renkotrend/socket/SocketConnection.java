package com.rabbitholecapital.renkotrend.socket;

import lombok.Data;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;

@Data
public class SocketConnection {

    private Socket socket;
    private String hostname;
    private int port;

    public SocketConnection(String hostname, int port) throws IOException {
        this.hostname = hostname;
        this.port = port;

        int timeoutMilliseconds = 45*1000;   // 45 seconds
        InetAddress inetAddress = InetAddress.getByName(this.hostname);
        SocketAddress socketAddress = new InetSocketAddress(inetAddress, this.port);
        socket = new Socket();
        socket.connect(socketAddress, timeoutMilliseconds);
        socket.setTcpNoDelay(true);
    }


}
