package employee_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoAdminInitializer implements CommandLineRunner {
    private final EmployeeRepository employees;
    private final String email;
    private final String password;

    public DemoAdminInitializer(EmployeeRepository employees,
            @Value("${demo.admin.email:admin@delivery.local}") String email,
            @Value("${demo.admin.password:admin12345}") String password) {
        this.employees = employees;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (employees.findByEmailIgnoreCase(email).isEmpty()) {
            employees.save(new EmployeeEntity("Administrator", email, "0000000000",
                    "ADMIN", true, PasswordHasher.hash(password)));
        }
    }
}
