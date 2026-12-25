package com.sakib.splitSense.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_resets")
public class PasswordReset {
    @Id
    public Long userId;
    public String codeHash;          // null once used
    public LocalDateTime expiresAt;
    public int attempts;
    public LocalDateTime windowStart; // limits how many emails per hour
    public int sent;
}
