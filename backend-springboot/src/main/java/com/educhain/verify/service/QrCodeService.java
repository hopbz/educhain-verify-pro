package com.educhain.verify.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class QrCodeService {
    private final Map<String, String> cache = new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 256;
        }
    };

    public synchronized String toBase64DataUri(String text) {
        String cached = cache.get(text);
        if (cached != null) return cached;
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, 320, 320);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            String dataUri = "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
            cache.put(text, dataUri);
            return dataUri;
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Cannot generate QR code", e);
        }
    }
}
