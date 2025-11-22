package com.homecare.demo.repository;

import com.homecare.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByFullName(String fullName);

    @Query("SELECT u FROM User u WHERE u.email = :value OR u.fullName = :value")
    Optional<User> findByEmailOrFullName(@Param("value") String value);
}
