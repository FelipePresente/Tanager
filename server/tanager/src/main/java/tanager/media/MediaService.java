package tanager.media;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import tanager.media.dto.MediaResponse;
import tanager.shared.error.ApiException;
import tanager.shared.security.UserPrincipal;
import tanager.shared.storage.StorageService;
import tanager.shared.storage.StoredFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MediaService {

    private final MediaAssetRepository mediaRepository;
    private final StorageService storageService;

    @Transactional
    public MediaResponse upload(MultipartFile file, UserPrincipal owner) {
        StoredFile stored = storageService.store(file);

        MediaAsset asset = new MediaAsset(
                stored.key(),
                stored.url(),
                file.getContentType(),
                file.getSize(),
                owner.id());

        return MediaResponse.from(mediaRepository.save(asset));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal owner) {
        MediaAsset asset = mediaRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Arquivo não encontrado."));

        if (!asset.isOwnedBy(owner.id()) && !owner.isAdmin()) {
            throw ApiException.forbidden("Você não pode remover este arquivo.");
        }

        storageService.delete(asset.getStorageKey());
        mediaRepository.delete(asset);
    }

    public MediaAsset require(String storageKey) {
        return mediaRepository.findByStorageKey(storageKey)
                .orElseThrow(() -> ApiException.notFound("Arquivo não encontrado."));
    }
}
