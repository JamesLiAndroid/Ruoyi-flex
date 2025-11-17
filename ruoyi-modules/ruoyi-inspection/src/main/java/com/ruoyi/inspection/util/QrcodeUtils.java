package com.ruoyi.inspection.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.ruoyi.inspection.domain.InspectionPoint;
import com.ruoyi.inspection.domain.vo.QrcodeContentVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 二维码生成工具类
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@RequiredArgsConstructor
@Component
public class QrcodeUtils {

    private static final int QRCODE_SIZE = 300;

    /**
     * 生成二维码图片(300x300px)
     * <p>二维码内容存储在JSON中，包含：type、pointId、cardId、checksum
     *
     * @param content 二维码内容
     * @return 二维码图片
     * @throws WriterException 二维码生成异常
     */
    public BufferedImage generateQrcode(String content) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);

        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, QRCODE_SIZE, QRCODE_SIZE, hints);

        // 手动生成BufferedImage，避免MatrixToImageWriter的兼容性问题
        return createImageFromBitMatrix(bitMatrix);
    }

    /**
     * 从BitMatrix创建BufferedImage
     */
    private BufferedImage createImageFromBitMatrix(BitMatrix bitMatrix) {
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // 设置白色背景(0xFFFFFFFF)和黑色前景(0xFF000000)
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        return image;
    }

    /**
     * 生成完整图片(包含点位信息,400x450px)
     * <p>注：此功能已弃用，二维码只需要存储基本信息即可
     *
     * @param point 点位信息
     * @param qrcode 二维码图片
     * @return 完整图片
     */
    @Deprecated
    public BufferedImage generateFullImage(InspectionPoint point, BufferedImage qrcode) {
        // 简化实现：不绘制额外信息，二维码本身已包含所需信息
        return qrcode;
    }

    /**
     * 生成二维码内容JSON
     *
     * @param point 点位信息
     * @return JSON字符串
     */
    public String generateQrcodeContent(InspectionPoint point) {
        QrcodeContentVo content = new QrcodeContentVo();
        content.setType("inspection_point");
        content.setPointId(point.getPointId());
        content.setCardId(point.getCardId());  // 使用cardId而不是pointCode
        content.setChecksum(calculateChecksum(point.getPointId(), point.getCardId()));

        return com.ruoyi.common.json.utils.JsonUtils.toJsonString(content);
    }

    /**
     * 计算校验和(MD5前8位)
     *
     * @param pointId 点位ID
     * @param cardId 卡ID
     * @return 校验和
     */
    public String calculateChecksum(Long pointId, String cardId) {
        String secretKey = "inspection_secret_2025"; // TODO: 从配置读取
        String rawString = pointId + "_" + cardId + "_" + secretKey;
        String md5Hash = DigestUtils.md5Hex(rawString);
        return md5Hash.substring(0, 8);
    }

    /**
     * 验证校验和
     *
     * @param pointId 点位ID
     * @param cardId 卡ID
     * @param checksum 校验和
     * @return 是否有效
     */
    public boolean verifyChecksum(Long pointId, String cardId, String checksum) {
        String calculated = calculateChecksum(pointId, cardId);
        return calculated.equals(checksum);
    }

    /**
     * 将图片转换为Base64字符串
     *
     * @param image 图片
     * @return Base64字符串
     */
    public String imageToBase64(BufferedImage image) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            javax.imageio.ImageIO.write(image, "PNG", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            throw new RuntimeException("图片转换失败", e);
        }
    }
}
