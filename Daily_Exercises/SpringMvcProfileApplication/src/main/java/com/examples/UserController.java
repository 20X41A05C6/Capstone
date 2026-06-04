package com.examples;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class UserController {

    // http://localhost:8080/ProfileApp/login
    @RequestMapping("/login")
    public String loginPage() {

        return "Login";
    }

    // http://localhost:8080/ProfileApp/signup
    @RequestMapping("/signup")
    public String signupPage() {

        return "Signup";
    }

    // http://localhost:8080/ProfileApp/profile
    @RequestMapping("/profile")
    public ModelAndView profilePage() {

        ModelAndView mv = new ModelAndView();

        mv.setViewName("Profile");

        mv.addObject("username", "chinnaa");
        mv.addObject("designation", "Java Developer");
        mv.addObject("imageurl",
                "https://cdn-icons-png.flaticon.com/512/3135/3135715.png");

        return mv;
    }
}