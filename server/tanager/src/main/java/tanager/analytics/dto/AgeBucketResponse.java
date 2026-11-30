package tanager.analytics.dto;

public record AgeBucketResponse(String label, long count, double share) {
}
