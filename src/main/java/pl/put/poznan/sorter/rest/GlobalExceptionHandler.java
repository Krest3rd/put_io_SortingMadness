package pl.put.poznan.sorter.rest;

import pl.put.poznan.sorter.exception.InvalidSortRequestException;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidSortRequestException.class)
    public ResponseEntity<?> handleBadRequest(InvalidSortRequestException ex) {
        logger.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "status", 400,
                        "error", ex.getMessage() != null ? ex.getMessage() : "Invalid request"
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleUnreadableJson(HttpMessageNotReadableException ex) {
        logger.warn("Malformed JSON request", ex);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "status", 400,
                        "error", "Malformed JSON request body"
                ));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
            logger.warn("Method not supported", ex);
            return ResponseEntity
                            .status(HttpStatus.METHOD_NOT_ALLOWED)
                            .body(Map.of(
                                            "status", 405,
                                            "error", "Method not supported" + ex.getMethod()
                                        ));
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<?> handleMethodNotSupported(UnsupportedOperationException ex) {
            logger.warn("Method not supported", ex);
            return ResponseEntity
                            .status(HttpStatus.NOT_IMPLEMENTED)
                            .body(Map.of(
                                            "status", 501,
                                            "error", ex.getMessage() != null ? ex.getMessage() : "Unsupported operation"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpected(Exception ex) {
        logger.error("Unexpected error while processing sort request", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "status", 500,
                        "error", "Internal server error"
                ));
    }
}