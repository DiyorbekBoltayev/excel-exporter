package com.excelexporter.config;

import com.excelexporter.ExcelExporter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot auto-configuration for Excel Exporter.
 * Automatically registers ExcelExporter as a Spring bean when the library is on the classpath.
 */
@Configuration
@ConditionalOnClass(ExcelExporter.class)
@EnableConfigurationProperties(ExcelExporterProperties.class)
public class ExcelExporterAutoConfiguration {
    
    /**
     * Register ExcelExporter as a Spring bean.
     * Can be overridden by defining a custom ExcelExporter bean.
     * 
     * @param properties configuration properties
     * @return ExcelExporter instance
     */
    @Bean
    @ConditionalOnMissingBean
    public ExcelExporter excelExporter(ExcelExporterProperties properties) {
        // For now, ExcelExporter uses static methods, so we just return a new instance
        // In future, we can make it stateful and use properties
        return new ExcelExporter();
    }
}
