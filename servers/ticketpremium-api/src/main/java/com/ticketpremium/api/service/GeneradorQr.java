package com.ticketpremium.api.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public final class GeneradorQr {

    private static final int LADO = 240;

    private GeneradorQr() {
    }

    public static byte[] png(String contenido) {
        try {
            ByteArrayOutputStream imagen = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, LADO, LADO), "PNG", imagen);
            return imagen.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Could not create the QR image", e);
        }
    }
}
