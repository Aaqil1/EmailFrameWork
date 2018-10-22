package com.business.user.service.userdetails;

import com.business.user.service.userdetails.client.UserSerive;
import com.business.user.service.userdetails.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/business/businessuser")
public class UserController {

    @Autowired
    private UserSerive userSerive;

    @Autowired
    private BusinessUserService businessUserService;

    @RequestMapping(method = RequestMethod.GET)
    public List<User> findAll(){
        return userSerive.findAll();
    }

    @RequestMapping(value = "/findByEmailId",method = RequestMethod.GET)
    public User findByEmailId(@RequestParam(value = "emailaddress") String emailAddress){
        return userSerive.findByEmailId(emailAddress);
    }

    @RequestMapping(value = "/user/findById/{userid}", method = RequestMethod.GET)
    public User findByUserId(@PathVariable("userid")String userid){
        return userSerive.findByUserId(userid);
    }
}
