package com.example.sirh.modules.auth.repository;

import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByAgentId(Long agentId);

    boolean existsByAgentId(Long agentId);

    boolean existsByAgentIdAndIdNot(Long agentId, Long id);

    @Query("""
            SELECT COUNT(u) FROM User u
            JOIN u.roles r
            WHERE u.enabled = true
              AND r = :role
            """)
    long countEnabledUsersByRole(@Param("role") Role role);
}
