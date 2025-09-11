package com.repository;

import com.entity.Member;
import com.entity.Server;
import com.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByUser(User user);
    List<Member> findByServer(Server server);
    boolean existsByUserAndServer(User user, Server server);
    Optional<Member> findByUserAndServer(User user, Server server);
} 
