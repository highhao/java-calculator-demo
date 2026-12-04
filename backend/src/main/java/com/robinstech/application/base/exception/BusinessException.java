package com.robinstech.application.base.exception;

import com.robinstech.application.enums.ErrorCodeEnum;

import lombok.Getter;

/**
 * 可預期的業務操作錯誤。
 */
@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCodeEnum errorCode;

    public BusinessException(final ErrorCodeEnum errorCode) {
        super(errorCode.getCode());
        this.errorCode = errorCode;
    }
}
