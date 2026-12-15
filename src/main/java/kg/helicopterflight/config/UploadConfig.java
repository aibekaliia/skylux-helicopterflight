package kg.helicopterflight.config;

import java.nio.file.Path;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Uploaded photos are under /admin/, so only the admin can open them. */
@Configuration
public class UploadConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/admin/uploads/**")
                .addResourceLocations(Path.of("data", "uploads").toAbsolutePath().toUri() + "/");
    }
}
