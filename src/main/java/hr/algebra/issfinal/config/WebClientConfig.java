package hr.algebra.issfinal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient firebaseWebClient(FirebaseProperties firebaseProperties) {
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> {
                    configurer.defaultCodecs().maxInMemorySize(1024 * 1024);
                    configurer.defaultCodecs().enableLoggingRequestDetails(true);
                })
                .build();
        
        return WebClient.builder()
                .baseUrl(firebaseProperties.getDatabaseUrl())
                .exchangeStrategies(strategies)
                .build();
    }
}