package tanager.shared.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import tanager.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class LocalStorageService implements StorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/avif");

    private static final long MAX_BYTES = 8L * 1024 * 1024;

    private final StorageProperties properties;

    @Override
    public StoredFile store(MultipartFile file) {
        validate(file);

        String extension = extensionOf(file.getOriginalFilename(), file.getContentType());
        String key = UUID.randomUUID() + "." + extension;

        try {
            Path root = root();
            Files.createDirectories(root);

            Path destination = root.resolve(key).normalize();

            if (!destination.startsWith(root)) {
                throw ApiException.badRequest("Destino de arquivo inválido.");
            }

            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            return new StoredFile(key, publicUrl(key));
        } catch (IOException exception) {
            throw ApiException.internal("Não foi possível gravar o arquivo.");
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(pathOf(key));
        } catch (IOException exception) {
            throw ApiException.internal("Não foi possível remover o arquivo.");
        }
    }

    @Override
    public Resource load(String key) {
        Path path = pathOf(key);

        if (!Files.isReadable(path)) {
            throw ApiException.notFound("Arquivo não encontrado.");
        }

        return new FileSystemResource(path);
    }

    private Path root() {
        return Path.of(properties.getLocation()).toAbsolutePath().normalize();
    }

    private Path pathOf(String key) {
        Path root = root();
        Path path = root.resolve(key).normalize();

        if (!path.startsWith(root)) {
            throw ApiException.badRequest("Arquivo inválido.");
        }

        return path;
    }

    private String publicUrl(String key) {
        String base = properties.getPublicUrl();

        if (!StringUtils.hasText(base)) {
            return "/media/files/" + key;
        }

        return base.endsWith("/") ? base + key : base + "/" + key;
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Envie um arquivo de imagem.");
        }

        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badRequest("A imagem excede o limite de 8 MB.");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw ApiException.badRequest("Formato não suportado. Use JPEG, PNG, WebP ou AVIF.");
        }
    }

    private String extensionOf(String filename, String contentType) {
        String extension = StringUtils.getFilenameExtension(filename);

        if (extension != null && extension.matches("[A-Za-z0-9]{1,8}")) {
            return extension.toLowerCase(Locale.ROOT);
        }

        return switch (contentType == null ? "" : contentType) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/avif" -> "avif";
            default -> "jpg";
        };
    }
}
