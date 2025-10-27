package com.example.demo;

import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlowableEngineConfiguration {

    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration> processEngineConfigurer() {
        return processEngineConfiguration -> {
            System.out.println("=== Customizing Process Engine Configuration ===");
            
            processEngineConfiguration.setActivityFontName("Arial");
            processEngineConfiguration.setLabelFontName("Arial");
            processEngineConfiguration.setAnnotationFontName("Arial");
            
            processEngineConfiguration.setEnableEventDispatcher(true);
            
            processEngineConfiguration.setDatabaseSchemaUpdate("true");
            
            System.out.println("Process Engine Configuration customized successfully!");
        };
    }
}