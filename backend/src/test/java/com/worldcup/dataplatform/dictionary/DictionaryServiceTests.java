package com.worldcup.dataplatform.dictionary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.dictionary.dto.DictionaryItemResponse;
import com.worldcup.dataplatform.dictionary.service.DictionaryService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class DictionaryServiceTests {

    @Autowired
    private DictionaryService dictionaryService;

    @Test
    void returnsEnabledItemsByTypeInStableOrder() {
        List<DictionaryItemResponse> items = dictionaryService.findEnabledByType("competition_status");

        assertThat(items)
                .extracting(DictionaryItemResponse::dictKey)
                .containsExactly("DRAFT", "ACTIVE");
    }

    @Test
    void rejectsBlankDictionaryType() {
        assertThatThrownBy(() -> dictionaryService.findEnabledByType(" "))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }

    @Test
    void groupsEnabledItemsByDictionaryType() {
        Map<String, List<DictionaryItemResponse>> grouped = dictionaryService.findAllEnabledGrouped();

        assertThat(grouped).containsKeys("competition_status", "source_type");
        assertThat(grouped.get("competition_status"))
                .extracting(DictionaryItemResponse::dictKey)
                .containsExactly("DRAFT", "ACTIVE");
    }
}
