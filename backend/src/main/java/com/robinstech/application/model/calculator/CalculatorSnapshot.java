package com.robinstech.application.model.calculator;

import java.util.UUID;

/** 在單一計算器的同步操作中建立的不可變狀態。 */
public record CalculatorSnapshot(UUID id, String value, int undoCount, int redoCount) {
}
