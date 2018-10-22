package com.business.user.service.userdetails.client;

import com.business.user.service.userdetails.BusinessUserService;
import com.business.user.service.userdetails.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class UserServiceImpl implements UserSerive {



    @Override
    public List<User> findAll() {
        return Collections.emptyList();
    }

    @Override
    public User findByEmailId(String emailAddress) {
        return new User();
    }

    @Override
    public User findByUserId(String userid) {
        return new User();
    }
}
