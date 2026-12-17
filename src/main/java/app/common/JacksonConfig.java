package app.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Fournit Jackson explicitement pour l'import des fichiers JSON et les réponses REST. */
@Configuration
public class JacksonConfig {
    @Bean
    ObjectMapper objectMapper() { return new ObjectMapper().findAndRegisterModules(); }
}
