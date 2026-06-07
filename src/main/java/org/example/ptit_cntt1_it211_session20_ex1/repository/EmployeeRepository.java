package org.example.ptit_cntt1_it211_session20_ex1.repository;

import org.example.ptit_cntt1_it211_session20_ex1.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUsername(String username);
}
