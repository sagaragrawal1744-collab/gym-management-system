package com.sagaragrawal.gymmanagementsystem.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.util.Base64;
import java.util.UUID;

@Service
public class QRService {

    // ==============================
    // 🔥 GENERATE QR (SECURE)
    // ==============================
    public String generateQR(Long memberId) {
        try {

            // 🔐 Add random salt for security
            String salt = UUID.randomUUID().toString().substring(0, 6);

            // Format: memberId:salt
            String rawData = memberId + ":" + salt;

            // Encode to Base64 (VERY IMPORTANT)
            String encodedData = Base64.getEncoder().encodeToString(rawData.getBytes());

            // File path
            String filePath = "uploads/qr_" + memberId + ".png";

            // Generate QR
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix matrix = qrCodeWriter.encode(encodedData, BarcodeFormat.QR_CODE, 250, 250);

            Path path = new File(filePath).toPath();
            MatrixToImageWriter.writeToPath(matrix, "PNG", path);

            return filePath;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ==============================
    // 🔓 DECODE QR (USED IN SCAN)
    // ==============================
    public static String decodeQR(String qrData) {
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(qrData);
            return new String(decodedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Invalid QR");
        }
    }
}