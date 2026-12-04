package com.robinstech.application.controller.calculator.dio;

import com.robinstech.application.enums.OperationEnum;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

/**
 * 四則運算請求；數值使用字串保留十進位精度。
 */
@Schema(description = "四則運算請求")
public record CalculateDio(
        @Schema(description = "運算方式", example = "ADD") @NotNull OperationEnum operation,
        @Schema(description = "運算數，使用十進位字串", example = "-1.25")
        @NotNull @Pattern(regexp = "-?\\d{1,50}(\\.\\d{1,50})?") String operand,
        @Schema(hidden = true) @JsonIgnore UUID calculatorId) {

    public CalculateDio withCalculatorId(final UUID id) {
        return new CalculateDio(operation, operand, id);
    }
}
