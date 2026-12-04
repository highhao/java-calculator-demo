package com.robinstech.application.service.calculator;

import com.robinstech.application.base.service.BaseService;
import com.robinstech.application.controller.calculator.dto.CalculatorDto;
import com.robinstech.application.worker.calculator.CalculatorWorker;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class CreateCalculatorService extends BaseService<Void, CalculatorDto> {
    private final CalculatorWorker calculatorWorker;

    @Override
    protected CalculatorDto processData(final Void input) {
        return calculatorWorker.create();
    }

}
