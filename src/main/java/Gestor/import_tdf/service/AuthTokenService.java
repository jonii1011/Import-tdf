package Gestor.import_tdf.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthTokenService {

    @Value("${app.auth.secret}")
    private String secret;

    @Value("${app.auth.token-expiration-hours}")
    private long tokenExpirationHours;

    public String crearToken(String username) {
        long expiresAt = Instant.now()
                .plusSeconds(tokenExpirationHours * 60 * 60)
                .getEpochSecond();

        String payload = username + ":" + expiresAt;
        String payloadCodificado = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));

        return payloadCodificado + "." + firmar(payloadCodificado);
    }

    public boolean tokenValido(String token) {
        try {
            String[] partes = token.split("\\.");

            if (partes.length != 2) {
                return false;
            }

            String payloadCodificado = partes[0];
            String firma = partes[1];

            if (!firmar(payloadCodificado).equals(firma)) {
                return false;
            }

            String payload = new String(
                    Base64.getUrlDecoder().decode(payloadCodificado),
                    StandardCharsets.UTF_8
            );
            String[] datos = payload.split(":");

            if (datos.length != 2) {
                return false;
            }

            long expiresAt = Long.parseLong(datos[1]);
            return Instant.now().getEpochSecond() < expiresAt;
        } catch (Exception error) {
            return false;
        }
    }

    private String firmar(String valor) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(mac.doFinal(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception error) {
            throw new IllegalStateException("No se pudo firmar el token", error);
        }
    }
}
