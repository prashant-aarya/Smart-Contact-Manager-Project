package com.scm.controllers;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.forms.ContactForm;
import com.scm.helpers.AppConstants;
import com.scm.helpers.Helper;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.ContactService;
import com.scm.services.ImageService;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/user/contacts")
public class ContactController 
{
    private Logger logger=LoggerFactory.getLogger(ContactForm.class);
    @Autowired
    private ContactService contactService;

    @Autowired
    private ImageService imageService;
    @Autowired
    private UserService userService;

    @RequestMapping("/add")

    //add contact page:handler
    public String addContactView(Model model)
    {
        ContactForm contactForm=new ContactForm();
        //contactForm.setName("Prashant Arya");
        //contactForm.setFavorite(true);
        model.addAttribute("contactForm", contactForm);
        return "user/add_contact";
    }

    @RequestMapping(value="/add",method=RequestMethod.POST)
    public String saveContact(
    @Valid 
    @ModelAttribute 
    ContactForm contactForm,
    BindingResult result,
    Authentication authentication,
    HttpSession session)
    {
        //process the form data
        String username=Helper.getEmailOfLoggedInUser(authentication);

        //Validation Form--> add validation logic here
        if(result.hasErrors())
        {
            session.setAttribute("message", Message.builder()
            .content("Please correct the following errors")
            .type(MessageType.red)
            .build());
            return "user/add_contact";
        }

        //form ---> contact
        User user=userService.getUserByEmail(username);

        //image process
        //logger.info("File Information : {}",contactForm.getContactImage().getOriginalFilename()); //Console pr name aayega file ka

        
        //Process the contact picture
        Contact contact=new Contact();
        contact.setName(contactForm.getName());
        contact.setFavorite(contactForm.isFavorite());
        contact.setEmail(contactForm.getEmail());
        contact.setPhoneNumber(contactForm.getPhoneNumber());
        contact.setAddress(contactForm.getAddress());
        contact.setDescription(contactForm.getDescription());
        contact.setUser(user);
        contact.setWebsiteLink(contactForm.getWebsiteLink());
        contact.setLinkedInLink(contactForm.getLinkedinLink());

       if(contactForm.getContactImage()!=null && !contactForm.getContactImage().isEmpty())
       {
         //upload krne ka code
        String filename=UUID.randomUUID().toString();
        String fileURL=imageService.uploadImage(contactForm.getContactImage(),filename);
        contact.setPictures(fileURL);
        contact.setCloudinaryImagePublicId(filename);
       }

        //Save to database
        contactService.save(contact);
        System.out.println(contactForm);

        //3 set the contact picture url

        //4 set message to be displayed on the view

        session.setAttribute("message", Message.builder()
            .content("You have successfully added a new contact")
            .type(MessageType.green)
            .build());
        //set the contact picture
        return "redirect:/user/contacts/add";
    }


    //view contacts
    @RequestMapping
    public String viewContacts(
        @RequestParam(value="page",defaultValue = "0") int page,    //Paginate
        @RequestParam(value="size",defaultValue=AppConstants.PAGE_SIZE+"") int size,     //Paginate
        @RequestParam(value="sortBy",defaultValue = "name") String sortBy,   //Paginate
        @RequestParam(value="direction",defaultValue = "asc") String direction,   //Paginate
        Model model,Authentication authentication)
    {
        //load all the user contacts
        String username=Helper.getEmailOfLoggedInUser(authentication);   
        User user=userService.getUserByEmail(username);
        Page<Contact> pageContact = contactService.getByUser(user,page,size,sortBy,direction);  //Paginate
        model.addAttribute("pageContact", pageContact);
        model.addAttribute("pageSize", AppConstants.PAGE_SIZE);

        return "user/contacts";
    }



