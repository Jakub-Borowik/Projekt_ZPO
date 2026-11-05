package pl.zpo.muzeum.dto;

/** Odpowiedź po wgraniu pliku 3D – adres, który zapisujemy potem w polu modelUrl eksponatu. */
public record ModelUploadResponse(String url, String originalName, long size) {
}
