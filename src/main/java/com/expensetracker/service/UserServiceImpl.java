package com.expensetracker.service;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public void toggleUserStatus(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        Boolean currentStatus = user.getEnabled();
        user.setEnabled(currentStatus == null ? true : !currentStatus);
        userRepository.save(user);
    }

    @Override
    public long getUserCount() {
        return userRepository.count();
    }

    @Override
    public long getLockedUserCount() {
        // Assuming locked means enabled = false for now, or check for lockTime != null
        // Based on user requirements "Deactivate abusive user", we use enabled flag.
        // We can also count locked users via lockTime if needed, but for simplicity
        // let's return disabled count.
        // Or better, let's filter by enabled = false.
        // But JpaRepository doesn't have countByEnabled automatically unless we add it.
        // I will add it to repo later, for now let's just stream findAll or simpler.
        // Actually, let's stick to standard repo methods. I'll add countByEnabledFalse
        // to repo.
        return userRepository.findAll().stream().filter(u -> !Boolean.TRUE.equals(u.getEnabled())).count();
    }
}
