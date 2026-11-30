package br.com.pratoseguro.config;

import br.com.pratoseguro.domain.RestaurantFinder;
import br.com.pratoseguro.domain.SafetyEvaluator;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Liga o domínio (Java puro, sem Spring) ao container. */
@Configuration
public class DomainConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }

    @Bean
    public SafetyEvaluator safetyEvaluator(Clock clock) {
        return new SafetyEvaluator(clock);
    }

    @Bean
    public RestaurantFinder restaurantFinder(SafetyEvaluator evaluator) {
        return new RestaurantFinder(evaluator);
    }
}
