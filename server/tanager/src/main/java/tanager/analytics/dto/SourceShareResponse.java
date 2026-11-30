package tanager.analytics.dto;

import tanager.interaction.ViewSource;

public record SourceShareResponse(ViewSource source, long views, double share) {
}
