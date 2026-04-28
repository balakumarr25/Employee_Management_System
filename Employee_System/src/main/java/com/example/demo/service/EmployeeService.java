package com.example.demo.service;

import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    // Create or Update Employee
    public Employee saveEmployee(Employee employee) {
        if (employee.getJoiningDate() == null) {
            employee.setJoiningDate(LocalDate.now());
        }
        if (employee.getIsActive() == null) {
            employee.setIsActive(true);
        }
        return employeeRepository.save(employee);
    }
    
    // Get ALL employees (including inactive)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }
    
    // Get ONLY active employees
    public List<Employee> getActiveEmployees() {
        return employeeRepository.findByIsActiveTrue();
    }
    
    // Get ONLY inactive employees
    public List<Employee> getInactiveEmployees() {
        return employeeRepository.findByIsActiveFalse();
    }
    
    // Get employee by ID
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }
    
    // Update employee
    public Employee updateEmployee(Long id, Employee employeeDetails) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        
        employee.setFirstName(employeeDetails.getFirstName());
        employee.setLastName(employeeDetails.getLastName());
        employee.setEmail(employeeDetails.getEmail());
        employee.setPhoneNumber(employeeDetails.getPhoneNumber());
        employee.setDepartment(employeeDetails.getDepartment());
        employee.setSalary(employeeDetails.getSalary());
        employee.setJoiningDate(employeeDetails.getJoiningDate());
        employee.setAddress(employeeDetails.getAddress());
        
        return employeeRepository.save(employee);
    }
    
    // Soft delete (set isActive = false)
    public void softDeleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        employee.setIsActive(false);
        employeeRepository.save(employee);
    }
    
    // Restore soft-deleted employee (set isActive = true)
    public void restoreEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        employee.setIsActive(true);
        employeeRepository.save(employee);
    }
    
    // Hard delete employee (permanent deletion from database)
    public void hardDeleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }
    
    // Get employees by department (active only)
    public List<Employee> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartmentAndIsActiveTrue(department);
    }
    
    // Search employees by name (active only)
    public List<Employee> searchEmployees(String keyword) {
        return employeeRepository.findByFirstNameContainingOrLastNameContainingAndIsActiveTrue(keyword, keyword);
    }
    
    // Check if email exists (for active employees only)
    public boolean isEmailExists(String email) {
        return employeeRepository.existsByEmail(email);
    }
    
    // Get employees with salary greater than (active only)
    public List<Employee> getEmployeesBySalaryRange(Double minSalary) {
        return employeeRepository.findBySalaryGreaterThanAndIsActiveTrue(minSalary);
    }
}