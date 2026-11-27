package com.github.pay_service.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pay_service.event.PaymentCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Publica cada pago confirmado como un evento en el topic de Kafka.
 *
 * Se ejecuta DESPUES del commit de la transaccion, asi nunca se emite un
 * evento de un pago que termino haciendo rollback.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper;

    @Value("${app.kafka.payments-topic}")
    private String topic;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaymentCreated(PaymentCreatedEvent event) {
        final String json;
        try {
            json = mapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("No se pudo serializar el pago {}", event.paymentId(), e);
            return;
        }

        // La key define la particion: todos los pagos de un mismo usuario caen
        // en la misma particion y por lo tanto se leen en orden.
        String key = event.userEmail();

        try {
            kafkaTemplate.send(topic, key, json).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("No se pudo publicar el pago {} en Kafka", event.paymentId(), ex);
                    return;
                }
                var md = result.getRecordMetadata();
                log.info("Pago {} publicado (topic={}, particion={}, offset={})",
                        event.paymentId(), md.topic(), md.partition(), md.offset());
            });
        } catch (Exception e) {
            log.error("No se pudo publicar el pago {} en Kafka", event.paymentId(), e);
        }
    }
}
