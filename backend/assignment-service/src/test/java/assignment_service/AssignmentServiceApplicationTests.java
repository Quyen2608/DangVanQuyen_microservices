package assignment_service;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import assignment_service.dto.DeliveryAssignmentRequested;
import assignment_service.messaging.DeliveryAssignmentListener;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class AssignmentServiceApplicationTests {
    @Autowired
    private AssignmentRepository assignments;

    @Autowired
    private DeliveryAssignmentListener assignmentListener;

    @Test
    void assignmentPersistenceIsAvailable() {
        assertNotNull(assignments);
    }

    @Test
    void invalidAssignmentMessageIsRejectedWithoutRequeue() {
        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> assignmentListener.receive(new DeliveryAssignmentRequested(0, " ", null)));
    }
}
