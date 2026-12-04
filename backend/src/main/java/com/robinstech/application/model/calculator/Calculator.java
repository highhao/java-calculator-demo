package com.robinstech.application.model.calculator;

import com.robinstech.application.enums.ErrorCodeEnum;
import com.robinstech.application.enums.OperationEnum;
import com.robinstech.application.validate.CalculatorValidator;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

/**
 * 單一計算器的目前值與可回復歷史。
 */
public final class Calculator {
    private final UUID id;
    private final int historyLimit;
    private final int scale;
    private final Deque<BigDecimal> undoHistory = new ArrayDeque<>();
    private final Deque<BigDecimal> redoHistory = new ArrayDeque<>();
    private BigDecimal value = BigDecimal.ZERO;

    public Calculator(final UUID id, final int historyLimit, final int scale) {
        this.id = id;
        this.historyLimit = historyLimit;
        this.scale = scale;
    }

    public UUID id() {
        return id;
    }

    /**
     * 先驗證並計算，成功後才更新值及歷史；同一計算器的操作依序執行。
     */
    public synchronized CalculatorSnapshot calculate(final OperationEnum operation, final String operand) {
        final BigDecimal input = CalculatorValidator.validateOperand(operation, operand);
        final BigDecimal nextValue = CalculatorOperations.calculate(operation, value, input, scale);
        CalculatorValidator.validateResult(nextValue);
        save(undoHistory, value);
        redoHistory.clear();
        value = nextValue;
        return snapshot();
    }

    /**
     * 清除前保留快照，因此可以 Undo。
     */
    public synchronized CalculatorSnapshot clear() {
        save(undoHistory, value);
        redoHistory.clear();
        value = BigDecimal.ZERO;
        return snapshot();
    }

    public synchronized CalculatorSnapshot undo() {
        CalculatorValidator.validateHistory(undoHistory, ErrorCodeEnum.UNDO_EMPTY);
        save(redoHistory, value);
        value = undoHistory.removeLast();
        return snapshot();
    }

    public synchronized CalculatorSnapshot redo() {
        CalculatorValidator.validateHistory(redoHistory, ErrorCodeEnum.REDO_EMPTY);
        save(undoHistory, value);
        value = redoHistory.removeLast();
        return snapshot();
    }

    public synchronized CalculatorSnapshot snapshot() {
        final String displayValue = value.signum() == 0 ? "0" : value.stripTrailingZeros().toPlainString();
        return new CalculatorSnapshot(id, displayValue, undoHistory.size(), redoHistory.size());
    }

    /**
     * 使用有上限的快照歷史，超過時移除最早一筆。
     */
    private void save(final Deque<BigDecimal> history, final BigDecimal number) {
        if (history.size() == historyLimit) {
            history.removeFirst();
        }
        history.addLast(number);
    }
}
