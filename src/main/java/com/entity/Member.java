package com.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "member")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User lÃ  thÃ nh viÃªn
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Server mÃ  user tham gia
    @ManyToOne
    @JoinColumn(name = "server_id")
    private Server server;

    // Vai trÃ² trong server: "owner", "admin", "member"
    @Column(nullable = false)
    private String role;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();
    }
}
