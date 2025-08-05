package com.example.javaserviceproject.repository;

import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRoleAndIsActive(Role role, Boolean isActive);
    List<User> findByRole(Role role);
    List<User> findByIsActive(Boolean isActive);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findUsersByIsActive(Boolean status);
}