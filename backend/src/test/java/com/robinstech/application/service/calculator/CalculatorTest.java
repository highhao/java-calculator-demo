package com.robinstech.application.service.calculator;

import com.robinstech.application.enums.OperationEnum;
import com.robinstech.application.model.calculator.Calculator;

import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.enums.ErrorCodeEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("計算器運算與歷史")
class CalculatorTest {
    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator(UUID.randomUUID(), 100, 10);
    }

    @Test
    @DisplayName("加減乘除支援小數、負數與零")
    void arithmeticSupportsDecimalsNegativeNumbersAndZero() {
        assertEquals("0.3", calculator.calculate(OperationEnum.ADD, "0.3").value());
        assertEquals("-0.7", calculator.calculate(OperationEnum.SUBTRACT, "1").value());
        assertEquals("-1.4", calculator.calculate(OperationEnum.MULTIPLY, "2").value());
        assertEquals("0", calculator.calculate(OperationEnum.MULTIPLY, "0").value());
        assertEquals("0", calculator.calculate(OperationEnum.DIVIDE, "3").value());
    }

    @Test
    @DisplayName("1 除以 3 時依設定保留 10 位小數並捨入")
    void divisionRoundsRecurringDecimal() {
        calculator.calculate(OperationEnum.ADD, "1");
        assertEquals("0.3333333333", calculator.calculate(OperationEnum.DIVIDE, "3").value());
    }

    @Test
    @DisplayName("六位小數精度下，循環小數依 HALF_UP 捨入")
    void divisionRoundsAtSixDecimalPlaces() {
        Calculator sixDecimals = new Calculator(UUID.randomUUID(), 10, 6);
        sixDecimals.calculate(OperationEnum.ADD, "2");
        assertEquals("0.666667", sixDecimals.calculate(OperationEnum.DIVIDE, "3").value());
    }

    @Test
    @DisplayName("負數除法在第七位為 5 時以 HALF_UP 遠離零捨入")
    void negativeDivisionRoundsHalfUp() {
        final Calculator sixDecimals = new Calculator(UUID.randomUUID(), 10, 6);
        sixDecimals.calculate(OperationEnum.ADD, "-1");
        assertEquals("-0.000001", sixDecimals.calculate(OperationEnum.DIVIDE, "2000000").value());
    }

    @Test
    @DisplayName("輸入允許整數及小數各 50 位，超過上限時保留原狀態")
    void operandLengthBoundary() {
        final String maximum = "9".repeat(50) + "." + "1".repeat(50);
        assertEquals(maximum, calculator.calculate(OperationEnum.ADD, maximum).value());
        final var before = calculator.snapshot();
        assertEquals(ErrorCodeEnum.INVALID_OPERAND, assertThrows(BusinessException.class,
                () -> calculator.calculate(OperationEnum.ADD, "1".repeat(51))).getErrorCode());
        assertEquals(ErrorCodeEnum.INVALID_OPERAND, assertThrows(BusinessException.class,
                () -> calculator.calculate(OperationEnum.ADD, "0." + "1".repeat(51))).getErrorCode());
        assertEquals(before, calculator.snapshot());
    }

    @Test
    @DisplayName("運算結果超過 100 位精度時，不改變數值或 Undo／Redo")
    void resultLimitPreservesAllState() {
        final String maximum = "9".repeat(50);
        calculator.calculate(OperationEnum.ADD, maximum);
        calculator.calculate(OperationEnum.MULTIPLY, maximum);
        calculator.calculate(OperationEnum.ADD, "1");
        calculator.undo();
        final var before = calculator.snapshot();
        assertEquals(ErrorCodeEnum.RESULT_LIMIT, assertThrows(BusinessException.class,
                () -> calculator.calculate(OperationEnum.MULTIPLY, "10")).getErrorCode());
        assertEquals(before, calculator.snapshot());
        assertEquals(1, calculator.redo().undoCount() - before.undoCount());
    }

    @Test
    @DisplayName("負零顯示為零，且可正常參與運算")
    void negativeZeroIsDisplayedAsZero() {
        assertEquals("0", calculator.calculate(OperationEnum.ADD, "-0.000000").value());
        assertEquals("-2", calculator.calculate(OperationEnum.SUBTRACT, "2").value());
    }

    @Test
    @DisplayName("連續 Undo、Redo 及 Clear 可還原正確快照")
    void undoRedoAndClearRestoreSnapshots() {
        calculator.calculate(OperationEnum.ADD, "2");
        calculator.calculate(OperationEnum.MULTIPLY, "3");
        assertEquals("2", calculator.undo().value());
        assertEquals("0", calculator.undo().value());
        assertEquals("2", calculator.redo().value());
        assertEquals("6", calculator.redo().value());
        assertEquals("0", calculator.clear().value());
        assertEquals("6", calculator.undo().value());
    }

    @Test
    @DisplayName("Undo 後執行新運算會清除 Redo 歷史")
    void newOperationAfterUndoDiscardsRedo() {
        calculator.calculate(OperationEnum.ADD, "2");
        calculator.undo();
        calculator.calculate(OperationEnum.ADD, "1");
        assertThrows(BusinessException.class, calculator::redo);
    }

    @Test
    @DisplayName("空歷史、除以零或無效輸入不改變數值與歷史")
    void failuresLeaveValueAndBothHistoriesUnchanged() {
        assertThrows(BusinessException.class, calculator::undo);
        assertThrows(BusinessException.class, calculator::redo);
        calculator.calculate(OperationEnum.ADD, "2");
        calculator.calculate(OperationEnum.ADD, "1");
        calculator.undo();
        var before = calculator.snapshot();
        assertThrows(BusinessException.class, () -> calculator.calculate(OperationEnum.DIVIDE, "0"));
        assertThrows(BusinessException.class, () -> calculator.calculate(OperationEnum.ADD, "bad"));
        assertEquals(before, calculator.snapshot());
    }

    @Test
    @DisplayName("歷史超出上限時只保留最近的快照")
    void historyIsBounded() {
        Calculator limited = new Calculator(UUID.randomUUID(), 2, 10);
        limited.calculate(OperationEnum.ADD, "1");
        limited.calculate(OperationEnum.ADD, "1");
        limited.calculate(OperationEnum.ADD, "1");
        assertEquals("2", limited.undo().value());
        assertEquals("1", limited.undo().value());
        assertThrows(BusinessException.class, limited::undo);
    }

    @Test
    @DisplayName("同一計算器同時執行 100 次加一，不遺失更新")
    void concurrentOperationsOnSameCalculatorDoNotLoseUpdates() throws Exception {
        var executor = Executors.newFixedThreadPool(8);
        try {
            var jobs = new java.util.ArrayList<java.util.concurrent.Callable<Void>>();
            for (int i = 0; i < 100; i++) {
                jobs.add(() -> { calculator.calculate(OperationEnum.ADD, "1"); return null; });
            }
            for (var future : executor.invokeAll(jobs)) future.get();
            assertEquals("100", calculator.snapshot().value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    @DisplayName("並行運算的回傳快照與該次更新在同一同步區間")
    void concurrentOperationsReturnTheirOwnSnapshots() throws Exception {
        final var executor = Executors.newFixedThreadPool(8);
        try {
            final var jobs = new java.util.ArrayList<java.util.concurrent.Callable<String>>();
            for (int index = 0; index < 50; index++) {
                jobs.add(() -> calculator.calculate(OperationEnum.ADD, "1").value());
            }
            final var snapshots = new java.util.HashSet<String>();
            for (final var future : executor.invokeAll(jobs)) {
                snapshots.add(future.get());
            }
            assertEquals(50, snapshots.size());
            assertTrue(snapshots.contains("1"));
            assertTrue(snapshots.contains("50"));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}
