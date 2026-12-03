package tanager.shared.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientIps {

    private static final String FORWARDED_FOR = "X-Forwarded-For";

    private ClientIps() {
    }

    public static String of(HttpServletRequest request) {

        String remote = request.getRemoteAddr();

        if (remote != null && !remote.isBlank()) {
            return remote.trim();
        }

        String forwarded = request.getHeader(FORWARDED_FOR);

        if (forwarded != null && !forwarded.isBlank()) {
            String[] hops = forwarded.split(",");

            for (String hop : hops) {
                if (!hop.isBlank()) {
                    return hop.trim();
                }
            }
        }

        return "desconhecido";
    }

    public static String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash).substring(0, 32);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponível na JVM", exception);
        }
    }
}
