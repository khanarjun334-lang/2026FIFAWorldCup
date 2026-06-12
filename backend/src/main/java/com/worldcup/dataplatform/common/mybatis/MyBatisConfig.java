package com.worldcup.dataplatform.common.mybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.worldcup.dataplatform")
public class MyBatisConfig {
}
