package com.pramaanhire.pramaanhire.repository;

import com.pramaanhire.pramaanhire.entity.User;
import com.pramaanhire.pramaanhire.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndRole(String email, Role role);
}