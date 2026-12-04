package com.robinstech.application.base.dto;

public record ResponseDto<T>(boolean success, T data, String code, String error) {
    public static <T> ResponseDto<T> success(final T data) {
        return new ResponseDto<>(true, data, null, null);
    }

    public static ResponseDto<Void> failure(final String code, final String message) {
        return new ResponseDto<>(false, null, code, message);
    }
}
