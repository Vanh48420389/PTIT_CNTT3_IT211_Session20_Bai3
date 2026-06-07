package org.example.it211_session20_bai3.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user_tokens")
@Data
public class UserToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500)
    private String accessToken;

    @Column(length = 500)
    private String refreshToken;

    private boolean isRevoked;
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;
}