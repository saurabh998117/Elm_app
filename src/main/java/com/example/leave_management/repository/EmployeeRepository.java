
package com.example.leave_management.repository;

import com.example.leave_management.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    List<Employee> findAllByOrderByFullNameAsc();

    List<Employee> findByManager_IdOrderByFullNameAsc(Long managerId);

    List<Employee> findByManager_Id(Long managerId);

    boolean existsByManager_Id(Long managerId);

    long countByManager_Id(Long managerId);

    boolean existsByDepartmentIgnoreCase(String department);

    @Modifying
    @Query("update Employee e set e.department = :newName where lower(e.department) = lower(:oldName)")
    int renameDepartment(@Param("oldName") String oldName, @Param("newName") String newName);
}
