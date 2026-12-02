package payment_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PaymentServiceApplicationTests {
    @Autowired
    private PaymentRepository payments;

    @Test
    void paymentPersistenceIsAvailable() {
        assertNotNull(payments);
    }
}
