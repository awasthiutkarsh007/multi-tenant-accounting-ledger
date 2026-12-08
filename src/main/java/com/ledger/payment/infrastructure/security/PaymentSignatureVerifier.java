
package com.ledger.payment.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
public class PaymentSignatureVerifier {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String SIGNATURE_PREFIX = "sha256=";

    private final String secret;

    public PaymentSignatureVerifier(
            @Value("${payment.webhook.secret}") String secret
    ) {
        this.secret = secret;
    }

    public boolean isValid(byte[] rawBody, String signature) {

        if (rawBody == null || signature == null
                || !signature.startsWith(SIGNATURE_PREFIX)) {
            return false;
        }

        try {
            String suppliedHash =
                    signature.substring(SIGNATURE_PREFIX.length());

            byte[] suppliedBytes = HexFormat.of().parseHex(suppliedHash);

            Mac mac = Mac.getInstance(HMAC_ALGORITHM);

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    HMAC_ALGORITHM
            );

            mac.init(key);

            byte[] expectedBytes = mac.doFinal(rawBody);

            return MessageDigest.isEqual(expectedBytes, suppliedBytes);

        } catch (Exception exception) {
            return false;
        }
    }
}
