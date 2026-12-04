package com.robinstech.application.dao;

import com.robinstech.application.base.exception.CalculatorNotFoundException;
import com.robinstech.application.model.calculator.Calculator;
import com.robinstech.application.validate.CalculatorValidator;

import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** 單一服務實例內的計算器儲存；資料不跨進程或重啟保存。 */
@Repository
public class CalculatorMemoryRepository {
    private final ConcurrentMap<UUID, Calculator> calculators = new ConcurrentHashMap<>();

    /** 同一把鎖內檢查容量及註冊；ID 重複時由呼叫者重新產生。 */
    public synchronized boolean register(final Calculator calculator, final int maxCalculators) {
        final UUID id = calculator.id();
        if (calculators.containsKey(id)) {
            return false;
        }
        CalculatorValidator.validateCapacity(calculators.size(), maxCalculators);
        return calculators.putIfAbsent(id, calculator) == null;
    }

    public Calculator get(final UUID id) {
        final Calculator calculator = calculators.get(id);
        if (calculator == null) {
            throw new CalculatorNotFoundException();
        }
        return calculator;
    }

    public void delete(final UUID id) {
        if (calculators.remove(id) == null) {
            throw new CalculatorNotFoundException();
        }
    }
}
