package com.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "server")
public class Server {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "is_private")
    private Boolean isPrivate = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Owner cá»§a server
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    // Danh sÃ¡ch channel (báº¡n cÃ³ thá»ƒ bá»• sung sau)
    // @OneToMany(mappedBy = "server")
    // private List<Channel> channels;

    // Danh sÃ¡ch member
    @OneToMany(mappedBy = "server")
    private List<Member> members;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
