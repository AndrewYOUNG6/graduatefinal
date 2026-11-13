package com.stylelab.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<?> badRequest(Exception exception) {
        String message = exception instanceof MethodArgumentNotValidException validation
            ? validation.getBindingResult().getAllErrors().get(0).getDefaultMessage() : exception.getMessage();
        return ApiResponse.error(400, message);
    }

    @ExceptionHandler(SecurityException.class) @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<?> forbidden(SecurityException exception) { return ApiResponse.error(403, exception.getMessage()); }
}
