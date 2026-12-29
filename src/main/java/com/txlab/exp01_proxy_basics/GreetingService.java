package com.txlab.exp01_proxy_basics;

import org.springframework.stereotype.Service;

/** Experiment 01: a Spring bean with no annotations on its methods. */
@Service
public class GreetingService {

    public String greet(String name) {
        return "Hello, " + name;
    }
}
