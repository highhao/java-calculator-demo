package com.robinstech.application.base.exception;

/** 業務處理階段發生未預期錯誤，保留原因供伺服器記錄。 */
public class DataProcessException extends RuntimeException {
    public DataProcessException(final Throwable cause) {
        super("Data processing failed", cause);
    }
}
