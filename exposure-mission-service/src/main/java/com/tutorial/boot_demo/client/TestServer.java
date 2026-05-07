
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

public class TestServer {
    private static final int PORT = 8888;

    // 时间间隔配置
    private static final int INITIAL_TASK_DELAY_SECONDS = 10;
    private static final int RESTART_COMMAND_DELAY_MINUTES = 1;
    private static final int RESTART_TASK_DELAY_MINUTES = 2;

    // 全局线程池
    private static final ExecutorService clientExecutor = Executors.newCachedThreadPool();
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    // 客户端状态和在线连接
    private static final ConcurrentHashMap<String, ClientState> clientStates = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ClientHandler> onlineClients = new ConcurrentHashMap<>();

    enum TaskPhase { INITIAL, RESTART_SENT, RESTART_TASK_SENT }

    static class Task {
        final String message;
        final long scheduledTime;
        boolean sent = false;      // 是否已发送
        boolean scheduled = false; // 是否已经安排调度
        Task(String message, long scheduledTime) {
            this.message = message;
            this.scheduledTime = scheduledTime;
        }
    }

    static class ClientState {
        String deviceId;
        TaskPhase phase;
        long firstHeartbeatTime;
        Task missionTask;
        Task restartCommandTask;
        Task restartMissionTask;
        ClientState(String deviceId) {
            this.deviceId = deviceId;
            this.phase = TaskPhase.INITIAL;
            this.firstHeartbeatTime = System.currentTimeMillis();
        }
    }

    // 安排设备的所有任务
    private static void scheduleDeviceTasks(ClientState state) {
        long now = System.currentTimeMillis();

        state.missionTask = new Task(buildMissionTaskJson(), now + INITIAL_TASK_DELAY_SECONDS * 1000L);
        state.restartCommandTask = new Task("{\"restart\":1}", now + RESTART_COMMAND_DELAY_MINUTES * 60_000L);
        state.restartMissionTask = new Task(buildRestartTaskJson(), now + RESTART_TASK_DELAY_MINUTES * 60_000L);

        scheduleOneTask(state.missionTask, state, INITIAL_TASK_DELAY_SECONDS, TimeUnit.SECONDS, null);
        scheduleOneTask(state.restartCommandTask, state, RESTART_COMMAND_DELAY_MINUTES, TimeUnit.MINUTES, TaskPhase.RESTART_SENT);
        scheduleOneTask(state.restartMissionTask, state, RESTART_TASK_DELAY_MINUTES, TimeUnit.MINUTES, TaskPhase.RESTART_TASK_SENT);
    }

    // 安排单个任务到调度器
    private static void scheduleOneTask(Task task, ClientState state, long delay, TimeUnit unit, TaskPhase phaseAfter) {
        if (task.scheduled) return; // 已安排，避免重复
        task.scheduled = true;
        scheduler.schedule(() -> {
            sendTaskIfOnline(task, state);
            if (phaseAfter != null && task.sent) {
                state.phase = phaseAfter;
            }
        }, delay, unit);
    }

    // 统一的任务发送方法（加锁防重复）
    private static void sendTaskIfOnline(Task task, ClientState state) {
        synchronized (task) { // 保证同一任务只会被一个线程发送
            if (task.sent) return; // 已发过
            ClientHandler handler = onlineClients.get(state.deviceId);
            if (handler != null && handler.isConnected()) {
                handler.sendMessage(task.message);
                task.sent = true;
                System.out.println("任务已发送给 " + state.deviceId + ": " + task.message);
            } else {
                System.out.println("设备 " + state.deviceId + " 不在线，等待重连发送");
            }
        }
    }

    // 重连时检查任务，已到时间补发，未到时间重排调度
    private static void handleReconnect(ClientState state) {
        ClientHandler handler = onlineClients.get(state.deviceId);
        if (handler == null || !handler.isConnected()) return;

        long now = System.currentTimeMillis();

        for (Task task : Arrays.asList(state.missionTask, state.restartCommandTask, state.restartMissionTask)) {
            if (task == null || task.sent) continue;

            // 时间已到 → 直接发送
            if (now >= task.scheduledTime) {
                sendTaskIfOnline(task, state);
            } else {
                // 时间未到 → 如果没安排过调度，重新安排
                long delay = task.scheduledTime - now;
                if (!task.scheduled) {
                    scheduleOneTask(task, state, delay, TimeUnit.MILLISECONDS,
                            task == state.restartCommandTask ? TaskPhase.RESTART_SENT :
                                    task == state.restartMissionTask ? TaskPhase.RESTART_TASK_SENT : null);
                }
            }
        }
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("服务器启动，监听端口: " + PORT);
        while (true) {
            Socket socket = serverSocket.accept();
            clientExecutor.submit(new ClientHandler(socket));
        }
    }

