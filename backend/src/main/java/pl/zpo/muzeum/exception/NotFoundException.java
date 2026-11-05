package pl.zpo.muzeum.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Long id) {
        super(resource + " o id " + id + " nie istnieje");
    }
}
