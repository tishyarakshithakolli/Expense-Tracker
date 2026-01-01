package com.expensetracker.service;

import com.expensetracker.model.User;
import java.util.List;

public interface UserService {
    List<User> findAll();

    void deleteUser(Long id);

    void toggleUserStatus(Long id);

    long getUserCount();

    long getLockedUserCount();

}
