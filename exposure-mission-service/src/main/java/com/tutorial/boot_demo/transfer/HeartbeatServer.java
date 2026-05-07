package com.tutorial.boot_demo.transfer;

import com.tutorial.boot_demo.converter.MissionConverter;
import com.tutorial.boot_demo.converter.MissionToDeviceConverter;
import com.tutorial.boot_demo.dto.MissionDTO;
import com.tutorial.boot_demo.dto.MissionToDevice;
import com.tutorial.boot_demo.model.Heartbeat;
import com.tutorial.boot_demo.dao.HeartbeatRepository;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.dao.MissionRepository;
import com.google.gson.Gson;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.integration.kafka.MissionKafkaDispatchService;
import com.tutorial.boot_demo.service.DeviceService;
import com.tutorial.boot_demo.service.UserService;
import org.json.JSONObject;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class HeartbeatServer {
    private static final Logger logger = LoggerFactory.getLogger(HeartbeatServer.class);


    @Autowired
    private HeartbeatRepository heartbeatRepository;

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private UserService userservice;

    @Autowired
    private DeviceService  deviceService;

    @Autowired
    private ObjectProvider<MissionKafkaDispatchService> kafkaDispatchProvider;

    @Autowired
    private MissionToDeviceConverter missionToDeviceConverter;

    private static final int PORT = 5000;

    private final ConcurrentMap<String, PrintWriter> clientWriters = new ConcurrentHashMap<>();
    private final ExecutorService clientHandlingExecutor = Executors.newCachedThreadPool();
    private final MissionConverter missionConverter = new MissionConverter();

    @PostConstruct
    public void startServer() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                logger.info("服务器启动。监听端口：{}", PORT);
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    clientHandlingExecutor.submit(new ClientHandler(clientSocket));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private class ClientHandler implements Runnable {
        private final Socket clientSocket;

        public ClientHandler(Socket clientSocket) {
            this.clientSocket = clientSocket;
        }
        @Override
        public void run() {
            String clientId = null;
            try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                String message;
                while ((message = in.readLine()) != null) {
                    JSONObject messageJson = new JSONObject(message);
                    // 判断消息类型：注册信息或心跳信息
                    if (messageJson.has("username") || messageJson.has("identifier") || "unknown".equals(messageJson.optString("deviceId", ""))) {
                        // 处理注册消息
                        clientId = handleRegistration(out, messageJson);
                    } else if (messageJson.has("deviceStatus")) {
                        // 处理心跳信息
                        handleHeartbeat(out, messageJson);
                    }else if(messageJson.has("liveTime")){
                        // 处理livetime更新消息
                        handleLiveTimeUpdate(messageJson);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (clientId != null) {
                    clientWriters.remove(clientId);
                    System.out.println("客户端断开连接：" + clientId);
                }
                try {
                    clientSocket.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private String handleRegistration(PrintWriter out, JSONObject registrationJson) {
            String clientId = generateNewDeviceId();
            if (registrationJson.has("username") && registrationJson.has("identifier")) {
                String username = registrationJson.getString("username");
                String identifiers = registrationJson.getString("identifier");
                String ip = registrationJson.getString("ip");
                String phone = registrationJson.getString("phone");
                deviceService.CreateMobileDevice(clientId, username, identifiers);
            } else if ("unknown".equals(registrationJson.optString("deviceId", ""))) {
                deviceService.CreatePcDevice(clientId);
            }
            sendRegistrationResponse(out, clientId);
            return clientId;
        }

        private void handleHeartbeat(PrintWriter out, JSONObject heartbeatJson) {
            String deviceId = heartbeatJson.optString("deviceId", "");
            if (!deviceId.isEmpty() && deviceService.isDeviceExist(deviceId).isPresent()) {
                deviceService.saveOrUpdateHeartbeat(heartbeatJson.toString());
                clientWriters.put(deviceId, out);
            } else {
                out.println("设备信息不存在或者已被用户删除");
            }
        }

        private void sendRegistrationResponse(PrintWriter out, String clientId) {
            JSONObject responseJson = new JSONObject();
            responseJson.put("newDeviceId", clientId);
            clientWriters.put(clientId, out);
            out.println(responseJson.toString());
            System.out.println("客户端已注册：" + clientId);
        }
    }

    private String generateNewDeviceId() {
        // 使用原生SQL查询直接获取最大的数字部分
        Integer maxIdNumber = heartbeatRepository.findMaxDeviceIdNumber()
                .orElse(0);

        int newIdNumber = maxIdNumber + 1;
        return String.format("Device%03d", newIdNumber);
    }

    // 向终端发送任务，并返回是否全部发送成功
    public boolean publishMissionToClient(Mission mission) {
        System.out.println("Publishing mission to client: " + mission);
        String deviceIds = mission.getDeviceId();
        MissionToDevice missionToDevice = missionToDeviceConverter.convertMission(mission);
        String missionInfo = new Gson().toJson(missionToDevice);

        boolean result = sendMessagesToClients(deviceIds, missionInfo);
        kafkaDispatchProvider.ifAvailable(s -> s.maybeDispatch(mission, result));
        return result;
    }

    // 向多个终端发送消息，返回是否全部发送成功
    public boolean sendMessagesToClients(String deviceIds, String message) {
        String[] deviceIdArray = deviceIds.split(",");
        boolean allSuccess = true; // 记录是否所有客户端都发送成功

        for (String deviceId : deviceIdArray) {
            boolean success = sendMessageToClient(deviceId.trim(), message);
            if (!success) {
                allSuccess = false; // 有一个发送失败则整体失败
            }
        }
        return allSuccess;
    }

    // 向单个终端发送消息，返回是否发送成功
    public boolean sendMessageToClient(String clientId, String message) {
        PrintWriter out = clientWriters.get(clientId);
        if (out != null) {
            out.println(message);
            out.flush(); // 确保立即发送到socket
            System.out.println("发送消息到客户端 " + clientId + "：" + message);
            return true; // 找到客户端，并已写入数据
        } else {
            System.out.println("未找到客户端 " + clientId);
            return false; // 没找到对应客户端
        }
    }

    // 向终端发送重启命令，并返回发送是否成功
    public boolean sendReStartToClient(String clientId) {
        PrintWriter out = clientWriters.get(clientId);
        if (out != null) {
            String restartMessage = "{\"restart\":1}";
            out.println(restartMessage);
            // 尝试强制刷新缓冲区
            out.flush();
            System.out.println("发送重启指令到客户端 " + clientId + "：" + restartMessage);
            return true; // 找到客户端并调用发送即认为成功
        } else {
            System.out.println("发送重启指令时未找到客户端 " + clientId);
            return false; // 没找到对应客户端
        }
    }

    private void handleLiveTimeUpdate(JSONObject liveTimeJson) {
        try {
            String deviceId = liveTimeJson.optString("deviceId", "");
            String liveTime = liveTimeJson.optString("liveTime", "");

            // 验证必要字段是否存在
            if (deviceId.isEmpty() || liveTime.isEmpty()) {
                logger.warn("处理liveTime更新失败: 缺少必要字段 deviceId={}, liveTime={}", deviceId, liveTime);
                return;
            }

            // 检查设备是否存在
            Optional<Heartbeat> deviceOpt = deviceService.isDeviceExist(deviceId);
            if (!deviceOpt.isPresent()) {
                logger.warn("处理liveTime更新失败: 设备不存在 deviceId={}", deviceId);
                return;
            }

            // 更新livetime字段
            boolean updateSuccess = updateDeviceLivetime(deviceId, liveTime);

            if (updateSuccess) {
                logger.info("设备 {} 的liveTime已更新为: {}", deviceId, liveTime);
            } else {
                logger.error("设备 {} 的liveTime更新失败", deviceId);
            }

        } catch (Exception e) {
            logger.error("处理liveTime更新时发生错误: {}", e.getMessage(), e);
        }
    }

    /**
     * 更新设备的liveTime字段
     */
    private boolean updateDeviceLivetime(String deviceId, String liveTime) {
        try {
            // 根据deviceId查询设备心跳记录
            Optional<Heartbeat> heartbeatOpt = heartbeatRepository.findByDeviceId(deviceId);

            if (heartbeatOpt.isPresent()) {
                Heartbeat heartbeat = heartbeatOpt.get();

                // 更新liveTime字段
                heartbeat.setLiveTime(LocalDateTime.parse(liveTime));

                // 保存更新
                heartbeatRepository.save(heartbeat);
                return true;
            } else {
                logger.warn("未找到设备 {} 的心跳记录", deviceId);
                return false;
            }
        } catch (Exception e) {
            logger.error("更新设备liveTime时发生数据库错误: {}", e.getMessage(), e);
            return false;
        }
    }

}
