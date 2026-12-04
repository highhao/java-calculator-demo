package com.robinstech.application.worker.calculator;

import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.base.exception.CalculatorNotFoundException;
import com.robinstech.application.configuration.CalculatorProperties;
import com.robinstech.application.dao.CalculatorMemoryRepository;
import com.robinstech.application.enums.OperationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("計算器共用操作")
class CalculatorWorkerTest {
    @Test
    @DisplayName("不同計算器狀態隔離，達容量上限後刪除可釋放名額")
    void calculatorsAreIsolatedAndCapacityIsReleasedOnDelete() {
        final CalculatorWorker worker = new CalculatorWorker(new CalculatorMemoryRepository(), new CalculatorProperties(10, 10, 2));
        final var first = worker.create();
        final var second = worker.create();
        worker.calculate(first.id(), OperationEnum.ADD, "5");
        assertEquals("0", worker.getSnapshot(second.id()).value());
        assertThrows(BusinessException.class, worker::create);
        worker.delete(first.id());
        assertThrows(CalculatorNotFoundException.class, () -> worker.getSnapshot(first.id()));
        assertNotNull(worker.create());
    }

    @Test
    @DisplayName("ID 重複時重新產生，既有計算器不會被覆蓋")
    void duplicateIdIsRetriedWithoutOverwriting() {
        final CalculatorWorker worker = new CalculatorWorker(new CalculatorMemoryRepository(), new CalculatorProperties(10, 10, 2));
        final UUID existing = UUID.randomUUID();
        final UUID replacement = UUID.randomUUID();
        worker.create(() -> existing);
        worker.calculate(existing, OperationEnum.ADD, "5");
        final AtomicInteger attempts = new AtomicInteger();
        final var created = worker.create(() -> attempts.getAndIncrement() == 0 ? existing : replacement);
        assertEquals(replacement, created.id());
        assertEquals(2, attempts.get());
        assertEquals("5", worker.getSnapshot(existing).value());
    }

    @Test
    @DisplayName("容量已滿且先遇到 ID 衝突時，重新產生 ID 後仍回報容量不足")
    void duplicateIdAndCapacityAreHandledSeparately() {
        final CalculatorWorker worker = new CalculatorWorker(new CalculatorMemoryRepository(), new CalculatorProperties(10, 10, 1));
        final UUID existing = UUID.randomUUID();
        worker.create(() -> existing);
        final AtomicInteger attempts = new AtomicInteger();
        final var error = assertThrows(BusinessException.class,
                () -> worker.create(() -> attempts.getAndIncrement() == 0 ? existing : UUID.randomUUID()));
        assertEquals(com.robinstech.application.enums.ErrorCodeEnum.CAPACITY_REACHED, error.getErrorCode());
        assertEquals(2, attempts.get());
        assertEquals("0", worker.getSnapshot(existing).value());
    }

    @Test
    @DisplayName("並行建立計算器時，成功數不超過設定的容量")
    void parallelCreationRespectsCapacity() throws Exception {
        final CalculatorWorker worker = new CalculatorWorker(new CalculatorMemoryRepository(), new CalculatorProperties(10, 10, 5));
        final var executor = Executors.newFixedThreadPool(20);
        final var start = new CountDownLatch(1);
        try {
            final var futures = new ArrayList<java.util.concurrent.Future<Boolean>>();
            for (int index = 0; index < 20; index++) {
                futures.add(executor.submit((Callable<Boolean>) () -> {
                    start.await();
                    try {
                        worker.create();
                        return true;
                    } catch (BusinessException exception) {
                        assertEquals(com.robinstech.application.enums.ErrorCodeEnum.CAPACITY_REACHED, exception.getErrorCode());
                        return false;
                    }
                }));
            }
            start.countDown();
            int successful = 0;
            for (final var future : futures) {
                if (future.get(10, TimeUnit.SECONDS)) successful++;
            }
            assertEquals(5, successful);
        } finally {
            executor.shutdownNow();
        }
    }
}
