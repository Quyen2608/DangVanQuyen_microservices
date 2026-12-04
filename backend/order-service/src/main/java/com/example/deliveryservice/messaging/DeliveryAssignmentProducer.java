package com.example.deliveryservice.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.deliveryservice.config.RabbitMQConfig;
import com.example.deliveryservice.dto.DeliveryAssignmentRequested;
import com.example.deliveryservice.service.DeliveryCreatedEvent;

@Component
@ConditionalOnProperty(name = "app.messaging.assignment-publisher.enabled", havingValue = "true", matchIfMissing = true)
public class DeliveryAssignmentProducer {
    private final RabbitTemplate rabbitTemplate;

    public DeliveryAssignmentProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAssignmentRequest(DeliveryCreatedEvent event) {
        DeliveryAssignmentRequested message = new DeliveryAssignmentRequested(
                event.deliveryId(), event.trackingCode(), event.createdAt());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DELIVERY_EVENTS_EXCHANGE,
                RabbitMQConfig.ASSIGNMENT_ROUTING_KEY,
                message);
        System.out.println("Producer - Đã gửi yêu cầu phân công: " + message.trackingCode());
    }
}
