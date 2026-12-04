package com.robinstech.application.controller.calculator.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * 計算器目前的顯示值與可復原狀態。
 */
@Schema(description = "計算器目前狀態")
public record CalculatorDto(
        @Schema(description = "計算器識別碼") UUID id,
        @Schema(description = "目前數值，以十進位字串表示", example = "-1.25") String value,
        @Schema(description = "目前可復原的操作次數", example = "2") int undoCount,
        @Schema(description = "目前可重做的操作次數", example = "1") int redoCount) {
}
