package com.pazarix.repository;

import com.pazarix.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findAllByOrderByIdDesc();

    List<User> findByRole_NameOrderByIdDesc(String roleName);

    long countByRole_Name(String roleName);
}
