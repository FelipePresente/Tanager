package tanager.shared.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final SecurityProperties properties;

    public String issue(UserPrincipal principal) {
        SecurityProperties.Token token = properties.getToken();
        Algorithm algorithm = Algorithm.HMAC256(token.getSecret());

        return JWT.create()
                .withIssuer(token.getIssuer())
                .withSubject(principal.id().toString())
                .withClaim("role", principal.role().name())
                .withIssuedAt(Instant.now())
                .withExpiresAt(Instant.now().plus(Duration.ofMinutes(token.getExpirationMinutes())))
                .sign(algorithm);
    }

    public Optional<UUID> subjectOf(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        SecurityProperties.Token configuration = properties.getToken();

        try {
            String subject = JWT.require(Algorithm.HMAC256(configuration.getSecret()))
                    .withIssuer(configuration.getIssuer())
                    .build()
                    .verify(token)
                    .getSubject();

            return Optional.of(UUID.fromString(subject));
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public long expirationSeconds() {
        return Duration.ofMinutes(properties.getToken().getExpirationMinutes()).toSeconds();
    }
}
