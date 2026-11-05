package pl.zpo.muzeum.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pl.zpo.muzeum.dto.ModelUploadResponse;
import pl.zpo.muzeum.service.ModelStorageService;

/**
 * Upload plików 3D. Frontend wysyła plik (form-data, pole "file"),
 * dostaje adres, a potem zapisuje go w eksponacie jako modelUrl.
 */
@RestController
@RequestMapping("/api/models")
public class ModelFileController {

    private final ModelStorageService modelStorageService;

    public ModelFileController(ModelStorageService modelStorageService) {
        this.modelStorageService = modelStorageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ModelUploadResponse upload(@RequestParam("file") MultipartFile file) {
        return modelStorageService.store(file);
    }
}
