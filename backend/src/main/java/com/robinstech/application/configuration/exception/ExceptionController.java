package com.robinstech.application.configuration.exception;

import com.robinstech.application.base.dto.ResponseDto;
import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.enums.ErrorCodeEnum;

import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class ExceptionController {
    private final MessageSource messageSource;
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseDto<Void>> invalid(final BusinessException exception) {
        return response(exception.getErrorCode());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ResponseDto<Void>> validation() {
        return response(ErrorCodeEnum.INVALID_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto<Void>> unexpected(final Exception exception) {
        log.error("Unexpected calculator error", exception);
        return response(ErrorCodeEnum.INTERNAL_ERROR);
    }

    private ResponseEntity<ResponseDto<Void>> response(final ErrorCodeEnum errorCode) {
        final String message = messageSource.getMessage(errorCode.getCode(), null, errorCode.getCode(), LocaleContextHolder.getLocale());
        return ResponseEntity.status(errorCode.getStatus()).body(ResponseDto.failure(errorCode.getCode(), message));
    }
}
