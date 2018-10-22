package com.business.user.service.userdetails;

import com.business.user.service.userdetails.client.GreetingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/greeting")
public class GreetingController {

    @Autowired
    GreetingService greetingService;

    @RequestMapping(method = RequestMethod.GET)
    public String greet(){
        return greetingService.greet();
    }
}
