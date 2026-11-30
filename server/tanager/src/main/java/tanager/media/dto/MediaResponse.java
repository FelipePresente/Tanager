package tanager.media.dto;

import tanager.media.MediaAsset;

public record MediaResponse(String id, String url, String storageKey, String contentType, long sizeBytes) {

    public static MediaResponse from(MediaAsset asset) {
        return new MediaResponse(
                asset.getId().toString(),
                asset.getUrl(),
                asset.getStorageKey(),
                asset.getContentType(),
                asset.getSizeBytes());
    }
}
