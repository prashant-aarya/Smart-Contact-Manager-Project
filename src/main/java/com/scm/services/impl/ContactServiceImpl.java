package com.scm.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.helpers.ResourceNotFoundException;
import com.scm.repositories.ContactRepo;
import com.scm.repositories.UserRepo;
import com.scm.services.ContactService;

@Service
public class ContactServiceImpl implements ContactService
{
    @Autowired
    private final UserRepo userRepo;
    @Autowired
    private ContactRepo contactRepo;

    ContactServiceImpl(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public Contact save(Contact contact) 
    {
        String contactId=UUID.randomUUID().toString();
        contact.setId(contactId);
        return contactRepo.save(contact);
        
    }

    @Override
    public Contact update(Contact contact) {
        var contactOld=contactRepo.findById(contact.getId()) 
        .orElseThrow(()->new ResourceNotFoundException("Contact not found"));
        contactOld.setName(contact.getName());
        contactOld.setEmail(contact.getEmail());
        contactOld.setAddress(contact.getAddress());
        contactOld.setDescription(contact.getDescription());
        contactOld.setPhoneNumber(contact.getPhoneNumber());
        contactOld.setPictures(contact.getPictures());
        contactOld.setCloudinaryImagePublicId(contact.getCloudinaryImagePublicId());
        contactOld.setFavorite(contact.isFavorite());
        contactOld.setWebsiteLink(contact.getWebsiteLink());
        contactOld.setLinkedInLink(contact.getLinkedInLink());  
        return contactRepo.save(contactOld);
    }

    @Override
    public List<Contact> getAll() {
        return contactRepo.findAll();
    }

    @Override
    public Contact getById(String id) {
        return contactRepo.findById(id).orElseThrow(()-> new ResourceNotFoundException("Contact not found with given id : "+id));
    }

    @Override
    public void delete(String id) {
        var contact=contactRepo.findById(id)
        .orElseThrow(()-> new ResourceNotFoundException("Contact not found with given id : "+id));
        contactRepo.delete(contact);
    }


    @Override
    public List<Contact> getByUserId(String userId) {
        return contactRepo.findByUserId(userId);
    }

    @Override
    public Page<Contact> getByUser(User user,int page,int size,String sortBy,String direction) 
    {
        Sort sort=direction.equals("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();   //Paginate
        var pageable=PageRequest.of(page, size,sort);   //Paginate
        return contactRepo.findByUser(user,pageable);
    }

    @Override
    public Page<Contact> searchByName(String nameKeyword, int size, int page, String sortBy, String order) 
    {
       Sort sort=order.equals("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();
       var pageable=PageRequest.of(page, size,sort);
       return contactRepo.findByNameContaining(nameKeyword, pageable);
    }

    @Override
    public Page<Contact> searchByEmail(String emailKeyword, int size, int page, String sortBy, String order) {
        Sort sort=order.equals("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();
       var pageable=PageRequest.of(page, size,sort);
       return contactRepo.findByNameContaining(emailKeyword, pageable);
    }

    @Override
    public Page<Contact> searchByPhoneNumber(String phoneNumberKeyword, int size, int page, String sortBy,
            String order) {
        Sort sort=order.equals("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();
       var pageable=PageRequest.of(page, size,sort);
       return contactRepo.findByNameContaining(phoneNumberKeyword, pageable);
    }

    

}
