package com.business.user.service.userdetails.client;

import org.springframework.stereotype.Component;

@Component
public class GreetingServiceImpl implements GreetingService {
    @Override
    public String greet() {
        return "Sorry for inconvinence!!! \n Please try after some time.....:)";
    }
}
