package com.example.leave_management;

import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.LeaveType;
import com.example.leave_management.entity.Role;
import com.example.leave_management.entity.User;
import com.example.leave_management.repository.EmployeeRepository;
import com.example.leave_management.repository.LeaveTypeRepository;
import com.example.leave_management.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class LeaveManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(LeaveManagementApplication.class, args);
	}

	@Bean
	ApplicationRunner seedDefaults(
			EmployeeRepository employeeRepository,
			UserRepository userRepository,
			LeaveTypeRepository leaveTypeRepository) {
		return args -> {
			seedDemoAdmin(employeeRepository, userRepository);
			seedLeaveTypes(leaveTypeRepository);
		};
	}

	private void seedDemoAdmin(
			EmployeeRepository employeeRepository,
			UserRepository userRepository) {
		if (userRepository.countByRole(Role.ADMIN) > 0
				|| userRepository.existsByUsername("admin")
				|| employeeRepository.existsByEmployeeCode("EMP-DEMO-ADMIN")
				|| employeeRepository.existsByEmail("admin.demo@example.com")) {
			return;
		}

		Employee employee = new Employee();
		employee.setEmployeeCode("EMP-DEMO-ADMIN");
		employee.setFullName("Demo Admin");
		employee.setEmail("admin.demo@example.com");
		employee.setDepartment("Operations");
		employee.setDesignation("Administrator");
		employee.setJoiningDate(LocalDate.now());
		Employee savedEmployee = employeeRepository.save(employee);

		User adminUser = new User();
		adminUser.setEmployee(savedEmployee);
		adminUser.setUsername("admin");
		adminUser.setPasswordHash("admin123");
		adminUser.setRole(Role.ADMIN);
		userRepository.save(adminUser);
	}

	private void seedLeaveTypes(LeaveTypeRepository leaveTypeRepository) {
		if (leaveTypeRepository.count() > 0) {
			return;
		}
		leaveTypeRepository.saveAll(List.of(
				leaveType("Casual", "Personal time off", 12),
				leaveType("Sick", "Medical leave", 10),
				leaveType("Earned", "Earned annual leave", 20)
		));
	}

	private LeaveType leaveType(String name, String description, int maxDays) {
		LeaveType type = new LeaveType();
		type.setName(name);
		type.setDescription(description);
		type.setMaxDays(maxDays);
		type.setActive(true);
		return type;
	}

}
