package tanager.shared.security;

import java.time.Duration;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CookieService {

    private final SecurityProperties properties;
    private final JwtService jwtService;

    public String cookieName() {
        return properties.getCookie().getName();
    }

    public ResponseCookie issue(String token) {
        return base().value(token)
                .maxAge(Duration.ofSeconds(jwtService.expirationSeconds()))
                .build();
    }

    public ResponseCookie clear() {
        return base().value("")
                .maxAge(Duration.ZERO)
                .build();
    }

    private ResponseCookie.ResponseCookieBuilder base() {
        SecurityProperties.Cookie cookie = properties.getCookie();

        return ResponseCookie.from(cookie.getName(), "")
                .httpOnly(true)
                .secure(cookie.isSecure())
                .sameSite(cookie.getSameSite())
                .path("/");
    }
}
