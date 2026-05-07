package com.tutorial.boot_demo.client;

import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.*;

public class TestClient {
    private static final String HOST = "localhost"; // 后端服务IP
    private static final int PORT = 8888;           // 后端服务端口
    private static final String DEVICE_ID = "Device221";
    private static final String DEVICE_TYPE = "Mobile";
    private static final String DEVICE_STATUS = "Idle";

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private ScheduledExecutorService scheduler;       // 发送心跳的定时器
    private ExecutorService receiverExecutor;         // 接收服务器信息的线程池

    public void start() {
        try {
            socket = new Socket(HOST, PORT);
            writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));

            // 心跳定时任务
            scheduler = Executors.newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(this::sendHeartbeat, 0, 5, TimeUnit.SECONDS);

            // 接收服务器消息任务（单独线程执行）
            receiverExecutor = Executors.newSingleThreadExecutor();
            receiverExecutor.submit(this::receiveMessages);

            System.out.println("Heartbeat client started, sending data every 5s...");
        } catch (Exception e) {
            e.printStackTrace();
            stop();
        }
    }

    private void sendHeartbeat() {
        try {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));

            // 模拟采集的系统指标
            String memoryUsage = "34.47%";
            String networkSentRate = "0.00MB/s";
            String diskUsage = "26.12%";
            String cpuUsage = "0.80%";

            String heartbeat = String.format(
                    "{\"deviceId\":\"%s\",\"devicestatus\":\"%s\",\"timestamp\":\"%s\",\"deviceType\":\"%s\"," +
                            "\"memoryUsage\":\"%s\",\"networkSentRate\":\"%s\",\"diskUsage\":\"%s\",\"cpuUsage\":\"%s\"}",
                    DEVICE_ID, DEVICE_STATUS, timestamp, DEVICE_TYPE,
                    memoryUsage, networkSentRate, diskUsage, cpuUsage
            );

            writer.println(heartbeat);
            writer.flush();

            System.out.println("Sent heartbeat: " + heartbeat);
        } catch (Exception e) {
            System.err.println("Failed to send heartbeat: " + e.getMessage());
        }
    }

    // 接收并打印服务器发来的信息
    private void receiveMessages() {
        try {
            String msg;
            while ((msg = reader.readLine()) != null) {
                System.out.println("Received from server: " + msg);
            }
        } catch (IOException e) {
            System.out.println("Server connection closed: " + e.getMessage());
        }
    }

    public void stop() {
        try {
            if (scheduler != null) scheduler.shutdownNow();
            if (receiverExecutor != null) receiverExecutor.shutdownNow();
            if (writer != null) writer.close();
            if (reader != null) reader.close();
            if (socket != null && !socket.isClosed()) socket.close();
            System.out.println("Heartbeat client stopped.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        TestClient client = new TestClient();
        client.start();

        // 添加一个关闭钩子，在程序退出时停止心跳和关闭连接
        Runtime.getRuntime().addShutdownHook(new Thread(client::stop));
    }
}
