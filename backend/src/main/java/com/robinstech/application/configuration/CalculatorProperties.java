package com.robinstech.application.configuration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** 計算器的資源上限與除法精度，對應 application.yml。 */
@Validated
@ConfigurationProperties(prefix = "calculator")
public record CalculatorProperties(
        @Min(1) @Max(10000) int historyLimit,
        @Min(6) @Max(50) int divisionScale,
        @Min(1) int maxCalculators) {
}
