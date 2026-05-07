package com.roastitup.backend.models;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "roasts")
public class Roast {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String username;
    private String profileImageUrl;

    // Fix: We use @Lob and columnDefinition = "TEXT" to allow
    // the AI to write a novel-length roast if it wants to.
    @Lob
    @Column(columnDefinition = "TEXT")
    private String roastBody;

    private String headline;
    private Integer score;
    private String datingLife;

    private String source;

    private LocalDateTime createdAt = LocalDateTime.now();
}