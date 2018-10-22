package com.user.data.service.userrepository.controller;


import com.user.data.service.userrepository.model.User;
import com.user.data.service.userrepository.repository.UserRepository;
import com.user.data.service.userrepository.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired

    @RequestMapping(method = RequestMethod.GET)
    public List<User> findAll(){
        return (List<User>) userService.findAll();
    }

    @RequestMapping(method = RequestMethod.GET, value = "/findByEmailId")
    public User findByEmailId(@RequestParam("emailaddress") String emailaddress){ return userService.findByEmailId(emailaddress);}
}
