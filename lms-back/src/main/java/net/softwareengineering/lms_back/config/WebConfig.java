package net.softwareengineering.lms_back.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import net.softwareengineering.lms_back.logging.UnexpectedErrorLogger;

// KAN-60: unexpected errors are logged for every API request.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new UnexpectedErrorLogger());
    }
}
