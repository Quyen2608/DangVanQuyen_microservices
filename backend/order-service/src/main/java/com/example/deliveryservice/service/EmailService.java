package com.example.deliveryservice.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    public void sendEmailSynchronously(String subject) throws InterruptedException {
        simulateEmail(subject);
    }

    @Async
    public void sendEmailAsynchronously(String subject) {
        try {
            simulateEmail(subject);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Gửi Email bị gián đoạn: " + exception.getMessage());
        }
    }

    private void simulateEmail(String subject) throws InterruptedException {
        System.out.println("Bắt đầu gửi Email: " + subject);
        System.out.println("Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Gửi Email thành công: " + subject);
    }
}
