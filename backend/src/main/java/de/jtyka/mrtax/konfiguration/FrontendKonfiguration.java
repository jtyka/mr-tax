package de.jtyka.mrtax.konfiguration;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/** Liefert das gebaute Frontend aus. Unbekannte Pfade gehen an index.html, damit Lesezeichen funktionieren. */
@Configuration
class FrontendKonfiguration implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry register) {
        register.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String pfad, Resource ort) throws IOException {
                        Resource datei = super.getResource(pfad, ort);
                        if (datei != null || pfad.contains(".") || pfad.matches("(api|v3|actuator)(/.*)?")) {
                            return datei;
                        }
                        Resource index = new ClassPathResource("/static/index.html");
                        return index.exists() ? index : null;
                    }
                });
    }
}
