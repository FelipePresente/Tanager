package tanager.shared.config;

public record RateLimitRule(String key, int capacity, int refillSeconds) {

    public RateLimitRule {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacidade deve ser positiva");
        }
        if (refillSeconds <= 0) {
            throw new IllegalArgumentException("janela deve ser positiva");
        }
    }
}
