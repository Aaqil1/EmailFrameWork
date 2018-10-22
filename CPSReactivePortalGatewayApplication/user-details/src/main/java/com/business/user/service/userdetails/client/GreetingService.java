package com.business.user.service.userdetails.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name = "CPSREACTIVEPORTALGATEWAYAPPLICATION", value = "CPSREACTIVEPORTALGATEWAYAPPLICATION" , url = "https://127.0.0.1:11111", fallback = GreetingServiceImpl.class)
public interface GreetingService {

    @RequestMapping(value = "/helloworld", method = RequestMethod.GET)
    public String greet();
}
