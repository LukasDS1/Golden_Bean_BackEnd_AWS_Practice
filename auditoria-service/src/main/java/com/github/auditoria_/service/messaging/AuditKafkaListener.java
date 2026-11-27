package com.github.auditoria_.service.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.github.auditoria_.service.model.AuditLog;
import com.github.auditoria_.service.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor 
public class AuditKafkaListener {

    private final AuditLogRepository repository;

    @KafkaListener(topics = "${app.kafka.payments-topic}")
    public void onPaymentEvent(ConsumerRecord<String, String> record) {
        AuditLog entry = new AuditLog();
        entry.setTopic(record.topic());
        entry.setKafkaPartition(record.partition());
        entry.setKafkaOffset(record.offset());
        entry.setEventKey(record.key());
        entry.setPayload(record.value());

        repository.save(entry);
        log.info("[AUDITORIA] Evento registrado -> topic={}, particion={}, offset={}, usuario={}",
                record.topic(), record.partition(), record.offset(), record.key());
    }
}