package com.example.service.repository;

import com.example.service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserName (String userName);
    Optional<User> findByEmail(String email);
    @Query("SELECT u FROM User u WHERE u.id = :id")
    User findById(@Param("id") long id);
    @Query("SELECT u.id FROM User u WHERE u.userName = :username")
    Long findUserIdByUsername(@Param("username") String username);
}
