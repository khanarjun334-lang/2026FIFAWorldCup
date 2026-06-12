package com.worldcup.dataplatform.dictionary.mapper;

import com.worldcup.dataplatform.dictionary.model.DictionaryItem;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DictionaryMapper {

    List<DictionaryItem> selectEnabledByType(@Param("dictType") String dictType);

    List<DictionaryItem> selectAllEnabled();

    int countEnabledByTypeAndKey(@Param("dictType") String dictType, @Param("dictKey") String dictKey);
}
