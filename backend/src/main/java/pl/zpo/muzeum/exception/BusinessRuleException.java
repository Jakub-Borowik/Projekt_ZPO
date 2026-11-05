package pl.zpo.muzeum.exception;

/**
 * Rzucany, gdy dane są poprawne formalnie, ale łamią regułę biznesową
 * (np. postument jest już zajęty). GlobalExceptionHandler zamienia go na HTTP 409.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
