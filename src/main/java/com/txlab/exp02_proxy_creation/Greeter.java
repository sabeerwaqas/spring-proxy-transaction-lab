package com.txlab.exp02_proxy_creation;

/** Experiment 02: an interface used to build proxies BY HAND, without Spring beans. */
public interface Greeter {

    String greet(String name);

    /** Calls greet() twice on `this`. Shows which calls a proxy can and cannot see. */
    String greetTwice(String name);
}
