package pl.zpo.muzeum.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pl.zpo.muzeum.service.ModelStorageService;

/**
 * Konfiguracja warstwy web:
 *  1) CORS – pozwala frontendowi z innego portu (Vite: 5173) wołać API na porcie 8080,
 *  2) udostępnienie wgranych modeli 3D jako zwykłych plików pod /models/**.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;
    private final ModelStorageService modelStorageService;

    public WebConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins,
                     ModelStorageService modelStorageService) {
        this.allowedOrigins = allowedOrigins;
        this.modelStorageService = modelStorageService;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
        registry.addMapping("/models/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = modelStorageService.getModelsDir().toUri().toString(); // np. file:/C:/.../uploads/
        registry.addResourceHandler("/models/**")
                .addResourceLocations(location.endsWith("/") ? location : location + "/");
    }
}
