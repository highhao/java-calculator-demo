package com.robinstech.application.worker.calculator;

import com.robinstech.application.configuration.CalculatorProperties;
import com.robinstech.application.controller.calculator.dto.CalculatorDto;
import com.robinstech.application.dao.CalculatorMemoryRepository;
import com.robinstech.application.enums.OperationEnum;
import com.robinstech.application.model.calculator.Calculator;
import com.robinstech.application.model.calculator.CalculatorSnapshot;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

/** 提供各 Service 共用的計算器操作。 */
@Component
@RequiredArgsConstructor
public class CalculatorWorker {
    private final CalculatorMemoryRepository calculatorMemoryRepository;
    private final CalculatorProperties properties;

    public CalculatorDto create() {
        return create(UUID::randomUUID);
    }

    CalculatorDto create(final Supplier<UUID> idSupplier) {
        while (true) {
            final Calculator calculator = new Calculator(idSupplier.get(), properties.historyLimit(), properties.divisionScale());
            if (calculatorMemoryRepository.register(calculator, properties.maxCalculators())) {
                return toDto(calculator.snapshot());
            }
        }
    }

    public CalculatorDto getSnapshot(final UUID id) {
        return toDto(get(id).snapshot());
    }

    public CalculatorDto calculate(final UUID id, final OperationEnum operation, final String operand) {
        return toDto(get(id).calculate(operation, operand));
    }

    public CalculatorDto undo(final UUID id) {
        return toDto(get(id).undo());
    }

    public CalculatorDto redo(final UUID id) {
        return toDto(get(id).redo());
    }

    public CalculatorDto clear(final UUID id) {
        return toDto(get(id).clear());
    }

    private Calculator get(final UUID id) {
        return calculatorMemoryRepository.get(id);
    }

    public void delete(final UUID id) {
        calculatorMemoryRepository.delete(id);
    }

    private CalculatorDto toDto(final CalculatorSnapshot snapshot) {
        return new CalculatorDto(snapshot.id(), snapshot.value(), snapshot.undoCount(), snapshot.redoCount());
    }
}
