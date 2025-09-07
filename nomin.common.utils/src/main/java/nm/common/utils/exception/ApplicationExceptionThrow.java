package nm.common.utils.exception;

import org.springframework.http.HttpStatus;

import nm.common.utils.dto.ApplicationException;

public class ApplicationExceptionThrow {

    private ApplicationExceptionThrow() {

    }

    public static void throwBadRequestException(String errorCode, String message) {
        throwExceptionByType(errorCode, message, HttpStatus.BAD_REQUEST);
    }

    public static void throwInternalServiceErrorException(String errorCode, String message) {
        throwExceptionByType(errorCode, message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static void throwExceptionByType(String errorCode, String message, HttpStatus status) {
        throw new ApplicationException(
            errorCode,
            message,
            status
        );
    }
}
