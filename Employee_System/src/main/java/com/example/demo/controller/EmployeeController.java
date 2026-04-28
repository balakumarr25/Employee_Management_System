package com.example.demo.controller;

import com.example.demo.entity.Employee;
import com.example.demo.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/employees")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    // Display list of ACTIVE employees only
    @GetMapping
    public String viewHomePage(Model model) {
        List<Employee> employees = employeeService.getActiveEmployees(); // Only active employees
        model.addAttribute("employees", employees);
        model.addAttribute("activeCount", employeeService.getActiveEmployees().size());
        model.addAttribute("inactiveCount", employeeService.getInactiveEmployees().size());
        return "index";
    }
    
    // Display ALL employees (including inactive) - Admin view
    @GetMapping("/all")
    public String viewAllEmployees(Model model) {
        List<Employee> employees = employeeService.getAllEmployees();
        model.addAttribute("employees", employees);
        model.addAttribute("activeCount", employeeService.getActiveEmployees().size());
        model.addAttribute("inactiveCount", employeeService.getInactiveEmployees().size());
        model.addAttribute("showAll", true);
        return "index";
    }
    
    // Display only inactive employees
    @GetMapping("/inactive")
    public String viewInactiveEmployees(Model model) {
        List<Employee> employees = employeeService.getInactiveEmployees();
        model.addAttribute("employees", employees);
        model.addAttribute("activeCount", employeeService.getActiveEmployees().size());
        model.addAttribute("inactiveCount", employeeService.getInactiveEmployees().size());
        model.addAttribute("showInactive", true);
        return "index";
    }
    
    // Show form for adding new employee
    @GetMapping("/showNewEmployeeForm")
    public String showNewEmployeeForm(Model model) {
        if (!model.containsAttribute("employee")) {
            Employee employee = new Employee();
            employee.setJoiningDate(LocalDate.now());
            model.addAttribute("employee", employee);
        }
        return "add-employee";
    }
    
    // Save employee
    @PostMapping("/saveEmployee")
    public String saveEmployee(@Valid @ModelAttribute("employee") Employee employee, 
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("employee", employee);
            return "add-employee";
        }
        
        if (employeeService.isEmailExists(employee.getEmail())) {
            bindingResult.rejectValue("email", "error.employee", "Email address is already registered!");
            model.addAttribute("employee", employee);
            return "add-employee";
        }
        
        try {
            employeeService.saveEmployee(employee);
            redirectAttributes.addFlashAttribute("success", "Employee saved successfully!");
            return "redirect:/employees";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving employee: " + e.getMessage());
            return "redirect:/employees/showNewEmployeeForm";
        }
    }
    
    // Show form for updating employee
    @GetMapping("/showFormForUpdate/{id}")
    public String showFormForUpdate(@PathVariable(value = "id") Long id, Model model) {
        try {
            Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
            model.addAttribute("employee", employee);
            return "update-employee";
        } catch (Exception e) {
            model.addAttribute("error", "Employee not found!");
            return "redirect:/employees";
        }
    }
    
    // Update employee
    @PostMapping("/updateEmployee/{id}")
    public String updateEmployee(@PathVariable Long id, 
                                 @Valid @ModelAttribute("employee") Employee employee,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("employee", employee);
            return "update-employee";
        }
        
        try {
            Employee existingEmployee = employeeService.getEmployeeById(id).orElse(null);
            if (existingEmployee != null && !existingEmployee.getEmail().equals(employee.getEmail()) 
                && employeeService.isEmailExists(employee.getEmail())) {
                bindingResult.rejectValue("email", "error.employee", "Email address is already registered!");
                model.addAttribute("employee", employee);
                return "update-employee";
            }
            
            employeeService.updateEmployee(id, employee);
            redirectAttributes.addFlashAttribute("success", "Employee updated successfully!");
            return "redirect:/employees";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating employee: " + e.getMessage());
            return "redirect:/employees/showFormForUpdate/" + id;
        }
    }
    
    // Soft delete employee (set isActive = false)
    @GetMapping("/deleteEmployee/{id}")
    public String deleteEmployee(@PathVariable(value = "id") Long id, 
                                 RedirectAttributes redirectAttributes) {
        try {
            employeeService.softDeleteEmployee(id);
            redirectAttributes.addFlashAttribute("success", "Employee moved to inactive list successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting employee!");
        }
        return "redirect:/employees";
    }
    
    // Restore soft-deleted employee (set isActive = true)
    @GetMapping("/restoreEmployee/{id}")
    public String restoreEmployee(@PathVariable(value = "id") Long id, 
                                  RedirectAttributes redirectAttributes) {
        try {
            employeeService.restoreEmployee(id);
            redirectAttributes.addFlashAttribute("success", "Employee restored successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error restoring employee!");
        }
        return "redirect:/employees/inactive";
    }
    
    // Permanently delete employee (hard delete)
    @GetMapping("/permanentDelete/{id}")
    public String permanentDeleteEmployee(@PathVariable(value = "id") Long id, 
                                          RedirectAttributes redirectAttributes) {
        try {
            employeeService.hardDeleteEmployee(id);
            redirectAttributes.addFlashAttribute("success", "Employee permanently deleted from database!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error permanently deleting employee!");
        }
        return "redirect:/employees/inactive";
    }
    
    // View employee details
    @GetMapping("/view/{id}")
    public String viewEmployee(@PathVariable(value = "id") Long id, Model model) {
        try {
            Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
            model.addAttribute("employee", employee);
            return "view-employee";
        } catch (Exception e) {
            model.addAttribute("error", "Employee not found!");
            return "redirect:/employees";
        }
    }
    
    // Search employees (active only)
    @GetMapping("/search")
    public String searchEmployees(@RequestParam(value = "keyword", required = false) String keyword, 
                                  Model model) {
        List<Employee> employees;
        if (keyword != null && !keyword.isEmpty()) {
            employees = employeeService.searchEmployees(keyword);
            model.addAttribute("keyword", keyword);
            if (employees.isEmpty()) {
                model.addAttribute("error", "No active employees found matching '" + keyword + "'");
            }
        } else {
            employees = employeeService.getActiveEmployees();
        }
        model.addAttribute("employees", employees);
        model.addAttribute("activeCount", employeeService.getActiveEmployees().size());
        model.addAttribute("inactiveCount", employeeService.getInactiveEmployees().size());
        return "index";
    }
    
    // Filter by department (active only)
    @GetMapping("/filter")
    public String filterByDepartment(@RequestParam(value = "department", required = false) String department,
                                     Model model) {
        List<Employee> employees;
        if (department != null && !department.isEmpty()) {
            employees = employeeService.getEmployeesByDepartment(department);
            model.addAttribute("selectedDepartment", department);
            if (employees.isEmpty()) {
                model.addAttribute("error", "No active employees found in " + department + " department");
            }
        } else {
            employees = employeeService.getActiveEmployees();
        }
        model.addAttribute("employees", employees);
        model.addAttribute("activeCount", employeeService.getActiveEmployees().size());
        model.addAttribute("inactiveCount", employeeService.getInactiveEmployees().size());
        return "index";
    }
}