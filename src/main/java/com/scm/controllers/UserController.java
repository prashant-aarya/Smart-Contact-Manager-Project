package com.scm.controllers;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/user")
public class UserController 
{
    //User dashboard page

    @RequestMapping("/dashboard")
    public String userDashboard() 
    {
        System.out.println("User Dashboard");
        return "user/dashboard";
    }
    
    //user profile page

     @RequestMapping("/profile")
    public String userProfile(Model model,Authentication authentication) 
    {  

        return "user/profile";
    }

    //user add contact page

    //user view contacts

    //user edit contact

    //user delete contact

    //user search contact
    
}
