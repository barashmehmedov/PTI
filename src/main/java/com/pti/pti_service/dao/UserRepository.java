package com.pti.pti_service.dao;

import com.pti.pti_service.model.Role;
import com.pti.pti_service.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findByRoleOrderByFullNameAsc(Role role);

    @Query("""
           SELECT DISTINCT u FROM User u
           JOIN u.specializations s
           WHERE u.role = :role
             AND u.enabled = true
             AND s.id = :categoryId
           ORDER BY u.fullName ASC
           """)
    List<User> findEnabledByRoleAndCategory(
            @Param("role") Role role,
            @Param("categoryId") Long categoryId
    );
}