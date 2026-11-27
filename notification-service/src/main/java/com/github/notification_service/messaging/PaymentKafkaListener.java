package com.github.notification_service.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.github.notification_service.dto.RequestNotification;
import com.github.notification_service.service.MailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Consume el stream de pagos. Este servicio es solo UN consumidor del topic:
 * otros servicios pueden leer el mismo stream con otro group-id sin afectarlo.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentKafkaListener {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private final MailService mailService;

    @KafkaListener(topics = "${app.kafka.payments-topic}")
    public void onPayment(ConsumerRecord<String, String> record) {
        RequestNotification pago;
        try {
            pago = MAPPER.readValue(record.value(), RequestNotification.class);
        } catch (JacksonException e) {
            // Mensaje corrupto: reintentar no sirve de nada, se descarta y se sigue.
            log.error("JSON invalido en {}-{} offset {}: {}",
                    record.topic(), record.partition(), record.offset(), record.value(), e);
            return;
        }

        // Si el envio de correo falla, se lanza la excepcion y el DefaultErrorHandler
        // (ver KafkaConsumerConfig) reintenta antes de seguir con el siguiente mensaje.
        mailService.sendBuyNotification(pago);
        log.info("Comprobante enviado para pago {} (particion {}, offset {})",
                pago.getPaymentId(), record.partition(), record.offset());
    }
}
