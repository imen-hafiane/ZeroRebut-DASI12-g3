package tn.esprit.zerorebut.collecte.service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class Jetons {
    private final byte[] cle;
    Jetons(@Value("${ms5.qr-secret}") String secret) {
        cle = secret.getBytes(StandardCharsets.UTF_8);
        if (cle.length < 32) throw new IllegalArgumentException("MS5_QR_SECRET doit contenir au moins 32 octets");
    }
    String pour(Long id, String nonce) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(cle, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(
                    ("MS5/retrait/" + id + "/" + nonce).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    String empreinte(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
