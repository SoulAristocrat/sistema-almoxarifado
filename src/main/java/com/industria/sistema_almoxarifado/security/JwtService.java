package com.industria.sistema_almoxarifado.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JwtService {

    private final String secret;
    private final long expirationSeconds;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration:3600}") long expirationSeconds) {
        this.secret = secret;
        this.expirationSeconds = expirationSeconds;
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public String gerarToken(String login) {
        long agora = Instant.now().getEpochSecond();
        long expiraEm = agora + expirationSeconds;

        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payloadJson = String.format(
                "{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}",
                escaparJson(login), agora, expiraEm
        );

        String headerBase64 = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
        String payloadBase64 = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String conteudo = headerBase64 + "." + payloadBase64;
        String assinatura = assinarHmacSha256(conteudo);

        return conteudo + "." + assinatura;
    }

    public String extrairLoginValido(String token) {
        try {
            if (token == null || token.isBlank()) {
                return null;
            }
            String[] partes = token.split("\\.");
            if (partes.length != 3) {
                return null;
            }

            String conteudo = partes[0] + "." + partes[1];
            String assinaturaEsperada = assinarHmacSha256(conteudo);

            if (!MessageDigest.isEqual(
                    assinaturaEsperada.getBytes(StandardCharsets.UTF_8),
                    partes[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);

            Matcher expMatcher = Pattern.compile("\"exp\"\\s*:\\s*(\\d+)").matcher(payloadJson);
            if (!expMatcher.find()) {
                return null;
            }
            long exp = Long.parseLong(expMatcher.group(1));
            if (Instant.now().getEpochSecond() >= exp) {
                return null;
            }

            Matcher subMatcher = Pattern.compile("\"sub\"\\s*:\\s*\"([^\"]+)\"").matcher(payloadJson);
            return subMatcher.find() ? subMatcher.group(1) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String assinarHmacSha256(String dados) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            return base64UrlEncode(mac.doFinal(dados.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao assinar token JWT", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String escaparJson(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}