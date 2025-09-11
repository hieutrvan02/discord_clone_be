package com.repository;

import com.entity.Channel;
import com.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChannelRepository extends JpaRepository<Channel, Long> {
    List<Channel> findByServer(Server server);
    List<Channel> findByType(String type);
    boolean existsByNameAndServer(String name, Server server);
    boolean existsByNameAndServerAndIdNot(String name, Server server, Long id);
}
