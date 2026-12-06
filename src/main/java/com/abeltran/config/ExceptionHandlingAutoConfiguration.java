package com.abeltran.config;

import com.abeltran.exceptions.controller.GlobalExceptionController;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(RestControllerAdvice.class)
public class ExceptionHandlingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(GlobalExceptionController.class)
    public GlobalExceptionController globalExceptionController() {
        return new GlobalExceptionController();
    }
}
