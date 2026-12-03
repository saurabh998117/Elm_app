
package com.example.leave_management.repository;

import com.example.leave_management.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import com.example.leave_management.entity.Role;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    @EntityGraph(attributePaths = {"employee", "employee.manager"})
    List<User> findByRole(Role role);

    @EntityGraph(attributePaths = {"employee", "employee.manager"})
    Optional<User> findByEmployee_Id(Long employeeId);

    long countByRole(Role role);
}
