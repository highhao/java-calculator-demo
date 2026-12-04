package com.robinstech.application.base.exception;

import com.robinstech.application.enums.ErrorCodeEnum;

/** 找不到指定的計算器。 */
public class CalculatorNotFoundException extends BusinessException {
    public CalculatorNotFoundException() {
        super(ErrorCodeEnum.CALCULATOR_NOT_FOUND);
    }
}
