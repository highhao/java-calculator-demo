package com.robinstech.application.controller.calculator;

import com.robinstech.application.base.dto.ResponseDto;
import com.robinstech.application.controller.calculator.dio.CalculateDio;
import com.robinstech.application.controller.calculator.dto.CalculatorDto;
import com.robinstech.application.service.calculator.CalculateService;
import com.robinstech.application.service.calculator.ClearCalculatorService;
import com.robinstech.application.service.calculator.CreateCalculatorService;
import com.robinstech.application.service.calculator.DeleteCalculatorService;
import com.robinstech.application.service.calculator.GetCalculatorService;
import com.robinstech.application.service.calculator.RedoCalculatorService;
import com.robinstech.application.service.calculator.UndoCalculatorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RequiredArgsConstructor
@Validated
@Tag(name = "Calculator", description = "計算器運算及歷史操作")
@RequestMapping("/calculators")
@RestController
public class CalculatorController {
    private final CreateCalculatorService createCalculatorService;
    private final GetCalculatorService getCalculatorService;
    private final CalculateService calculateService;
    private final UndoCalculatorService undoCalculatorService;
    private final RedoCalculatorService redoCalculatorService;
    private final ClearCalculatorService clearCalculatorService;
    private final DeleteCalculatorService deleteCalculatorService;

    @PostMapping
    @Operation(summary = "建立計算器")
    public ResponseDto<CalculatorDto> createCalculator() {
        return createCalculatorService.request();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查詢計算器")
    public ResponseDto<CalculatorDto> getCalculator(@PathVariable final UUID id) {
        return getCalculatorService.request(id);
    }

    @PostMapping("/{id}/calculate")
    @Operation(summary = "執行四則運算")
    public ResponseDto<CalculatorDto> calculate(@PathVariable final UUID id, @Valid @RequestBody final CalculateDio input) {
        return calculateService.request(input.withCalculatorId(id));
    }

    @PostMapping("/{id}/undo")
    @Operation(summary = "復原上一次操作")
    public ResponseDto<CalculatorDto> undoCalculator(@PathVariable final UUID id) {
        return undoCalculatorService.request(id);
    }

    @PostMapping("/{id}/redo")
    @Operation(summary = "重做已復原的操作")
    public ResponseDto<CalculatorDto> redoCalculator(@PathVariable final UUID id) {
        return redoCalculatorService.request(id);
    }

    @PostMapping("/{id}/clear")
    @Operation(summary = "清除目前數值")
    public ResponseDto<CalculatorDto> clearCalculator(@PathVariable final UUID id) {
        return clearCalculatorService.request(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "刪除計算器")
    public ResponseDto<Void> deleteCalculator(@PathVariable final UUID id) {
        return deleteCalculatorService.request(id);
    }
}
