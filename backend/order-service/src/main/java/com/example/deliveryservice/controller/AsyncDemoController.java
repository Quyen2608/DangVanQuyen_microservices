package com.example.deliveryservice.controller;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.deliveryservice.dto.EmailNotification;
import com.example.deliveryservice.dto.EmailNotificationRequest;
import com.example.deliveryservice.messaging.EmailProducer;
import com.example.deliveryservice.service.EmailService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {
    private final EmailService emailService;
    private final EmailProducer emailProducer;

    public AsyncDemoController(EmailService emailService, EmailProducer emailProducer) {
        this.emailService = emailService;
        this.emailProducer = emailProducer;
    }

    @PostMapping("/order/synchronous")
    public String createOrderSynchronously() throws InterruptedException {
        simulateOrder();
        emailService.sendEmailSynchronously("Xác nhận đơn hàng đồng bộ");
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công; Email được xử lý đồng bộ.";
    }

    @PostMapping("/order/asynchronous")
    public String createOrderAsynchronously() throws InterruptedException {
        simulateOrder();
        emailService.sendEmailAsynchronously("Xác nhận đơn hàng bất đồng bộ");
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công; Email đang được xử lý nền.";
    }

    @PostMapping("/order")
    public String createOrderWithRabbitMQ() throws InterruptedException {
        simulateOrder();
        emailProducer.sendMessage("Gửi Email xác nhận đơn hàng");
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công; yêu cầu Email đã được đưa vào RabbitMQ.";
    }

    @PostMapping("/order/json")
    public String sendJsonNotification(@Valid @RequestBody EmailNotificationRequest request) {
        EmailNotification notification = new EmailNotification(
                request.recipient().trim(),
                request.subject().trim(),
                request.message().trim(),
                Instant.now());
        emailProducer.sendNotification(notification);
        return "Thông báo JSON đã được đưa vào RabbitMQ.";
    }

    private void simulateOrder() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        try {
            Thread.sleep(1000);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Xử lý đơn hàng bị gián đoạn.", exception);
        }
        System.out.println("Lưu đơn hàng thành công");
    }
}
