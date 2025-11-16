package com.scm.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.scm.entities.User;
import com.scm.helpers.Helper;
import com.scm.services.UserService;

@ControllerAdvice
public class RootController //eske method hrr ek request ke liye execute hoga
{
    private Logger logger=LoggerFactory.getLogger(this.getClass());

    @Autowired
    private UserService userService;

    @ModelAttribute
    public void addLoggedInUserInformation(Model model,Authentication authentication) //Ye Method es class ke hrr url pr clega
    {
        if(authentication==null)
        {
            model.addAttribute("loggedInUser", null);
            return;
        }
        System.out.println("Adding logged in user information to the model");
        String username=Helper.getEmailOfLoggedInUser(authentication);
        logger.info("User logged in : {}",username);
        //database se data ko fetch krna 
        User user=userService.getUserByEmail(username);
        System.out.println(user);
         System.out.println(user.getName());
         System.out.println(user.getEmail());
         System.out.println("Profile pic: " + user.getProfilePic());

         model.addAttribute("loggedInUser", user);
    }
}
