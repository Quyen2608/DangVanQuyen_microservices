package employee_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class EmployeeServiceApplicationTests {
    @Autowired
    private EmployeeRepository employees;

    @Test
    void employeePersistenceIsAvailable() {
        assertNotNull(employees);
    }
}
