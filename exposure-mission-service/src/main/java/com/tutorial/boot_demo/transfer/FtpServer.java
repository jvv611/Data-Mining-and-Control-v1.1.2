package com.tutorial.boot_demo.transfer;

import com.tutorial.boot_demo.dao.MissionRepository;
import com.tutorial.boot_demo.model.Mission;
import com.tutorial.boot_demo.service.MissionService;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FtpServer {
    private static final Logger logger = LoggerFactory.getLogger(FtpServer.class);

    @Value("${ftp.server}")
    private String server;

    @Value("${ftp.port}")
    private int port;

    @Value("${ftp.user}")
    private String user;

    @Value("${ftp.pass}")
    private String pass;

    @Value("${ftp.base.directory}")
    private String ftpBaseDirectory;

    @Autowired
    private MissionRepository missionRepository;

    public String uploadFilesToFTP(Mission mission, MultipartFile[] files, Model model) {
        FTPClient ftpClient = new FTPClient();
        try {
            ftpClient.connect(server, port);
            int replyCode = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                logger.error("FTP server refused connection. Reply code: " + replyCode);
                model.addAttribute("errorMessage", "File upload failed: FTP server refused connection");
                return "missionCreate";
            }
            logger.info("Connected to FTP server at {}:{}", server, port); // 连接成功时的日志

            boolean login = ftpClient.login(user, pass);
            if (!login) {
                logger.error("Failed to login to FTP server with user: {}", user);
                model.addAttribute("errorMessage", "File upload failed: Unable to login with provided credentials");
                return "missionCreate";
            }
            logger.info("Login successful for user: {}", user); // 登录成功时的日志

            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            // 创建基于 missionId 的文件夹 "/uploads/"
            String remoteDir = "/upload/" + mission.getMissionId();
            boolean dirExists = ftpClient.changeWorkingDirectory(remoteDir);
            if (!dirExists) {
                boolean dirCreated = ftpClient.makeDirectory(remoteDir);
                if (!dirCreated) {
                    logger.error("Failed to create directory. Reply code: " + ftpClient.getReplyCode());
                    model.addAttribute("errorMessage", "Failed to create directory on FTP server");
                    return "missionCreate";
                }
                dirExists = ftpClient.changeWorkingDirectory(remoteDir);
                if (!dirExists) {
                    logger.error("Failed to change working directory to: " + remoteDir);
                    model.addAttribute("errorMessage", "Failed to change working directory on FTP server");
                    return "missionCreate";
                }
            }

            StringBuilder fileRouteBuilder = new StringBuilder();

            for (MultipartFile file : files) {
                try (InputStream inputStream = file.getInputStream()) {
                    String remoteFile = remoteDir + "/" + file.getOriginalFilename();
                    boolean done = ftpClient.storeFile(remoteFile, inputStream);
                    replyCode = ftpClient.getReplyCode();
                    if (!done) {
                        logger.error("File upload failed. Reply code: " + replyCode);
                        model.addAttribute("errorMessage", "File upload failed. Reply code: " + replyCode);
                        return "missionCreate";
                    }

                    // 构建文件路径并添加到 fileRoute
                    String fileRoute = mission.getMissionId() + "/" + file.getOriginalFilename();
                    if (fileRouteBuilder.length() > 0) {
                        fileRouteBuilder.append(",");
                    }
                    fileRouteBuilder.append(fileRoute);

                } catch (IOException ex) {
                    logger.error("Error occurred during file upload: {}", ex.getMessage(), ex);
                    model.addAttribute("errorMessage", "Error occurred during file upload: " + ex.getMessage());
                    return "missionCreate";
                }
            }

            // 将构建的 fileRoute 设置到 Mission 对象中
            mission.setFileRoute(fileRouteBuilder.toString());

            // 保存 Mission 对象
            missionRepository.save(mission);

        } catch (IOException ex) {
            logger.error("Error occurred during FTP connection: {}", ex.getMessage(), ex);
            model.addAttribute("errorMessage", "Error occurred during FTP connection: " + ex.getMessage());
            return "missionCreate";
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (IOException ex) {
                logger.error("Error occurred while disconnecting FTP client: {}", ex.getMessage(), ex);
            }
        }
        return "success";
    }


    public void transferResultToFTP(Path folderPath, String baseName) {
        FTPClient ftpClient = new FTPClient();
        try {
            ftpClient.connect(server, port);
            ftpClient.login(user, pass);
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            // 根据 baseName 分解出目录和文件名
            String[] parts = baseName.split("_");
            if (parts.length < 2) {
                logger.error("文件名格式不正确，无法解析为目录和文件名");
                return;
            }

            // 确保在指定的基目录下进行操作
            if (!ftpClient.changeWorkingDirectory(ftpBaseDirectory)) {
                logger.error("无法切换到FTP基目录: {}", ftpBaseDirectory);
                return;
            }

            // 依次检查并创建目录
            for (String part : parts) {
                if (!ftpClient.changeWorkingDirectory(part)) {
                    if (ftpClient.makeDirectory(part)) {
                        ftpClient.changeWorkingDirectory(part);
                    } else {
                        logger.error("无法创建目录: {}", part);
                        return;
                    }
                }
            }

            // 保存当前工作目录以便稍后恢复
            String baseWorkingDirectory = ftpClient.printWorkingDirectory();

            // 上传解压缩后的文件夹和其中的内容，排除json.txt文件
            Files.walk(folderPath).forEach(file -> {
                try {
                    String relativePath = folderPath.relativize(file).toString().replace(File.separatorChar, '/');
                    if (Files.isDirectory(file)) {
                        // 恢复到基本工作目录
                        ftpClient.changeWorkingDirectory(baseWorkingDirectory);
                        // 处理目录
                        String[] directories = relativePath.split("/");
                        for (String directory : directories) {
                            if (!ftpClient.changeWorkingDirectory(directory)) {
                                if (ftpClient.makeDirectory(directory)) {
                                    ftpClient.changeWorkingDirectory(directory);
                                } else {
                                    logger.error("无法创建目录: {}", directory);
                                    return;
                                }
                            }
                        }
                    } else {
                        // 恢复到基本工作目录
                        ftpClient.changeWorkingDirectory(baseWorkingDirectory);
                        // 处理文件
                        String filePath = baseWorkingDirectory + "/" + relativePath;
                        if (!relativePath.equals("json.txt")) {
                            try (InputStream inputStream = Files.newInputStream(file)) {
                                if (ftpClient.storeFile(filePath, inputStream)) {
                                    logger.info("成功上传文件: {}", filePath);
                                } else {
                                    logger.error("文件上传失败: {}", filePath);
                                }
                            }
                        }
                    }
                } catch (IOException e) {
                    logger.error("处理文件/目录时出错", e);
                }
            });

            ftpClient.logout();
        } catch (IOException e) {
            logger.error("连接或传输到FTP服务器时出错", e);
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.disconnect();
                }
            } catch (IOException e) {
                logger.error("断开FTP连接时出错", e);
            }
        }
    }

}
