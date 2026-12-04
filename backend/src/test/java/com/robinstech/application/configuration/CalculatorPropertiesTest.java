package com.robinstech.application.configuration;

import jakarta.validation.Validation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorPropertiesTest {
    @Test
    @DisplayName("除法精度低於六位時不允許作為有效設定")
    void divisionScaleMustBeAtLeastSix() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertFalse(validator.validate(new CalculatorProperties(100, 5, 100)).isEmpty());
            assertTrue(validator.validate(new CalculatorProperties(100, 6, 100)).isEmpty());
        }
    }
}
