package com.tutorial.boot_demo.client;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Iterator;

public class ImageMergerAndCompressor {

    /**
     * 上下拼接两张图片
     * @param image1 第一张图片
     * @param image2 第二张图片
     * @param alignment 对齐方式 (LEFT, CENTER, RIGHT)
     * @param backgroundColor 背景颜色
     * @return 拼接后的图片
     */
    public static BufferedImage mergeImagesVertically(BufferedImage image1, BufferedImage image2,
                                                      Alignment alignment, Color backgroundColor) {
        // 计算新图片的尺寸
        int width = Math.max(image1.getWidth(), image2.getWidth());
        int height = image1.getHeight() + image2.getHeight();

        // 创建新图片
        BufferedImage mergedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = mergedImage.createGraphics();

        // 设置背景色
        g2d.setColor(backgroundColor);
        g2d.fillRect(0, 0, width, height);

        // 设置渲染质量
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 计算第一张图片的位置
        int x1 = calculateXPosition(image1.getWidth(), width, alignment);
        g2d.drawImage(image1, x1, 0, null);

        // 计算第二张图片的位置
        int x2 = calculateXPosition(image2.getWidth(), width, alignment);
        g2d.drawImage(image2, x2, image1.getHeight(), null);

        g2d.dispose();
        return mergedImage;
    }

    /**
     * 计算图片的X坐标以实现对齐
     */
    private static int calculateXPosition(int imageWidth, int canvasWidth, Alignment alignment) {
        switch (alignment) {
            case CENTER:
                return (canvasWidth - imageWidth) / 2;
            case RIGHT:
                return canvasWidth - imageWidth;
            case LEFT:
            default:
                return 0;
        }
    }

    /**
     * 压缩图片到指定大小
     */
    public static boolean compressImageToSize(BufferedImage image, File outputFile, long maxSize) {
        try {
            // 如果图片为空，返回失败
            if (image == null) {
                return false;
            }

            // 尝试不同的压缩质量
            float quality = 0.9f;
            boolean success = false;
            int attempts = 0;
            final int MAX_ATTEMPTS = 10;

            while (quality >= 0.1f && !success && attempts < MAX_ATTEMPTS) {
                success = compressWithQuality(image, outputFile, quality, maxSize);
                if (!success) {
                    quality -= 0.1f;
                }
                attempts++;
            }

            // 如果质量压缩还不够，尝试缩放
            if (!success) {
                success = compressWithScaling(image, outputFile, maxSize);
            }

            return success;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 使用指定质量压缩图片
     */
    private static boolean compressWithQuality(BufferedImage image, File outputFile,
                                               float quality, long maxSize) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("没有找到JPG图片写入器");
        }

        ImageWriter writer = writers.next();

        try (FileOutputStream fos = new FileOutputStream(outputFile);
             ImageOutputStream ios = ImageIO.createImageOutputStream(fos)) {

            writer.setOutput(ios);

            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(quality);

            writer.write(null, new javax.imageio.IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }

        return outputFile.length() <= maxSize;
    }

    /**
     * 通过缩放图片来压缩
     */
    private static boolean compressWithScaling(BufferedImage originalImage, File outputFile,
                                               long maxSize) throws IOException {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        double scale = 0.8; // 从80%开始
        boolean success = false;
        int attempts = 0;
        final int MAX_ATTEMPTS = 7;

        while (scale >= 0.3 && !success && attempts < MAX_ATTEMPTS) {
            int newWidth = (int) (originalWidth * scale);
            int newHeight = (int) (originalHeight * scale);

            // 创建缩放后的图片
            BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = scaledImage.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g.dispose();

            // 尝试用中等质量压缩缩放后的图片
            success = compressWithQuality(scaledImage, outputFile, 0.7f, maxSize);

            if (!success) {
                scale -= 0.1;
            }
            attempts++;
        }

        return success;
    }

    /**
     * 主方法：拼接两张图片并压缩到1M以内
     */
    public static boolean mergeAndCompressToUnder1M(File imageFile1, File imageFile2, File outputFile) {
        try {
            // 读取两张图片
            BufferedImage image1 = ImageIO.read(imageFile1);
            BufferedImage image2 = ImageIO.read(imageFile2);

            if (image1 == null || image2 == null) {
                throw new IOException("无法读取图片文件");
            }

            // 拼接图片（居中对齐，白色背景）
            BufferedImage mergedImage = mergeImagesVertically(image1, image2, Alignment.CENTER, Color.WHITE);

            // 压缩到1M以内
            return compressImageToSize(mergedImage, outputFile, 1024 * 1024);

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 对齐方式枚举
     */
    public enum Alignment {
        LEFT, CENTER, RIGHT
    }

    // 测试示例
    public static void main(String[] args) {
        File image1 = new File("D:\\证件\\身份证正面.JPG");
        File image2 = new File("D:\\证件\\身份证背面.JPG");
        File output = new File("D:\\证件\\merged_compressed.jpg");

        if (mergeAndCompressToUnder1M(image1, image2, output)) {
            System.out.println("图片拼接并压缩成功！");
            System.out.println("输出文件大小: " + output.length() / 1024 + "KB");
        } else {
            System.out.println("处理失败！");
        }
    }
}