package com.tutorial.boot_demo.Generator;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
@Service
public class PdfGenerator {

    public byte[] generateEnglishReport(int warnings, int collects) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // 设置字体和字号
                PDType1Font font = PDType1Font.HELVETICA_BOLD;
                int fontSize = 14;

                // 开始文本块
                contentStream.beginText();
                contentStream.setFont(font, fontSize);

                // 标题
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText("Daily Security Report");

                // 预警数
                contentStream.newLineAtOffset(0, -30);
                contentStream.showText("Total Warnings: " + warnings);

                // 采集数
                contentStream.newLineAtOffset(0, -30);
                contentStream.showText("Data Collections: " + collects);

                // 必须结束文本块
                contentStream.endText();
            }

            document.save(baos);
            return baos.toByteArray();
        }
    }
}