package tanager.media;

import java.time.Duration;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import tanager.media.dto.MediaResponse;
import tanager.shared.security.UserPrincipal;
import tanager.shared.storage.StorageService;

@RestController
@RequiredArgsConstructor
public class MediaController {

    private static final CacheControl IMMUTABLE = CacheControl.maxAge(Duration.ofDays(365)).immutable();

    private final MediaService mediaService;
    private final StorageService storageService;

    @PostMapping("/api/v1/media")
    public ResponseEntity<MediaResponse> upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {

        MediaResponse response = mediaService.upload(file, principal);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/api/v1/media/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        mediaService.delete(id, principal);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/media/files/{key}")
    public ResponseEntity<Resource> serve(@PathVariable String key) {
        MediaAsset asset = mediaService.require(key);
        Resource resource = storageService.load(asset.getStorageKey());

        return ResponseEntity.ok()
                .cacheControl(IMMUTABLE)
                .contentType(MediaType.parseMediaType(asset.getContentType()))
                .body(resource);
    }
}
