package com.example.deliveryservice.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.example.deliveryservice.config.RabbitMQConfig;
import com.example.deliveryservice.dto.EmailNotification;
import com.example.deliveryservice.service.EmailService;

@Component
public class EmailConsumer {
    private final EmailService emailService;

    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void receiveMessage(String message) throws InterruptedException {
        System.out.println("Consumer - Nhận Message: " + message);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        emailService.sendEmailSynchronously(message);
    }

    @RabbitListener(queues = RabbitMQConfig.EMAIL_JSON_QUEUE)
    public void receiveNotification(EmailNotification notification) throws InterruptedException {
        System.out.println("Consumer - Nhận JSON cho: " + notification.recipient());
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        emailService.sendEmailSynchronously(notification.subject());
    }
}
