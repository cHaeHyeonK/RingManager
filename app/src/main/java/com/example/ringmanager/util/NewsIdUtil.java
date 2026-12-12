package com.example.ringmanager.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

public class NewsIdUtil {

    public static String createNewsId(String link) {

        if (link == null || link.trim().isEmpty()) {
            return "";
        }

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    link.trim().getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {

                result.append(
                        String.format(
                                Locale.ROOT,
                                "%02x",
                                b & 0xff
                        )
                );
            }

            return result.toString();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "뉴스 ID 생성 실패",
                    e
            );
        }
    }
}