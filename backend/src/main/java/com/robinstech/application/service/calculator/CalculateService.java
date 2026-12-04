package com.robinstech.application.service.calculator;

import com.robinstech.application.base.service.BaseService;
import com.robinstech.application.controller.calculator.dio.CalculateDio;
import com.robinstech.application.controller.calculator.dto.CalculatorDto;
import com.robinstech.application.worker.calculator.CalculatorWorker;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class CalculateService extends BaseService<CalculateDio, CalculatorDto> {
    private final CalculatorWorker calculatorWorker;

    @Override
    protected CalculatorDto processData(final CalculateDio input) {
        return calculatorWorker.calculate(input.calculatorId(), input.operation(), input.operand());
    }

}
