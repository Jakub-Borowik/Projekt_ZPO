package pl.zpo.muzeum.exception;

/** Rzucany, gdy szukany obiekt nie istnieje. GlobalExceptionHandler zamienia go na HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Long id) {
        super(resource + " o id " + id + " nie istnieje");
    }
}
