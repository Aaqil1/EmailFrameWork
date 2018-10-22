package com.business.user.service.userdetails.client;

import com.business.user.service.userdetails.domain.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name="USERREPOSITORYSERVICE", value="USERREPOSITORYSERVICE", url = "127.0.0.1:8762", fallback = UserServiceImpl.class)
public interface UserSerive {
    @RequestMapping(value = "/users", method = RequestMethod.GET)
    public List<User> findAll();

    @RequestMapping(value = "/users/findByEmailId", method = RequestMethod.GET)
    public User findByEmailId(@RequestParam(value = "emailaddress")String emailAddress);

    @RequestMapping(value = "/user/findById/{userid}", method = RequestMethod.GET)
    public User findByUserId(@PathVariable("userid")String userid);
}
