package com.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "message")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // NgÆ°á»i gá»­i
    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;

    // Channel mÃ  message thuá»™c vá»
    @ManyToOne
    @JoinColumn(name = "channel_id")
    private Channel channel;

    private Instant createdAt = Instant.now();
}

