package com.example.taskflow_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.taskflow_backend.entity.User;

@Repository // tells spring that this is component of DataAccessLayer
public interface UserRepository extends JpaRepository<User, Long> {

    // we use optional user to avoid the null pointer exception
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
