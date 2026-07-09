package ua.university.sms.exception;

/** Сутність не знайдена в БД → HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String entity, Object id) {
        super(entity + " з id=" + id + " не знайдено");
    }

    public NotFoundException(String message) {
        super(message);
    }
}
