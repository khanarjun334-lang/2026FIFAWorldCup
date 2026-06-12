package com.worldcup.dataplatform.dictionary;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class DictionaryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicDictionaryEndpointReturnsUnifiedResponse() throws Exception {
        mockMvc.perform(get("/api/public/dictionaries")
                        .param("dictType", "competition_status")
                        .header("X-Request-Id", "dict-trace-1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", "dict-trace-1"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("0"))
                .andExpect(jsonPath("$.traceId").value("dict-trace-1"))
                .andExpect(jsonPath("$.data[*].dictKey", contains("DRAFT", "ACTIVE")));
    }

    @Test
    void blankDictionaryTypeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/public/dictionaries")
                        .param("dictType", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}
