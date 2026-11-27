package com.github.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {

    /**
     * Si el listener lanza una excepcion (ej: Gmail no responde), reintenta
     * 3 veces cada 2 segundos y despues salta al siguiente mensaje para no
     * bloquear la particion. Spring Boot lo aplica solo al listener.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(2000L, 3L));
    }
}
