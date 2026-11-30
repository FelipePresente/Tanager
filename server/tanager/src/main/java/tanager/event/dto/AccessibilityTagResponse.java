package tanager.event.dto;

import tanager.event.AccessibilityTag;

public record AccessibilityTagResponse(String slug, String label, String icon) {

    public static AccessibilityTagResponse from(AccessibilityTag tag) {
        return new AccessibilityTagResponse(tag.getSlug(), tag.getLabel(), tag.getIcon());
    }
}
