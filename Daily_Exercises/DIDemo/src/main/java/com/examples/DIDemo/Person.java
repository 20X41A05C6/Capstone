package com.examples.DIDemo;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Person {

    @Autowired
    private Vehicle vehicle;

    public void travel() {
        vehicle.move();
    }
}