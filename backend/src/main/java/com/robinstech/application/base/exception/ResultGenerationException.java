package com.robinstech.application.base.exception;

/** 回應組裝階段發生未預期錯誤，保留原因供伺服器記錄。 */
public class ResultGenerationException extends RuntimeException {
    public ResultGenerationException(final Throwable cause) {
        super("Result generation failed", cause);
    }
}
