package com.robinstech.application.service.calculator;

import com.robinstech.application.base.service.BaseService;
import com.robinstech.application.controller.calculator.dto.CalculatorDto;
import com.robinstech.application.worker.calculator.CalculatorWorker;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class GetCalculatorService extends BaseService<UUID, CalculatorDto> {
    private final CalculatorWorker calculatorWorker;

    @Override
    protected CalculatorDto processData(final UUID input) {
        return calculatorWorker.getSnapshot(input);
    }

}
