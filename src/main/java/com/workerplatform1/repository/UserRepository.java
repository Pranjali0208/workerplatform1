package com.workerplatform1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.workerplatform1.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
