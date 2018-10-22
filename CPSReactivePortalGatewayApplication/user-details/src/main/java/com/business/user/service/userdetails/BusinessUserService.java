package com.business.user.service.userdetails;

import com.business.user.service.userdetails.client.UserSerive;
import com.business.user.service.userdetails.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BusinessUserService {


    private UserSerive userService;

    public BusinessUserService(UserSerive userService) {
        this.userService = userService;
    }
//added simple method

    public User findByEmailAddress(String emailAddress){
        List<User> userlist = this.userService.findAll();
        Map<String, User> userMap = new HashMap<>();
        userlist.forEach(user -> {
            userMap.put(user.getEmailaddress(), user);
        });
        return userMap.get(emailAddress);
    }
}
