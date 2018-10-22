package com.cantor.cfsecured.portal.reactive.gateway.controller;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/helloworld")
public class ControllerTestCPS {

    @RequestMapping(method = RequestMethod.GET)
    public String greet(){
        return "Hello CPS Reactive Portal";
    }
}
