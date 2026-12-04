package com.robinstech.application.base.service;

import com.robinstech.application.base.dto.ResponseDto;
import com.robinstech.application.base.exception.BusinessException;
import com.robinstech.application.base.exception.DataProcessException;
import com.robinstech.application.base.exception.ResultGenerationException;

/**
 * 統一 Service 入口：先處理業務資料，再組裝回應。
 */
public abstract class BaseService<RequestInput, ResponseOutput> {
    public final ResponseDto<ResponseOutput> request() {
        return request(null);
    }

    public final ResponseDto<ResponseOutput> request(final RequestInput input) {
        final ResponseOutput data;
        try {
            data = processData(input);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new DataProcessException(exception);
        }

        try {
            return generateResult(data);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResultGenerationException(exception);
        }
    }

    protected abstract ResponseOutput processData(RequestInput input);

    protected ResponseDto<ResponseOutput> generateResult(final ResponseOutput data) {
        return ResponseDto.success(data);
    }
}
