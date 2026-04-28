package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // Get active employees only
    List<Employee> findByIsActiveTrue();
    
    // Get inactive employees only
    List<Employee> findByIsActiveFalse();
    
    // Get active employees by department
    List<Employee> findByDepartmentAndIsActiveTrue(String department);
    
    // Search active employees by name
    List<Employee> findByFirstNameContainingOrLastNameContainingAndIsActiveTrue(String firstName, String lastName);
    
    // Get active employees with salary greater than
    List<Employee> findBySalaryGreaterThanAndIsActiveTrue(Double salary);
    
    // Check if email exists (for all employees)
    boolean existsByEmail(String email);
    
    // Custom query to get all active employees ordered by id
    @Query("SELECT e FROM Employee e WHERE e.isActive = true ORDER BY e.id DESC")
    List<Employee> findAllActiveEmployeesSorted();
}