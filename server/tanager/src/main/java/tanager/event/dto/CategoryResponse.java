package tanager.event.dto;

import tanager.event.Category;

public record CategoryResponse(String id, String slug, String name, String color, long eventCount) {
}
