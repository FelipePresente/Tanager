package tanager.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RateLimitRuleResolverTest {

    private RateLimitRuleResolver resolver;

    @BeforeEach
    void setUp() {
        RateLimitProperties properties = new RateLimitProperties();
        properties.setDefaultCapacity(120);
        properties.setDefaultRefillSeconds(60);
        properties.setRules(java.util.List.of(
                rule("GET", "/api/v1/events/map", 300, 60),
                rule("GET", "/api/v1/events/**", 240, 60),
                rule("GET", "/api/v1/**", 180, 60),
                rule("POST", "/api/v1/auth/login", 10, 60),
                rule("POST", "/api/v1/**", 60, 60)));

        resolver = new RateLimitRuleResolver(properties);
    }

    @Test
    void mapaUsaACotaMaisAlta() {
        assertThat(resolver.resolve("GET", "/api/v1/events/map").capacity()).isEqualTo(300);
    }

    @Test
    void detalheDoEventoUsaARegraDeEventos() {
        assertThat(resolver.resolve("GET", "/api/v1/events/festival-mar").capacity()).isEqualTo(240);
    }

    @Test
    void categoriaUsaARegraGenericaDeLeitura() {
        assertThat(resolver.resolve("GET", "/api/v1/categories").capacity()).isEqualTo(180);
    }

    @Test
    void loginUsaORegraEspecificaAntesDaGenerica() {
        assertThat(resolver.resolve("POST", "/api/v1/auth/login").capacity()).isEqualTo(10);
    }

    @Test
    void escritaGenericaUsaACotaDeSessenta() {
        assertThat(resolver.resolve("POST", "/api/v1/events").capacity()).isEqualTo(60);
    }

    @Test
    void semRegraCorrespondenteUsaOPadrao() {
        assertThat(resolver.resolve("DELETE", "/api/v1/events/1").capacity()).isEqualTo(120);
    }

    @Test
    void regraPorMetodoNaoAfetaOutroMetodo() {
        assertThat(resolver.resolve("PUT", "/api/v1/auth/login").capacity()).isEqualTo(120);
    }

    @Test
    void aChaveDaRegraIdentificaMetodoEPadrao() {
        assertThat(resolver.resolve("GET", "/api/v1/events/map").key()).isEqualTo("GET /api/v1/events/map");
    }

    private RateLimitProperties.Rule rule(String method, String pattern, int capacity, int refillSeconds) {
        RateLimitProperties.Rule rule = new RateLimitProperties.Rule();

        rule.setMethod(method);
        rule.setPattern(pattern);
        rule.setCapacity(capacity);
        rule.setRefillSeconds(refillSeconds);

        return rule;
    }
}
