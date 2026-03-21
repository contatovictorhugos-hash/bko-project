package com.backoffice.core.repository;

import com.backoffice.core.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, java.util.UUID> {
    Optional<User> findByUsername(String username);

    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u WHERE " +
           "(:search IS NULL OR :search = '' " +
           "   OR LOWER(CAST(u.username AS text)) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "   OR LOWER(CAST(u.name AS text)) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "   OR LOWER(CAST(u.email AS text)) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "   OR LOWER(CAST(u.cpf AS text)) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:role IS NULL OR :role = '' OR CAST(u.role AS text) = :role) " +
           "AND (:active IS NULL OR u.active = :active) " +
           "AND (:position IS NULL OR :position = '' " +
           "   OR LOWER(CAST(u.position AS text)) LIKE LOWER(CONCAT('%', :position, '%')))")
    org.springframework.data.domain.Page<User> searchUsers(
            @org.springframework.data.repository.query.Param("search") String search,
            @org.springframework.data.repository.query.Param("role") String role,
            @org.springframework.data.repository.query.Param("active") Boolean active,
            @org.springframework.data.repository.query.Param("position") String position,
            org.springframework.data.domain.Pageable pageable);
}
