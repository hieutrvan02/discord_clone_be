package com.example.auth.repository;

import com.example.auth.entity.Server;
import com.example.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServerRepository extends JpaRepository<Server, Long> {
    List<Server> findByIsPrivateFalse();
    List<Server> findByOwner(User owner);
} 