package com.tutorial.boot_demo.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import com.google.gson.Gson;

public class HeartbeatClient {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 5000;
    private static final String DEVICE_ID = "Device005";
    private static final String DEVICE_STATUS = "Idle";
    private static final String DEVICE_TYPE = "mobile";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static void main(String[] args) {
        try {
            Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // 发送客户端ID
            Map<String, String> initialMessage = new HashMap<>();
            initialMessage.put("deviceId", DEVICE_ID);
            out.println(new Gson().toJson(initialMessage));
            System.out.println("Connection successful");

            // 启动心跳线程
            new Thread(() -> sendHeartbeat(out)).start();

            // 启动消息发送线程
            new Thread(() -> sendMessages(out)).start();

            // 启动消息接收线程
            new Thread(() -> receiveMessages(in)).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void sendHeartbeat(PrintWriter out) {
        try {
            while (true) {
                String timestamp = LocalDateTime.now().format(formatter);
                Map<String, String> heartbeatMessage = new HashMap<>();
                heartbeatMessage.put("deviceId", DEVICE_ID);
                heartbeatMessage.put("deviceStatus", DEVICE_STATUS);
                heartbeatMessage.put("timestamp", timestamp);
                heartbeatMessage.put("deviceType", DEVICE_TYPE);

                out.println(new Gson().toJson(heartbeatMessage));
                System.out.println("Sent heartbeat: " + heartbeatMessage);

                Thread.sleep(5000); // 每5秒发送一次心跳
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void sendMessages(PrintWriter out) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("Enter message to send: ");
                String message = scanner.nextLine();
                out.println(message);
                System.out.println("Sent message: " + message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void receiveMessages(BufferedReader in) {
        try {
            String response;
            while ((response = in.readLine()) != null) {
                System.out.println("Received response: " + response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
