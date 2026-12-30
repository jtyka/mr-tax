package de.jtyka.mrtax.konfiguration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.servers.Server;
import java.math.BigDecimal;
import java.util.List;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiKonfiguration {

    static {
        SpringDocUtils.getConfig().replaceWithSchema(BigDecimal.class, new StringSchema().format("decimal").example("1234.56"));
    }

    @Bean
    OpenAPI beschreibung() {
        return new OpenAPI()
                .info(new Info().title("mr-tax").version("1"))
                .servers(List.of(new Server().url("/")));
    }
}
