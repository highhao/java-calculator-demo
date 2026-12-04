package com.robinstech.application.base.service;

import com.robinstech.application.base.dto.ResponseDto;
import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.enums.ErrorCodeEnum;
import com.robinstech.application.base.exception.DataProcessException;
import com.robinstech.application.base.exception.ResultGenerationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;


import static org.junit.jupiter.api.Assertions.*;

@DisplayName("共用 Service 流程")
class BaseServiceTest {
    @Test
    @DisplayName("資料處理發生非預期錯誤時包裝例外並保留原因")
    void processingFailurePreservesCause() {
        final RuntimeException cause = new RuntimeException("internal");
        final BaseService<String, String> service = new BaseService<>() {
            protected String processData(String input) { throw cause; }
            protected ResponseDto<String> generateResult(String data) { return ResponseDto.success(data); }
        };
        assertSame(cause, assertThrows(DataProcessException.class, () -> service.request("x")).getCause());
    }

    @Test
    @DisplayName("業務例外原樣傳出，保留錯誤代碼")
    void businessExceptionPassesThrough() {
        final BusinessException cause = new BusinessException(ErrorCodeEnum.INVALID_OPERAND);
        final BaseService<String, String> service = new BaseService<>() {
            protected String processData(String input) { throw cause; }
            protected ResponseDto<String> generateResult(String data) { return ResponseDto.success(data); }
        };
        assertSame(cause, assertThrows(BusinessException.class, () -> service.request("x")));
    }

    @Test
    @DisplayName("回應組裝發生非預期錯誤時包裝例外並保留原因")
    void resultFailurePreservesCause() {
        final RuntimeException cause = new RuntimeException("internal");
        final BaseService<String, String> service = new BaseService<>() {
            protected String processData(String input) { return input; }
            protected ResponseDto<String> generateResult(String data) { throw cause; }
        };
        assertSame(cause, assertThrows(ResultGenerationException.class, () -> service.request("x")).getCause());
    }
}
