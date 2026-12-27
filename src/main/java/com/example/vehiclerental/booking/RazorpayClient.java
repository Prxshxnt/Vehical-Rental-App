package com.example.vehiclerental.booking;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RazorpayClient {
    private final String keyId, secret;

    public RazorpayClient(@Value("${app.razorpay.key-id}") String keyId,
                          @Value("${app.razorpay.secret}") String secret) {
        this.keyId = keyId; this.secret = secret;
    }

    public boolean enabled() { return !keyId.isBlank() && !secret.isBlank(); }
    public String keyId() { return keyId; }

    public String createOrder(Long bookingId, BigDecimal rupees) {
        Map<?, ?> res = RestClient.create().post().uri("https://api.razorpay.com/v1/orders")
                .headers(h -> h.setBasicAuth(keyId, secret))
                .body(Map.of("amount", rupees.movePointRight(2).longValueExact(),
                             "currency", "INR", "receipt", "booking-" + bookingId))
                .retrieve().body(Map.class);
        return (String) res.get("id");
    }

    public boolean valid(String orderId, String paymentId, String signature) {
        try {
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(
                    mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(expected.getBytes(), signature.getBytes());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
