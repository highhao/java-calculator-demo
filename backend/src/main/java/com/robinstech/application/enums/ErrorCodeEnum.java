package com.robinstech.application.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/** 穩定錯誤代碼與 HTTP 狀態；訊息由語系資源提供。 */
@Getter
@RequiredArgsConstructor
public enum ErrorCodeEnum {
    INVALID_REQUEST("CALC_001", HttpStatus.BAD_REQUEST),
    INVALID_OPERAND("CALC_002", HttpStatus.BAD_REQUEST),
    DIVISION_BY_ZERO("CALC_003", HttpStatus.BAD_REQUEST),
    RESULT_LIMIT("CALC_004", HttpStatus.BAD_REQUEST),
    UNDO_EMPTY("CALC_005", HttpStatus.BAD_REQUEST),
    REDO_EMPTY("CALC_006", HttpStatus.BAD_REQUEST),
    CAPACITY_REACHED("CALC_007", HttpStatus.BAD_REQUEST),
    CALCULATOR_NOT_FOUND("CALC_008", HttpStatus.NOT_FOUND),
    INTERNAL_ERROR("SYS_001", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final HttpStatus status;
}
