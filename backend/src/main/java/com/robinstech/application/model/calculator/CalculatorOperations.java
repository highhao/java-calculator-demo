package com.robinstech.application.model.calculator;

import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.enums.ErrorCodeEnum;
import com.robinstech.application.enums.OperationEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 四則運算的共用規則，不保存計算器狀態。
 */
final class CalculatorOperations {
    private CalculatorOperations() {
    }

    static BigDecimal calculate(final OperationEnum operation, final BigDecimal left,
                                final BigDecimal right, final int scale) {
        return switch (operation) {
            case ADD -> left.add(right);
            case SUBTRACT -> left.subtract(right);
            case MULTIPLY -> left.multiply(right);
            case DIVIDE -> divide(left, right, scale);
        };
    }

    private static BigDecimal divide(final BigDecimal left, final BigDecimal right, final int scale) {
        if (right.signum() == 0) {
            throw new BusinessException(ErrorCodeEnum.DIVISION_BY_ZERO);
        }
        return left.divide(right, scale, RoundingMode.HALF_UP);
    }
}