    //delete contact
    @RequestMapping("/delete/{contactId}")
    public String deleteContact(@PathVariable String contactId ,
    HttpSession session)
    {
        contactService.delete(contactId);
        logger.info("contactId {} deleted",contactId);
        session.setAttribute("message", Message.builder()
        .content("Contact is Deleted Successfully")
        .type(MessageType.green).build());
        return "redirect:/user/contacts";
    }

    //Search Handler
    @RequestMapping("/search")
    public String searchHandler(
    @RequestParam("field") String field,
    @RequestParam("keyword") String value,
    @RequestParam(value="size",defaultValue = AppConstants.PAGE_SIZE +"")int size,
    @RequestParam(value="page",defaultValue = "0") int page,
    @RequestParam(value="sortBy",defaultValue = "name") String sortBy,
    @RequestParam(value="direction",defaultValue = "asc")String direction,
    Model model
    )
    {
        logger.info("field {} keyword",field,value);
        
        Page<Contact> pageContact=null;
        if(field.equalsIgnoreCase("name"))
        {
            pageContact=contactService.searchByName(value, size, page, sortBy, direction);
        }
        else if(field.equalsIgnoreCase("email"))
        {
            pageContact=contactService.searchByEmail(value, size, page, sortBy, direction);
        }
        else if(field.equalsIgnoreCase("phoneNumber"))
        {
            pageContact=contactService.searchByPhoneNumber(value, size, page, sortBy, direction);
        }

        logger.info("pageContact {}", pageContact);
        model.addAttribute("pageContact", pageContact);

        return "user/search";
    }

    @GetMapping("/view/{contactId}")
    public String updateContactFormView(
        @PathVariable("contactId") String contactId,
        Model model)
    {
        var contact=contactService.getById(contactId);
        ContactForm contactForm=new ContactForm();
        contactForm.setName(contact.getName());
        contactForm.setEmail(contact.getEmail());
        contactForm.setPhoneNumber(contact.getPhoneNumber());
        contactForm.setAddress(contact.getAddress());
        contactForm.setDescription(contact.getDescription());
        contactForm.setFavorite(contact.isFavorite());
        contactForm.setWebsiteLink(contact.getWebsiteLink());
        contactForm.setLinkedinLink(contact.getLinkedInLink());
        contactForm.setPicture(contact.getPictures());
        model.addAttribute("contactForm", contactForm);
        model.addAttribute("contactId", contactId);
        return "user/update_contact_view";
    }


    @RequestMapping(value="/update/{contactId}",method=RequestMethod.POST)
    public String updateContact(@PathVariable("contactId") String contactId,@Valid @ModelAttribute ContactForm contactForm,
    BindingResult bindingResult,Model model)
    {

        if(bindingResult.hasErrors())
        {
            return "user/update_contact_view";
        }
        var con=contactService.getById(contactId);
        con.setId(contactId);
        con.setName(contactForm.getName());
        con.setEmail(contactForm.getEmail());
        con.setPhoneNumber(contactForm.getPhoneNumber());
        con.setAddress(contactForm.getAddress());
        con.setDescription(contactForm.getDescription());
        con.setFavorite(contactForm.isFavorite());
        con.setWebsiteLink(contactForm.getWebsiteLink());
        con.setLinkedInLink(contactForm.getLinkedinLink());
        

        //process image
        if(contactForm.getContactImage()!=null && !contactForm.getContactImage().isEmpty())
        {
            logger.info("File is not empty");
            String fileName=UUID.randomUUID().toString();
            String imageUrl=imageService.uploadImage(contactForm.getContactImage(), fileName);
            con.setCloudinaryImagePublicId(fileName);
            con.setPictures(imageUrl);
            contactForm.setPicture(imageUrl);
        }
        else{
            logger.info("File is empty");
        }



        var updateCon = contactService.update(con);
        logger.info("updated contact {}",updateCon);
        model.addAttribute("message", Message.builder().content("Contact Updated").type(MessageType.green).build());
        return "redirect:/user/contacts/view/"+contactId;
    }


}
