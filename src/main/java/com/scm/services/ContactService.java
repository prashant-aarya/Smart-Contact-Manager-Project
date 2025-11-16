package com.scm.services;

import java.util.List;

import org.springframework.data.domain.Page;

import com.scm.entities.Contact;
import com.scm.entities.User;

public interface ContactService 
{
    //Save Contact
    Contact save(Contact contact);

    //update contact
    Contact update(Contact contact);

    //Get Contacts
    List<Contact> getAll();

    //get contact by id
    Contact getById(String id);

    //delete contact
    void delete (String id);

    //Search contact
    Page<Contact> searchByName(String nameKeyword,int size,int page,String sortBy,String order);
    Page<Contact> searchByEmail(String emailKeyword,int size,int page,String sortBy,String order);
    Page<Contact> searchByPhoneNumber(String phoneNumberKeyword,int size,int page,String sortBy,String order);

    //get contact by userId
    List <Contact> getByUserId(String userId);

    Page<Contact> getByUser(User user,int page,int size,String sortField,String sortDirection);     //Paginate



}
