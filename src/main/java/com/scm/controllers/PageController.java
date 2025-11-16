package com.scm.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.scm.entities.ContactMessage;
import com.scm.entities.User;
import com.scm.forms.UserForm;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.ContactMessageService;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PageController 
{
    @Autowired
    private UserService userService;

    @Autowired
    private ContactMessageService contactMessageService;

    @GetMapping("/")
    public String index()
    {
        return "redirect:/home";
    }

    //home route
    @RequestMapping("/home")
    public String home(Model model)
    {
        System.out.println("Home Page Handler");
        model.addAttribute("name", "Daksh Technologes");
        model.addAttribute("YoutubeChannel","A2 Arya Tech");
        model.addAttribute("LinkedIn","https://www.linkedin.com/in/prashant-arya-822b65240?utm_source=share&utm_campaign=share_via&utm_content=profile&utm_medium=android_app");
        return "home";
    }
    //about route

    @RequestMapping("/about")
    public String aboutPage(Model model)
    {
        model.addAttribute("isLogin",true);
        System.out.println("About page loading");
        return "about";
    }

    //services
    @RequestMapping("/services")
    public String servicesPage()
    {
        System.out.println("Services page loading");
        return "services";
    }

    //Contact
    @GetMapping("/contact")
    public String showForm(Model model) {
        model.addAttribute("contactForm", new ContactMessage());
        return "contact";
    }

    @PostMapping("/contact")
    public String handleSubmit(@ModelAttribute("contactForm") ContactMessage contactForm, Model model) {
        try {
            contactMessageService.processMessage(contactForm);
            model.addAttribute("successMessage", "Your message has been sent successfully!");
            model.addAttribute("contactForm", new ContactMessage());
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to send message. Please try again later.");
        }
        return "redirect:/contact";
    }

    //login
    @GetMapping("/login")
    public String login() 
    {
        return new String("login");
    }
    
    //register
    @GetMapping("/register")
    public String register(Model model) 
    {
        UserForm userForm=new UserForm();
        //userForm.setName("Prashant Arya");
        model.addAttribute("userForm", userForm);
        return new String("register");
    }

    //processing register
    @RequestMapping(value="/do-register",method=RequestMethod.POST)
    public String processRegister(@Valid @ModelAttribute("userForm") UserForm userForm,
        BindingResult rBindingResult,
        HttpSession session)
    {
        System.out.println("Processing Registratioin");
        //fetch from data
        //UserForm
        System.out.println(userForm);
        //validate form data
        if(rBindingResult.hasErrors())
        {
            return "register";
        }

        //save to database
        //userservice
        //UserForm-----> User
        // User user=User.builder()
        // .name(userForm.getName())
        // .email(userForm.getEmail())
        // .about(userForm.getAbout())
        // .password(userForm.getPassword())
        // .phoneNumber(userForm.getPhoneNumber())
        // .profilePic("")
        // .build();

        User user=new User();
        user.setName(userForm.getName());
        user.setEmail(userForm.getEmail());
        user.setPassword(userForm.getPassword());
        user.setAbout(userForm.getAbout());
        user.setPhoneNumber(userForm.getPhoneNumber());
        user.setEnabled(false);
        //user.setProfilePic("null");

        User savedUser=userService.saveUser(user);
        System.out.println("User Saved");

        //message="Registration Successful"

        Message message=Message.builder().content("Registration Successful").type(MessageType.green).build();
        session.setAttribute("message", message);


        //redirect login page
        return "redirect:/register";
    }
}
