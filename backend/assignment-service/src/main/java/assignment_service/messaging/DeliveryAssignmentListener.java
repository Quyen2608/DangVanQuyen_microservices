package assignment_service.messaging;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import assignment_service.config.RabbitMQConfig;
import assignment_service.dto.DeliveryAssignmentRequested;

@Component
public class DeliveryAssignmentListener {
    private final AssignmentEventProcessor processor;

    public DeliveryAssignmentListener(AssignmentEventProcessor processor) {
        this.processor = processor;
    }

    @RabbitListener(queues = RabbitMQConfig.ASSIGNMENT_QUEUE)
    public void receive(DeliveryAssignmentRequested request) {
        if (request == null || request.deliveryId() <= 0
                || request.trackingCode() == null || request.trackingCode().isBlank()
                || request.requestedAt() == null) {
            throw new AmqpRejectAndDontRequeueException("Yêu cầu phân công không hợp lệ.");
        }
        processor.process(request);
    }
}