    // 构建任务 JSON
    private static String buildMissionTaskJson() {
        return "{"
                + "\"missionId\":39794,"
                + "\"keywords\":\"国源电力花园电厂\","
                + "\"site\":\"网易新闻*10,腾讯新闻*10,今日头条*10,新浪新闻*10,百度贴吧*10,抖音*10,知乎*10,凤凰新闻*10,搜狐视频*10\","
                + "\"cycleTime\":1,"
                + "\"cycleFre\":1,"
                + "\"description\":\"工资拖欠 工资未发 长期拖欠 薪资争议 工资纠纷 国源电力花园电厂\","
                + "\"missionSum\":100,"
                + "\"warningValue\":70.0,"
                + "\"collectType\":\"0,1\","
                + "\"whitelist\":\"http://dlztb.com,https://www.ceic.com/,http://gddj.dlzb.zbytb.com/,https://gsjt.dljczb.com/,https://zhaopin.chnenegy.com.cn/\","
                + "\"focusType\":1"
                + "}";
    }

    private static String buildRestartTaskJson() {
        return "{"
                + "\"missionId\":39795,"
                + "\"keywords\":\"国源电力花园电厂\","
                + "\"site\":\"网易新闻*10,腾讯新闻*10,今日头条*10,新浪新闻*10,百度贴吧*10,抖音*10,知乎*10,凤凰新闻*10,搜狐视频*10\","
                + "\"cycleTime\":1,"
                + "\"cycleFre\":1,"
                + "\"description\":\"工资拖欠 工资未发 长期拖欠 薪资争议 工资纠纷 国源电力花园电厂\","
                + "\"missionSum\":100,"
                + "\"warningValue\":70.0,"
                + "\"collectType\":\"0,1\","
                + "\"whitelist\":\"http://dlztb.com,https://www.ceic.com/,http://gddj.dlzb.zbytb.com/,https://gsjt.dljczb.com/,https://zhaopin.chnenegy.com.cn/\","
                + "\"focusType\":1"
                + "}";
    }

    // 客户端逻辑
    private static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter writer;
        private BufferedReader reader;
        private String deviceId;
        private static final Pattern DEVICE_ID_PATTERN = Pattern.compile("\"deviceId\":\"([^\"]+)\"");

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

                String message;
                boolean firstMessage = true;
                while ((message = reader.readLine()) != null) {
                    System.out.println("收到消息: " + message);
                    if (firstMessage) {
                        firstMessage = false;
                        handleFirstHeartbeat(message);
                    }
                }
            } catch (IOException e) {
                System.err.println("连接异常: " + e.getMessage());
            } finally {
                closeConnection();
            }
        }

        private void handleFirstHeartbeat(String msg) {
            Matcher m = DEVICE_ID_PATTERN.matcher(msg);
            if (m.find()) {
                deviceId = m.group(1);
            } else {
                deviceId = socket.getRemoteSocketAddress().toString();
            }
            System.out.println("设备上线: " + deviceId);

            onlineClients.put(deviceId, this);
            ClientState state = clientStates.computeIfAbsent(deviceId, ClientState::new);

            // 第一次上线启动任务
            if (state.phase == TaskPhase.INITIAL && state.missionTask == null) {
                scheduleDeviceTasks(state);
            }

            // 重连任务补发/调度
            handleReconnect(state);
        }

        public boolean isConnected() {
            return socket != null && socket.isConnected() && !socket.isClosed();
        }

        public void sendMessage(String msg) {
            if (isConnected()) {
                writer.println(msg);
                System.out.println("发送给设备 " + deviceId + ": " + msg);
            }
        }

        private void closeConnection() {
            try {
                if (deviceId != null) {
                    onlineClients.remove(deviceId);
                }
                if (writer != null) writer.close();
                if (reader != null) reader.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("关闭连接错误: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        // 日志重定向
        File logFile = new File("D:/Android/Log/server.log");
        PrintStream fileOut = new PrintStream(new FileOutputStream(logFile, true), true, "UTF-8");
        PrintStream console = System.out;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

        PrintStream logOut = new PrintStream(new OutputStream() {
            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                String msg = new String(b, off, len, "UTF-8");
                for (String line : msg.split("\\r?\\n")) {
                    if (!line.trim().isEmpty()) {
                        String formatted = "[" + sdf.format(new Date()) + "] " + line;
                        console.println(formatted);
                        fileOut.println(formatted);
                        fileOut.flush();
                    }
                }
            }
            @Override
            public void write(int b) throws IOException {
                write(new byte[]{(byte) b}, 0, 1);
            }
        }, true, "UTF-8");

        System.setOut(logOut);
        System.setErr(logOut);

        new TestServer().start();
    }
}
