package com.example.deliveryservice.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.example.deliveryservice.config.RabbitMQConfig;
import com.example.deliveryservice.dto.EmailNotification;

@Component
public class EmailProducer {
    private final RabbitTemplate rabbitTemplate;

    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessage(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EMAIL_QUEUE, message);
        System.out.println("Producer - Đã gửi Message: " + message);
    }

    public void sendNotification(EmailNotification notification) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EMAIL_JSON_QUEUE, notification);
        System.out.println("Producer - Đã gửi thông báo JSON cho: " + notification.recipient());
    }
}
