package com.university.grades.repository;

import com.university.grades.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    Optional<Group> findByGroupName(String groupName);
    boolean existsByGroupName(String groupName);
    List<Group> findByDepartment_DepartmentId(Long departmentId);
}
