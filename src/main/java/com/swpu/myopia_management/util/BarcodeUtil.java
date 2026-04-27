package com.swpu.myopia_management.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * 条形码生成工具类
 * 基于 ZXing 生成 Code128 条形码，输出 Base64 编码的 PNG 图片
 */
@Slf4j
public class BarcodeUtil {

    private static final int WIDTH = 400;
    private static final int HEIGHT = 120;

    /**
     * 根据内容生成 Code128 条形码的 Base64 编码 PNG 图片
     *
     * @param content 条形码内容（如券码）
     * @return Base64 编码的 PNG 图片字符串，格式为 "data:image/png;base64,..."
     */
    public static String generateBarcodeBase64(String content) {
        try {
            Code128Writer writer = new Code128Writer();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.CODE_128, WIDTH, HEIGHT);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", outputStream);
            byte[] imageBytes = outputStream.toByteArray();

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            log.error("生成条形码失败: content={}, error={}", content, e.getMessage());
            return null;
        }
    }
}
