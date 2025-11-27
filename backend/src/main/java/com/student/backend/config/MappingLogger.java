package com.student.backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@Configuration
public class MappingLogger {
    @Bean
    CommandLineRunner showMappings(RequestMappingHandlerMapping m) {
        return args -> m.getHandlerMethods().forEach((k,v) -> System.out.println(k));
    }
}
