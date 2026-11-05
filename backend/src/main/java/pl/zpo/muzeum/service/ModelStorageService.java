package pl.zpo.muzeum.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import pl.zpo.muzeum.dto.ModelUploadResponse;

/**
 * Zapisuje wgrane modele 3D na dysku w folderze app.models.dir (domyślnie ./uploads).
 * Pliki są potem dostępne pod adresem /models/{nazwa} (patrz WebConfig).
 */
@Service
public class ModelStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("glb", "gltf");

    private final Path modelsDir;

    /** @Value wstrzykuje wartość z application.properties. */
    public ModelStorageService(@Value("${app.models.dir}") String modelsDir) {
        this.modelsDir = Path.of(modelsDir).toAbsolutePath().normalize();
    }

    public ModelUploadResponse store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Plik jest pusty");
        }
        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "model" : file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(originalName);
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Dozwolone są tylko pliki .glb i .gltf");
        }

        // Losowa nazwa – brak kolizji i brak problemów z polskimi znakami/spacjami.
        String storedName = UUID.randomUUID() + "." + extension.toLowerCase(Locale.ROOT);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(modelsDir);
            Files.copy(in, modelsDir.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Nie udało się zapisać pliku", e);
        }
        return new ModelUploadResponse("/models/" + storedName, originalName, file.getSize());
    }

    public Path getModelsDir() {
        return modelsDir;
    }
}
