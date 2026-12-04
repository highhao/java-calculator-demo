package com.robinstech.application.validate;

import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.enums.ErrorCodeEnum;
import com.robinstech.application.enums.OperationEnum;

import java.math.BigDecimal;
import java.util.Deque;

/**
 * 檢查計算器業務規則；呼叫者須在同一狀態鎖內驗證及更新。
 */
public final class CalculatorValidator {
    private CalculatorValidator() {
    }

    public static void validateCapacity(final int currentSize, final int maxCalculators) {
        if (currentSize >= maxCalculators) {
            throw new BusinessException(ErrorCodeEnum.CAPACITY_REACHED);
        }
    }

    public static BigDecimal validateOperand(final OperationEnum operation, final String operand) {
        if (operation == null || operand == null || !operand.matches("-?\\d{1,50}(\\.\\d{1,50})?")) {
            throw new BusinessException(ErrorCodeEnum.INVALID_OPERAND);
        }
        return new BigDecimal(operand);
    }

    public static void validateResult(final BigDecimal result) {
        if (result.precision() > 100 || Math.abs((long) result.scale()) > 100) {
            throw new BusinessException(ErrorCodeEnum.RESULT_LIMIT);
        }
    }

    public static void validateHistory(final Deque<BigDecimal> history, final ErrorCodeEnum errorCode) {
        if (history.isEmpty()) {
            throw new BusinessException(errorCode);
        }
    }
}
