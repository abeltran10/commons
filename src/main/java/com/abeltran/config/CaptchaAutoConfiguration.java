package com.abeltran.config;

import com.abeltran.service.CaptchaService;
import com.abeltran.service.impl.CaptchaServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(prefix = "captcha.secret", name = "key")
public class CaptchaAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(CaptchaService.class)
    public CaptchaService captchaService() {
        return new CaptchaServiceImpl();
    }
}
