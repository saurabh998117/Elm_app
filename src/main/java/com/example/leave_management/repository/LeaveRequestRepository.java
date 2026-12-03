
package com.example.leave_management.repository;

import com.example.leave_management.entity.LeaveRequest;
import com.example.leave_management.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployee_IdOrderByAppliedAtDesc(Long employeeId);

    long countByStatus(LeaveStatus status);

    boolean existsByEmployee_Id(Long employeeId);

    @Query("""
            select request from LeaveRequest request
            join fetch request.employee employee
            join fetch request.leaveType leaveType
            where (:status is null or request.status = :status)
              and (:employeeId is null or employee.id = :employeeId)
              and (:leaveTypeId is null or leaveType.id = :leaveTypeId)
            order by request.appliedAt desc
            """)
    List<LeaveRequest> search(
            @Param("status") LeaveStatus status,
            @Param("employeeId") Long employeeId,
            @Param("leaveTypeId") Long leaveTypeId);

    @Query("""
            select request from LeaveRequest request
            join fetch request.employee
            join fetch request.leaveType
            where request.id = :id
            """)
    Optional<LeaveRequest> findDetailedById(@Param("id") Long id);

    long countByEmployee_Manager_IdAndStatus(Long managerId, LeaveStatus status);

    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            JOIN FETCH lr.leaveType
            WHERE e.manager.id = :managerId
            ORDER BY lr.appliedAt DESC
            """)
    List<LeaveRequest> findAllForManager(@Param("managerId") Long managerId);

    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            JOIN FETCH lr.leaveType
            WHERE e.manager.id = :managerId
              AND lr.status = :status
            ORDER BY lr.appliedAt DESC
            """)
    List<LeaveRequest> findAllForManagerByStatus(
            @Param("managerId") Long managerId,
            @Param("status") LeaveStatus status);

    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            JOIN FETCH lr.leaveType
            WHERE e.manager.id = :managerId
              AND lr.status IN :statuses
            ORDER BY lr.appliedAt DESC
            """)
    List<LeaveRequest> findHistoryForManager(
            @Param("managerId") Long managerId,
            @Param("statuses") Collection<LeaveStatus> statuses);

    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            LEFT JOIN FETCH e.manager
            JOIN FETCH lr.leaveType
            WHERE lr.id = :id
            """)
    Optional<LeaveRequest> findByIdWithEmployeeAndManager(@Param("id") Long id);
}
