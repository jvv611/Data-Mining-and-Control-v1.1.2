package com.tutorial.boot_demo.Generator;

import com.tutorial.boot_demo.dao.MissionDetailRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

@Service
public class PdfChartGenerator {

    private PDType0Font chineseFont;
    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private final MissionDetailRepository missionDetailRepository;

    private static final List<Color> PIE_COLORS = Arrays.asList(
            new Color(255, 99, 132), new Color(54, 162, 235),
            new Color(255, 206, 86), new Color(75, 192, 192),
            new Color(153, 102, 255)
    );

    public PdfChartGenerator(MissionDetailRepository missionDetailRepository) {
        if (missionDetailRepository == null) {
            throw new IllegalArgumentException("MissionDetailRepository cannot be null");
        }
        this.missionDetailRepository = missionDetailRepository;
    }

    public byte[] generateReportWithCharts(String days, String level) throws IOException {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            loadChineseFont(doc);

            // 第一页：新增内容
            PDPage page1 = new PDPage(PDRectangle.A4);
            doc.addPage(page1);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page1)) {
                float currentY = PAGE_HEIGHT - 60;
                drawTitle(cs, "信息探测分析报告", currentY);
                currentY -= 80;
                drawFirstPageContent(cs, days, level, currentY);
            }

            // 第二页：饼图和表格
            PDPage page2 = new PDPage(PDRectangle.A4);
            doc.addPage(page2);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page2)) {
                float currentY = PAGE_HEIGHT - 60;
                drawTitle(cs, "信息探测分析报告 - 数据详情", currentY);
                currentY -= 40;

                drawSubtitle(cs, "最近" + days + "天" + level + "来源分布", currentY);
                currentY -= 40;
                float pieX = (PAGE_WIDTH - 250) / 2;
                drawPieChart(cs, pieX, currentY - 250, 250, 250, days, level);
                currentY -= 310;

                drawSubtitle(cs, "最近" + days + "天" + level + "关键词统计", currentY);
                currentY -= 40;
                float tableX = (PAGE_WIDTH - (PAGE_WIDTH - 100)) / 2;
                drawTable(cs, tableX, currentY - 240, PAGE_WIDTH - 100, 240, days, level);
            }

            doc.save(baos);
            byte[] result = baos.toByteArray();
            System.out.println("Generated PDF size: " + result.length + " bytes"); // 调试日志
            return result;
        }
    }

    private void drawFirstPageContent(PDPageContentStream cs, String days, String level, float startY) throws IOException {
        float currentY = startY;
        float lineSpacing = 25;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 时间范围
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = now.minusDays(Long.parseLong(days));
        String timeRange = "时间范围: " + dtf.format(startDate) + " 至 " + dtf.format(now);
        drawText(cs, timeRange, 50, currentY, 12);
        currentY -= lineSpacing;

        // 数量最多的采集源
        List<Object[]> topSource = missionDetailRepository.findTopSourceByLevel(days, level);
        if (topSource == null) topSource = Collections.emptyList(); // 防止 null
        String topSourceText = "近" + days + "天" + level + "数量最多的采集源: " +
                (topSource.isEmpty() ? "无数据" : topSource.get(0)[0] + " (" + topSource.get(0)[1] + "次)");
        drawText(cs, topSourceText, 50, currentY, 12);
        currentY -= lineSpacing;

        // 数量最多的关键词
        List<Object[]> topKeywords = missionDetailRepository.findTopKeyWordsByLevel(days, level);
        if (topKeywords == null) topKeywords = Collections.emptyList(); // 防止 null
        String topKeywordsText = "近" + days + "天" + level + "数量最多的关键词: " +
                (topKeywords.isEmpty() ? "无数据" : topKeywords.get(0)[0] + " (" + topKeywords.get(0)[1] + "次)");
        drawText(cs, topKeywordsText, 50, currentY, 12);
        currentY -= lineSpacing;

        // 数量最多的一天
        List<Object[]> topDay = missionDetailRepository.findTopDayByLevel(days, level);
        if (topDay == null) topDay = Collections.emptyList(); // 防止 null
        String topDayText = "近" + days + "天" + level + "数量最多的一天: " +
                (topDay.isEmpty() ? "无数据" : sdf.format(topDay.get(0)[0]) + " (" + topDay.get(0)[1] + "次)");
        drawText(cs, topDayText, 50, currentY, 12);
        currentY -= lineSpacing * 2;

        // 概率最高的前 10 条（文本形式）
        drawText(cs, "近" + days + "天" + level + "概率最高的前 10 条:", 50, currentY, 12);
        currentY -= lineSpacing;

        List<Object[]> top10 = missionDetailRepository.findTop10ByOverallRate(days, level);
        if (top10 == null) top10 = Collections.emptyList(); // 防止 null
        int fontSize = 10; // 固定字体大小
        float maxWidth = PAGE_WIDTH - 100; // 左右各留 50 点边距，495 points
        float lineHeight = 15; // 每行高度，小于 lineSpacing 以紧凑显示多行

        System.out.println("Top 10 entries for days=" + days + ", level=" + level + ": " + top10.size()); // 调试日志

        // 检查数据是否为空
        if (top10.isEmpty()) {
            drawText(cs, "暂无数据", 50, currentY, fontSize);
        } else {
            // 有数据时，正常绘制所有条目（无论是否达到 10 条）
            for (Object[] row : top10) {
                String date = sdf.format(row[0]);
                String source = row[1] != null ? (String) row[1] : "未知";
                String keywords = row[2] != null ? (String) row[2] : "无";
                String title = row[3] != null ? (String) row[3] : "无标题";
                double overallRate = (Double) row[4];
                String rate = String.format("%.2f%%", overallRate);
                String missionId = row[5] != null ? String.valueOf(row[5]) : "未知"; // 获取 missionId

                String entry = String.format("任务ID:%s  日期：%s  采集源：%s  关键词：%s  标题：%s  相似度：%s",
                        missionId,date, source, keywords, title, rate);

                // 拆分长文本为多行
                List<String> lines = wrapText(entry, maxWidth, fontSize);

                // 绘制每一行
                for (String line : lines) {
                    drawText(cs, line, 50, currentY, fontSize);
                    currentY -= lineHeight; // 每行文本之间的间距
                }
                currentY -= (lineSpacing - lineHeight); // 在每个条目之间增加额外间距
            }
        }
    }

    private List<String> wrapText(String text, float maxWidth, float fontSize) throws IOException {
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();
        float currentWidth = 0;

        for (char c : text.toCharArray()) {
            float charWidth = chineseFont.getStringWidth(String.valueOf(c)) / 1000 * fontSize;
            if (currentWidth + charWidth > maxWidth) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder();
                currentWidth = 0;
            }
            currentLine.append(c);
            currentWidth += charWidth;
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        return lines;
    }

    private void drawPieChart(PDPageContentStream cs, float x, float y, float width, float height, String days, String level) throws IOException {
        List<Object[]> topNList = missionDetailRepository.findTopNMissionDetailCountGroupBySourcePdf(days, level);
        if (topNList == null) topNList = Collections.emptyList(); // 防止 null
        if (topNList.isEmpty()) {
            drawText(cs, "暂无数据", x + width / 2 - 30, y + height / 2, 12);
            return;
        }
        Map<String, Integer> data = new LinkedHashMap<>();
        for (Object[] row : topNList) {
            String source = (String) row[0];
            Long count = (Long) row[1];
            data.put(source != null ? source : "未知来源", count.intValue());
        }
        float total = data.values().stream().mapToInt(Integer::intValue).sum();
        float diameter = Math.min(width, height);
        float radius = diameter / 2;
        float cx = x + radius;
        float cy = y + radius;
        float currentAngle = 0;
        int colorIndex = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            float value = entry.getValue();
            float angle = 360 * (value / total);
            cs.setNonStrokingColor(PIE_COLORS.get(colorIndex % PIE_COLORS.size()));
            drawSector(cs, cx, cy, radius, currentAngle, angle);
            cs.fill();
            String label = String.format("%s(%.1f%%)", entry.getKey(), (value / total) * 100);
            drawPieLabel(cs, cx, cy, radius, currentAngle + angle / 2, label);
            currentAngle += angle;
            colorIndex++;
        }
    }

    private void drawTable(PDPageContentStream cs, float x, float y, float width, float height, String days, String level) throws IOException {
        List<Object[]> data = missionDetailRepository.findTopKeywordsByAlertType(days, level);
        if (data == null) data = Collections.emptyList(); // 防止 null
        if (data.isEmpty()) {
            drawText(cs, "暂无数据", x + width / 2 - 30, y + height / 2, 12);
            return;
        }
        float rowHeight = 30;
        float tableWidth = width;
        float colWidth = tableWidth / 3;
        float tableHeight = (data.size() + 1) * rowHeight;

        cs.setNonStrokingColor(Color.LIGHT_GRAY);
        cs.addRect(x, y, tableWidth, tableHeight);
        cs.fill();
        cs.setLineWidth(1f);
        cs.setStrokingColor(Color.BLACK);
        cs.addRect(x, y, tableWidth, tableHeight);
        cs.stroke();
        for (int i = 1; i < 3; i++) {
            cs.moveTo(x + i * colWidth, y);
            cs.lineTo(x + i * colWidth, y + tableHeight);
            cs.stroke();
        }
        for (int i = 0; i <= data.size(); i++) {
            cs.moveTo(x, y + i * rowHeight);
            cs.lineTo(x + tableWidth, y + i * rowHeight);
            cs.stroke();
        }

        cs.beginText();
        cs.setFont(chineseFont, 12);
        cs.setNonStrokingColor(Color.BLACK);
        String[] headers = {"日期", "关键词", level + "次数"};
        for (int i = 0; i < headers.length; i++) {
            float textWidth = chineseFont.getStringWidth(headers[i]) / 1000 * 12;
            float textX = x + i * colWidth + (colWidth - textWidth) / 2;
            cs.newLineAtOffset(textX - (i == 0 ? 0 : x + (i - 1) * colWidth + (colWidth - chineseFont.getStringWidth(headers[i - 1]) / 1000 * 12) / 2),
                    i == 0 ? y + tableHeight - rowHeight + 8 : 0);
            cs.showText(headers[i]);
        }
        cs.endText();

        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd");
        for (int i = 0; i < data.size(); i++) {
            Object[] row = data.get(i);
            String date = dateFormat.format(row[0]);
            String keyword = row[1] != null ? (String) row[1] : "未知关键词";
            String warningCount = String.valueOf(((Long) row[2]).intValue());
            float yPos = y + tableHeight - (i + 2) * rowHeight + 8;

            cs.beginText();
            cs.setFont(chineseFont, 10);
            cs.setNonStrokingColor(Color.BLACK);
            float dateWidth = chineseFont.getStringWidth(date) / 1000 * 10;
            cs.newLineAtOffset(x + (colWidth - dateWidth) / 2, yPos);
            cs.showText(date);
            float keywordWidth = chineseFont.getStringWidth(keyword) / 1000 * 10;
            cs.newLineAtOffset((x + colWidth + (colWidth - keywordWidth) / 2) - (x + (colWidth - dateWidth) / 2), 0);
            cs.showText(keyword);
            float countWidth = chineseFont.getStringWidth(warningCount) / 1000 * 10;
            cs.newLineAtOffset((x + 2 * colWidth + (colWidth - countWidth) / 2) - (x + colWidth + (colWidth - keywordWidth) / 2), 0);
            cs.showText(warningCount);
            cs.endText();
        }
    }

    private void drawText(PDPageContentStream cs, String text, float x, float y, int fontSize) throws IOException {
        cs.beginText();
        cs.setFont(chineseFont, fontSize);
        cs.setNonStrokingColor(Color.BLACK);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void drawSector(PDPageContentStream cs, float cx, float cy, float r, float startAngle, float sweep) throws IOException {
        cs.moveTo(cx, cy);
        float startRad = (float) Math.toRadians(startAngle);
        cs.lineTo(cx + r * (float) Math.cos(startRad), cy + r * (float) Math.sin(startRad));
        int segments = (int) Math.ceil(sweep / 2);
        for (int i = 1; i <= segments; i++) {
            float angle = startAngle + (sweep * i / segments);
            float rad = (float) Math.toRadians(angle);
            cs.lineTo(cx + r * (float) Math.cos(rad), cy + r * (float) Math.sin(rad));
        }
        cs.closePath();
    }

    private void drawPieLabel(PDPageContentStream cs, float cx, float cy, float r, float angle, String text) throws IOException {
        float labelRadius = r + 18;
        float rad = (float) Math.toRadians(angle);
        float x = cx + labelRadius * (float) Math.cos(rad);
        float y = cy + labelRadius * (float) Math.sin(rad);
        cs.beginText();
        cs.setFont(chineseFont, 10);
        cs.setNonStrokingColor(Color.DARK_GRAY);
        float textWidth = chineseFont.getStringWidth(text) / 1000 * 10;
        cs.newLineAtOffset(x - textWidth / 2, y - 5);
        cs.showText(text);
        cs.endText();
    }

    private void drawTitle(PDPageContentStream cs, String title, float y) throws IOException {
        cs.beginText();
        cs.setFont(chineseFont, 22);
        float titleWidth = chineseFont.getStringWidth(title) / 1000 * 22;
        cs.newLineAtOffset((PAGE_WIDTH - titleWidth) / 2, y);
        cs.showText(title);
        cs.endText();
    }

    private void drawSubtitle(PDPageContentStream cs, String subtitle, float y) throws IOException {
        cs.beginText();
        cs.setFont(chineseFont, 16);
        float subtitleWidth = chineseFont.getStringWidth(subtitle) / 1000 * 16;
        cs.newLineAtOffset((PAGE_WIDTH - subtitleWidth) / 2, y);
        cs.showText(subtitle);
        cs.endText();
    }

    private String truncateText(String text, float maxWidth, int fontSize) throws IOException {
        float width = chineseFont.getStringWidth(text) / 1000 * fontSize;
        if (width <= maxWidth) return text;
        int len = text.length();
        while (len > 0 && width > maxWidth) {
            len--;
            width = chineseFont.getStringWidth(text.substring(0, len) + "...") / 1000 * fontSize;
        }
        return text.substring(0, len) + "...";
    }

    private void loadChineseFont(PDDocument doc) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/static/fonts/msyh.TTF")) {
            if (is == null) throw new IOException("字体文件未找到");
            this.chineseFont = PDType0Font.load(doc, is);
        }
    }
}
