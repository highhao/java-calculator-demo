package com.robinstech.application.controller.calculator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("計算器 API")
class CalculatorControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private org.springframework.context.MessageSource messageSource;

    @Test
    @DisplayName("所有錯誤代碼都有繁中與英文訊息")
    void everyErrorHasTranslations() {
        final var codes = new java.util.HashSet<String>();
        for (final var error : com.robinstech.application.enums.ErrorCodeEnum.values()) {
            org.junit.jupiter.api.Assertions.assertTrue(codes.add(error.getCode()), "錯誤代碼不得重複");
            org.junit.jupiter.api.Assertions.assertFalse(messageSource.getMessage(error.getCode(), null, java.util.Locale.TAIWAN).isBlank());
            org.junit.jupiter.api.Assertions.assertFalse(messageSource.getMessage(error.getCode(), null, java.util.Locale.ENGLISH).isBlank());
            org.junit.jupiter.api.Assertions.assertNotEquals(messageSource.getMessage(error.getCode(), null, java.util.Locale.TAIWAN),
                    messageSource.getMessage(error.getCode(), null, java.util.Locale.ENGLISH));
        }
    }

    @Test
    @DisplayName("錯誤碼固定，依語系回傳中英文及預設語言")
    void invalidRequestIsLocalized() throws Exception {
        for (final String language : new String[]{"zh-TW", "fr-FR"}) {
            mvc.perform(post("/calculators/00000000-0000-0000-0000-000000000001/calculate")
                            .header("Accept-Language", language).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("CALC_001"))
                    .andExpect(jsonPath("$.error").value("請求格式無效"));
        }
        mvc.perform(post("/calculators/00000000-0000-0000-0000-000000000001/calculate")
                        .header("Accept-Language", "en-US").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("CALC_001"))
                .andExpect(jsonPath("$.error").value("Invalid request"));
    }

    @Test
    @DisplayName("建立、運算、失敗、復原、清除及刪除的完整 API 流程")
    void apiFlowAndFailedOperationPreservesValue() throws Exception {
        final String json = mvc.perform(post("/calculators"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.value").value("0"))
                .andReturn().getResponse().getContentAsString();
        final String id = objectMapper.readTree(json).path("data").path("id").asText();

        mvc.perform(post("/calculators/{id}/calculate", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"operation\":\"ADD\",\"operand\":\"10\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.value").value("10"));
        mvc.perform(post("/calculators/{id}/calculate", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"operation\":\"DIVIDE\",\"operand\":\"0\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("CALC_003"));
        mvc.perform(get("/calculators/{id}", id)).andExpect(jsonPath("$.data.value").value("10"));
        mvc.perform(post("/calculators/{id}/undo", id)).andExpect(jsonPath("$.data.value").value("0"));
        mvc.perform(post("/calculators/{id}/redo", id)).andExpect(jsonPath("$.data.value").value("10"));
        mvc.perform(post("/calculators/{id}/clear", id)).andExpect(jsonPath("$.data.value").value("0"));
        mvc.perform(delete("/calculators/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/calculators/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CALC_008"));
    }

    @Test
    @DisplayName("查無計算器、識別碼格式錯誤或輸入無效時回傳 4xx")
    void invalidRequestsAndMissingCalculatorReturnClientErrors() throws Exception {
        mvc.perform(get("/calculators/{id}", UUID.randomUUID())).andExpect(status().isNotFound());
        mvc.perform(get("/calculators/not-a-uuid")).andExpect(status().isBadRequest());
        mvc.perform(post("/calculators/{id}/calculate", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operation\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/calculators/{id}/calculate", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operation\":\"ADD\",\"operand\":\"abc\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("API 輸入超過位數限制時回傳錯誤且不修改計算器")
    void invalidOperandDoesNotModifyCalculator() throws Exception {
        final String json = mvc.perform(post("/calculators"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        final String id = objectMapper.readTree(json).path("data").path("id").asText();

        mvc.perform(post("/calculators/{id}/calculate", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"operation\":\"ADD\",\"operand\":\"" + "9".repeat(51) + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/calculators/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.value").value("0"))
                .andExpect(jsonPath("$.data.undoCount").value(0))
                .andExpect(jsonPath("$.data.redoCount").value(0));
    }
}
