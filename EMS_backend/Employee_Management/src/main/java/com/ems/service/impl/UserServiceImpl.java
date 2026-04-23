package com.ems.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ems.model.User;
import com.ems.repository.UserRepository;
import com.ems.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getEmployeesByHrId(Long hrId) {
        return userRepository.findByHr_Id(hrId);
    }
}
