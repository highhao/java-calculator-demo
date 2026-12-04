package com.robinstech.application.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 四則運算代碼及顯示名稱。 */
@Getter
@RequiredArgsConstructor
public enum OperationEnum {
    ADD("加"),
    SUBTRACT("減"),
    MULTIPLY("乘"),
    DIVIDE("除");

    private final String description;
}
