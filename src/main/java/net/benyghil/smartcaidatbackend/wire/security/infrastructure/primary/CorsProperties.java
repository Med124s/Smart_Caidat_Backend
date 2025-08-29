package net.benyghil.smartcaidatbackend.wire.security.infrastructure.primary;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;

@Configuration
public class CorsProperties {
    /*
    CorsConfiguration: * كائن فيه إعدادات CORS مثل origins(http://localhost:4200)
    , methods(GET,SET...)

     ConfigurationProperties: take properties from (application.properties, or application.yml)
     and affected to CorsConfiguration
     */
    @Bean
    @ConfigurationProperties(prefix = "application.cors", ignoreUnknownFields = false)
    public CorsConfiguration corsConfiguration() {
        return new CorsConfiguration();
    }
}
