package com.expensetracker.service;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final long LOCK_TIME_DURATION = 24; // hours
    private static final long RESET_TOKEN_EXPIRY_MINUTES = 30;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void increaseFailedAttempts(User user) {
        Integer attempts = user.getFailedLoginAttempts();
        int newFailAttempts = (attempts == null ? 0 : attempts) + 1;
        user.setFailedLoginAttempts(newFailAttempts);

        if (newFailAttempts >= MAX_FAILED_ATTEMPTS) {
            lock(user);
        }
        userRepository.save(user);
    }

    public void resetFailedAttempts(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Integer attempts = user.getFailedLoginAttempts();
            if (attempts != null && attempts > 0) {
                user.setFailedLoginAttempts(0);
                user.setLockTime(null); // Ensure lock is cleared if they log in successfully
                userRepository.save(user);
            }
        }
    }

    public void lock(User user) {
        user.setLockTime(LocalDateTime.now().plusHours(LOCK_TIME_DURATION));
        user.setFailedLoginAttempts(MAX_FAILED_ATTEMPTS); // Keep max to show locked state if needed
        userRepository.save(user);
    }

    public boolean unlockHelper(User user) {
        if (user.getLockTime() != null && user.getLockTime().isBefore(LocalDateTime.now())) {
            user.setLockTime(null);
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public String generateResetToken(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(RESET_TOKEN_EXPIRY_MINUTES));
            userRepository.save(user);
            // In a real app, send email here. For now, we return it to be displayed/logged.
            return token;
        }
        return null;
    }

    public boolean validateResetToken(String token) {
        Optional<User> userOpt = userRepository.findByResetToken(token);
        return userOpt.map(user -> !isTokenExpired(user.getResetTokenExpiry())).orElse(false);
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<User> userOpt = userRepository.findByResetToken(token);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (isTokenExpired(user.getResetTokenExpiry())) {
                return false;
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);
            user.setFailedLoginAttempts(0); // Also unlock if they reset password
            user.setLockTime(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    private boolean isTokenExpired(LocalDateTime expiryDate) {
        return expiryDate != null && expiryDate.isBefore(LocalDateTime.now());
    }
}
