package com.campusxchange.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.campusxchange.api.model.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
