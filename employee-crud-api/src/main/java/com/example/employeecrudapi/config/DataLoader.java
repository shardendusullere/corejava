package com.example.employeecrudapi.config;

import com.example.employeecrudapi.entity.Employee;
import com.example.employeecrudapi.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadSampleEmployees(EmployeeRepository employeeRepository) {
        return args -> {
            if (employeeRepository.count() == 0) {
                List<Employee> employees = new ArrayList<>();
                String[] departments = {"IT", "HR", "Finance", "Sales", "Operations"};

                for (int i = 1; i <= 100; i++) {
                    employees.add(new Employee(
                            null,
                            "Employee" + i,
                            "User" + i,
                            "employee" + i + "@example.com",
                            departments[(i - 1) % departments.length]
                    ));
                }

                employeeRepository.saveAll(employees);
            }
        };
    }
}
