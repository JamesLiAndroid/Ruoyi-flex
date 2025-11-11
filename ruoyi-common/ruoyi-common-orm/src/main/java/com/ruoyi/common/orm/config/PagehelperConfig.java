package com.ruoyi.common.orm.config;

import com.github.pagehelper.PageInterceptor;
import com.mybatisflex.core.mybatis.FlexConfiguration;
import com.mybatisflex.spring.boot.ConfigurationCustomizer;
import org.apache.ibatis.plugin.Interceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * Pagehelper分页，兼用老项目
 *
 * @author dataprince数据小王子
 */
@Configuration
public class PagehelperConfig {
    @Bean
    public PageInterceptor pageInterceptor(){
        PageInterceptor pageInterceptor = new PageInterceptor();
        Properties properties = new Properties();
        properties.setProperty("supportMethodsArguments","true");
        properties.setProperty("autoRuntimeDialect","true");
        pageInterceptor.setProperties(properties);

        return pageInterceptor;
    }

    // 添加这个方法确认拦截器顺序
    @Bean
    public ConfigurationCustomizer myBatisConfigurationCustomizer() {
        return new ConfigurationCustomizer() {
            @Override
            public void customize(FlexConfiguration flexConfiguration) {
                System.out.println("=== MyBatis Interceptors ===");
                for (Interceptor interceptor : flexConfiguration.getInterceptors()) {
                    System.out.println(interceptor.getClass().getName());
                }
            }
        };
    }
}
