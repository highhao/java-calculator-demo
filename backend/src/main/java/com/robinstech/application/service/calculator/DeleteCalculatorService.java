package com.robinstech.application.service.calculator;

import com.robinstech.application.base.service.BaseService;
import com.robinstech.application.worker.calculator.CalculatorWorker;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class DeleteCalculatorService extends BaseService<UUID, Void> {
    private final CalculatorWorker calculatorWorker;

    @Override
    protected Void processData(final UUID input) {
        calculatorWorker.delete(input);
        return null;
    }

}
