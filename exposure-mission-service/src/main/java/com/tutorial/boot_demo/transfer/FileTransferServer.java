package com.tutorial.boot_demo.transfer;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.tutorial.boot_demo.service.MissionResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class FileTransferServer {

    private static final Logger logger = LoggerFactory.getLogger(FileTransferServer.class);
    private static final int FILE_TRANSFER_PORT = 5001;
    private static final String SEPARATOR = "<SEPARATOR>";
    private static final Object fileOperationLock = new Object(); // 全局锁对象

    @Autowired
    private FtpServer ftpServer;

    @Autowired
    private MissionResultService missionResultService;

    @Value("${upload.directory}")
    private String uploadDirectory;

    @Value("${info.directory}")
    private String infoDirectory;

    public FileTransferServer() {
        new Thread(this::startServer).start();
    }

    public void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(FILE_TRANSFER_PORT)) {
            logger.info("文件传输服务器已启动，监听端口 {}", FILE_TRANSFER_PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (IOException e) {
            logger.error("服务器启动失败", e);
        }
    }

    private class ClientHandler implements Runnable {
        private Socket clientSocket;

        public ClientHandler(Socket clientSocket) {
            this.clientSocket = clientSocket;
        }

        @Override
        public void run() {
            Path tempFilePath = Paths.get(infoDirectory, "received_data.bin");

            synchronized (fileOperationLock) {
                try (InputStream in = clientSocket.getInputStream();
                     FileOutputStream fileOut = new FileOutputStream(tempFilePath.toFile())) {

                    // 读取所有数据并保存到临时文件中
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = in.read(buffer)) != -1) {
                        fileOut.write(buffer, 0, bytesRead);
                    }

                    // 从临时文件中读取数据
                    String fileInfoStr;
                    try (RandomAccessFile tempFile = new RandomAccessFile(tempFilePath.toFile(), "r")) {
                        long fileLength = tempFile.length();
                        byte[] fileInfoBytes = new byte[(int) Math.min(fileLength, 1024)];
                        tempFile.read(fileInfoBytes);
                        fileInfoStr = new String(fileInfoBytes, "UTF-8");
                    }

                    int separatorIndex = fileInfoStr.indexOf(SEPARATOR);
                    if (separatorIndex == -1) {
                        throw new IOException("接收到的文件信息无效。");
                    }

                    // 分割头部信息和文件内容
                    String fileInfoJson = fileInfoStr.substring(0, separatorIndex);
                    long fileInfoLength = separatorIndex + SEPARATOR.length();

                    // 解析文件信息
                    JSONObject fileInfo = new JSONObject(fileInfoJson);
                    String fileName = fileInfo.getString("fileName");
                    long fileSize = fileInfo.getLong("fileSize");

                    // 定义上传路径
                    Path uploadPath = Paths.get(uploadDirectory, fileName);
                    Files.createDirectories(uploadPath.getParent());

                    // 写入文件内容
                    try (RandomAccessFile tempFile = new RandomAccessFile(tempFilePath.toFile(), "r");
                         OutputStream outFile = Files.newOutputStream(uploadPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

                        tempFile.seek(fileInfoLength); // 跳过头部信息部分

                        long totalBytesRead = 0;
                        while ((bytesRead = tempFile.read(buffer)) != -1) {
                            outFile.write(buffer, 0, bytesRead);
                            totalBytesRead += bytesRead;
                        }

                        outFile.flush();
                    }

                    // 验证文件大小
                    File receivedFile = new File(uploadPath.toString());
                    logger.info("接收文件大小: {} 字节", receivedFile.length());

                    // 创建以文件名命名的文件夹
                    String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
                    Path folderPath = Paths.get(uploadDirectory, baseName);

                    // 解压缩文件到文件夹
                    if (receivedFile.length() > 0) {
                        unzipFile(uploadPath.toString(), folderPath.toString());

                        // 确保在文件解压缩完成后再调用 readAndSaveMissionData 方法
                        missionResultService.readAndSaveMissionData(baseName + "/results.json", baseName);
                    } else {
                        logger.warn("接收的文件为空。");
                    }

                    // 删除解压后的压缩文件
                    Files.delete(uploadPath);
                    logger.info("已删除压缩文件: {}", uploadPath.toString());

                } catch (IOException | JSONException e) {
                    logger.error("文件处理过程中出错", e);
                } finally {
                    // 确保在解压缩完成后删除临时文件
                    try {
                        Files.delete(tempFilePath);
                        logger.info("已删除临时文件: {}", tempFilePath.toString());
                    } catch (IOException e) {
                        logger.error("删除临时文件时出错", e);
                    }
                }
            }
        }

        private void unzipFile(String zipFilePath, String destDirectory) {
            File destDir = new File(destDirectory);
            if (!destDir.exists()) {
                destDir.mkdirs();
            }

            try (ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFilePath))) {
                ZipEntry entry = zipIn.getNextEntry();

                while (entry != null) {
                    String entryName = entry.getName();

                    // 保持 entryName 原样，直接解压
                    if (!entryName.isEmpty()) {
                        File file = new File(destDir, entryName);

                        if (entry.isDirectory()) {
                            // 如果是目录，则创建目录
                            file.mkdirs();
                        } else {
                            // 如果是文件，先检查其父目录是否存在，不存在则创建
                            File parentDir = file.getParentFile();
                            if (!parentDir.exists()) {
                                parentDir.mkdirs();
                            }
                            // 解压文件
                            extractFile(zipIn, file);
                        }
                    }

                    zipIn.closeEntry();
                    entry = zipIn.getNextEntry();
                }

                logger.info("文件解压到 {}", destDirectory);
            } catch (IOException e) {
                logger.error("解压文件时出错", e);
            }
        }

        private void extractFile(ZipInputStream zipIn, File file) throws IOException {
            try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file))) {
                byte[] bytesIn = new byte[1024];
                int read;
                while ((read = zipIn.read(bytesIn)) != -1) {
                    bos.write(bytesIn, 0, read);
                }
            }
        }
    }
}
