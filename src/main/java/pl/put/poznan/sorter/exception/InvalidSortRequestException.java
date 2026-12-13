package pl.put.poznan.sorter.exception;

public class InvalidSortRequestException extends RuntimeException {

    public InvalidSortRequestException(String message) {
        super(message);
    }

    public InvalidSortRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}