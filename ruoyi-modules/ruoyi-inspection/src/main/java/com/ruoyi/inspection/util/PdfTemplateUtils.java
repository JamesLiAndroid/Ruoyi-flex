package com.ruoyi.inspection.util;

import com.ruoyi.inspection.domain.InspectionPoint;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * PDF模板生成工具类
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Component
public class PdfTemplateUtils {

    /**
     * 生成PDF打印模板(A4纸张,2列x4行布局)
     *
     * @param points 点位列表
     * @return PDF文件流
     * @throws IOException IO异常
     */
    public ByteArrayOutputStream generatePdfTemplate(List<InspectionPoint> points, List<BufferedImage> qrcodeImages) throws IOException {
        PDDocument document = new PDDocument();

        int cols = 2; // 2列
        int rows = 4; // 4行
        int itemsPerPage = cols * rows; // 每页8个

        // 页面尺寸(A4: 595x842 points)
        float pageWidth = PDRectangle.A4.getWidth();
        float pageHeight = PDRectangle.A4.getHeight();

        // 单个二维码区域: 90mm x 65mm (1mm = 2.834645669291339points)
        float qrcodeWidth = 90 * 2.834645669291339f;
        float qrcodeHeight = 65 * 2.834645669291339f;

        // 页边距: 左右各10mm,上下各15mm
        float marginLeft = 10 * 2.834645669291339f;
        float marginTop = 15 * 2.834645669291339f;

        // 间距: 5mm
        float gap = 5 * 2.834645669291339f;

        for (int i = 0; i < points.size(); i++) {
            // 计算当前页和位置
            int pageIndex = i / itemsPerPage;
            int indexInPage = i % itemsPerPage;
            int row = indexInPage / cols;
            int col = indexInPage % cols;

            // 创建新页
            if (indexInPage == 0) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
            }

            PDPage page = document.getPage(pageIndex);

            // 计算位置(从顶部开始计算)
            float x = marginLeft + col * (qrcodeWidth + gap);
            float y = pageHeight - marginTop - row * (qrcodeHeight + gap);

            // 绘制内容
            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            InspectionPoint point = points.get(i);
            BufferedImage qrcodeImage = qrcodeImages.get(i);

            try {
                // 转换图片为PDF格式
                PDImageXObject pdImage = PDImageXObject.createFromByteArray(
                    document, convertImageToBytes(qrcodeImage), point.getPointCode()
                );

                // 绘制点位信息(顶部)
                contentStream.setFont(PDType0Font.load(document, getClass().getResourceAsStream("/fonts/simsun.ttf")), 10);
                contentStream.beginText();
                contentStream.newLineAtOffset(x, y);
                contentStream.showText(point.getPointName());
                contentStream.endText();

                // 绘制点位编号
                contentStream.beginText();
                contentStream.newLineAtOffset(x, y - 12);
                contentStream.showText(point.getPointCode());
                contentStream.endText();

                // 绘制二维码图片(居中)
                float imageX = x + (qrcodeWidth - 60 * 2.834645669291339f) / 2;
                float imageY = y - 72;
                contentStream.drawImage(pdImage, imageX, imageY, 60 * 2.834645669291339f, 60 * 2.834645669291339f);

                // 绘制系统信息(底部)
                contentStream.beginText();
                contentStream.newLineAtOffset(x, y - qrcodeHeight + 10);
                contentStream.showText("设备巡检管理系统");
                contentStream.endText();

            } catch (Exception e) {
                contentStream.close();
                throw new RuntimeException("绘制PDF内容失败", e);
            }
        }

        // 保存PDF
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        document.save(outputStream);
        document.close();

        return outputStream;
    }

    /**
     * 将BufferedImage转换为字节数组
     *
     * @param image 图片
     * @return 字节数组
     */
    private byte[] convertImageToBytes(BufferedImage image) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            javax.imageio.ImageIO.write(image, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("图片转换失败", e);
        }
    }
}
