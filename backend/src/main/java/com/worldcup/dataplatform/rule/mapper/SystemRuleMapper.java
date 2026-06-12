package com.worldcup.dataplatform.rule.mapper;

import com.worldcup.dataplatform.rule.dto.RuleQuery;
import com.worldcup.dataplatform.rule.model.SystemRule;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SystemRuleMapper {

    int insert(SystemRule rule);

    int update(SystemRule rule);

    SystemRule selectById(@Param("id") Long id);

    SystemRule selectByRuleCode(@Param("ruleCode") String ruleCode);

    long countByQuery(@Param("query") RuleQuery query);

    List<SystemRule> selectPage(
            @Param("query") RuleQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
