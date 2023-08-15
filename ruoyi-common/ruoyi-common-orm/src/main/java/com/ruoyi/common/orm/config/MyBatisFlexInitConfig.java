package com.ruoyi.common.orm.config;

import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.core.FlexGlobalConfig;
import com.mybatisflex.core.keygen.KeyGenerators;
import com.mybatisflex.spring.boot.MyBatisFlexCustomizer;
import org.springframework.context.annotation.Configuration;

/**
 * Mybatis-Flex自定义初始化配置
 *
 * @author dataprince数据小王子
 */
@Configuration
public class MyBatisFlexInitConfig implements MyBatisFlexCustomizer {

    @Override
    public void customize(FlexGlobalConfig globalConfig) {
        //我们可以在这里进行一些初始化配置

        //统一设置数据库表主键为雪花算法
        FlexGlobalConfig.KeyConfig keyConfig = new FlexGlobalConfig.KeyConfig();
        keyConfig.setKeyType(KeyType.Generator);
        keyConfig.setValue(KeyGenerators.snowFlakeId);
        //keyConfig.setBefore(true);
        globalConfig.setKeyConfig(keyConfig);
    }
}
