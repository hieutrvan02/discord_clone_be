package com.example.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "channel")
public class Channel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type; // "text" hoặc "voice"

    // Channel thuộc server nào
    @ManyToOne
    @JoinColumn(name = "server_id")
    private Server server;

    // Danh sách message trong channel
    @OneToMany(mappedBy = "channel")
    private List<Message> messages;
} 