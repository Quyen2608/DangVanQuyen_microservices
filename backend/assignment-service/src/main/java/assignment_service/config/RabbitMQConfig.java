package assignment_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String DELIVERY_EVENTS_EXCHANGE = "delivery.events";
    public static final String ASSIGNMENT_QUEUE = "assignment.requested.queue";
    public static final String ASSIGNMENT_ROUTING_KEY = "delivery.assignment.requested";
    public static final String DEAD_LETTER_EXCHANGE = "delivery.events.dlx";
    public static final String ASSIGNMENT_DEAD_LETTER_QUEUE = "assignment.requested.dlq";
    public static final String ASSIGNMENT_DEAD_LETTER_ROUTING_KEY = "delivery.assignment.dead";

    @Bean
    TopicExchange deliveryEventsExchange() {
        return new TopicExchange(DELIVERY_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deliveryEventsDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue assignmentRequestedQueue() {
        return QueueBuilder.durable(ASSIGNMENT_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(ASSIGNMENT_DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    Queue assignmentRequestedDeadLetterQueue() {
        return QueueBuilder.durable(ASSIGNMENT_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding assignmentRequestedBinding(Queue assignmentRequestedQueue, TopicExchange deliveryEventsExchange) {
        return BindingBuilder.bind(assignmentRequestedQueue)
                .to(deliveryEventsExchange)
                .with(ASSIGNMENT_ROUTING_KEY);
    }

    @Bean
    Binding assignmentDeadLetterBinding(
            Queue assignmentRequestedDeadLetterQueue, DirectExchange deliveryEventsDeadLetterExchange) {
        return BindingBuilder.bind(assignmentRequestedDeadLetterQueue)
                .to(deliveryEventsDeadLetterExchange)
                .with(ASSIGNMENT_DEAD_LETTER_ROUTING_KEY);
    }

    @Bean
    JacksonJsonMessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter(
                "com.example.deliveryservice.dto", "assignment_service.dto");
    }
}
