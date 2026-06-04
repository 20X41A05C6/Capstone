package com.examples;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class LoginController {

    // http://localhost:8080/SpringMvcJavaConfig/login
    @RequestMapping("/login")
    public String showLogin() {

        return "LoginPage";
    }

    // http://localhost:8080/SpringMvcJavaConfig/welcome
    @RequestMapping("/welcome")
    public ModelAndView showProfile() {

        ModelAndView mv = new ModelAndView();

        mv.setViewName("Profile");

        mv.addObject("username", "chinnaaa");

        return mv;
    }
}