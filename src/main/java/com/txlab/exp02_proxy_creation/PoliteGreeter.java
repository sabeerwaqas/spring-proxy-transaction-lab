package com.txlab.exp02_proxy_creation;

/** Plain Java class, NOT a Spring bean. The "target" for hand-made proxies. */
public class PoliteGreeter implements Greeter {

    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }

    @Override
    public String greetTwice(String name) {
        return greet(name) + " / " + greet(name); // this.greet(...): goes straight to this object
    }
}
