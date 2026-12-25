package com.sakib.splitSense.service;

import com.sakib.splitSense.model.PasswordReset;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.PasswordResetRepository;
import com.sakib.splitSense.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class PasswordResetService {
    private final UserRepository users;
    private final PasswordResetRepository resets;
    private final PasswordEncoder encoder;
    private final MailService mail;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(UserRepository users, PasswordResetRepository resets,
                                PasswordEncoder encoder, MailService mail) {
        this.users = users;
        this.resets = resets;
        this.encoder = encoder;
        this.mail = mail;
    }

    @Transactional
    public void sendCode(String email) {
        User user = users.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (user == null || user.isDeleted()) return;   // say nothing about who has an account

        LocalDateTime now = LocalDateTime.now();
        PasswordReset r = resets.lockByUserId(user.getId()).orElseGet(PasswordReset::new);
        r.userId = user.getId();
        if (r.windowStart == null || r.windowStart.isBefore(now.minusHours(1))) {
            r.windowStart = now;
            r.sent = 0;
        }
        if (r.sent >= 3) return;                        // 3 emails an hour

        String code = String.format("%06d", random.nextInt(1_000_000));
        r.codeHash = encoder.encode(code);
        r.expiresAt = now.plusMinutes(10);
        r.attempts = 0;
        r.sent++;
        resets.save(r);
        mail.sendResetCode(user.getEmail(), code);
    }

    // noRollbackFor: a wrong guess must still be counted
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void reset(String email, String code, String newPassword) {
        ResponseStatusException bad =
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong or expired code");

        User user = users.findByEmail(email.trim().toLowerCase()).orElseThrow(() -> bad);
        PasswordReset r = resets.lockByUserId(user.getId()).orElseThrow(() -> bad);
        if (user.isDeleted() || r.codeHash == null || r.attempts >= 5
                || r.expiresAt.isBefore(LocalDateTime.now())) throw bad;

        if (!encoder.matches(code.trim(), r.codeHash)) {
            r.attempts++;
            throw bad;
        }
        user.setPasswordHash(encoder.encode(newPassword));
        r.codeHash = null;
    }
}
