package hei.school.application;

public class ApplicationException extends RuntimeException {

    public enum ErrorKind {
        VALIDATION, NOT_FOUND, CONFLICT, UNPROCESSABLE
    }

    private final ErrorKind kind;

    private ApplicationException(ErrorKind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public ErrorKind kind() {
        return kind;
    }

    public static ApplicationException validation(String message) {
        return new ApplicationException(ErrorKind.VALIDATION, message);
    }

    public static ApplicationException notFound(String message) {
        return new ApplicationException(ErrorKind.NOT_FOUND, message);
    }

    public static ApplicationException conflict(String message) {
        return new ApplicationException(ErrorKind.CONFLICT, message);
    }

    public static ApplicationException unprocessable(String message) {
        return new ApplicationException(ErrorKind.UNPROCESSABLE, message);
    }
}
