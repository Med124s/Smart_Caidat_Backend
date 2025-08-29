package net.benyghil.smartcaidatbackend.wire.images.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map /uploads/** to the local folder
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/C:/smartcaidat-uploads/")
                .setCachePeriod(0); // Tu peux mettre un cache plus long en prod
    }
}
