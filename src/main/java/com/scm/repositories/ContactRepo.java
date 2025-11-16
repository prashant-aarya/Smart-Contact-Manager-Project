package com.scm.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.scm.entities.Contact;
import com.scm.entities.User;

@Repository
public interface ContactRepo extends JpaRepository<Contact,String>
{
    //Find the contact by user
    //Custom finder method
    Page<Contact> findByUser(User user,Pageable pageable);

    //Custom query method
    @Query("Select c from Contact c where c.user.id=:userId")
    List<Contact> findByUserId(@Param("userId")String userId);


    Page<Contact> findByNameContaining(String namekeyword,Pageable pageable);
    Page<Contact> findByEmailContaining(String emailkeyword,Pageable pageable);
    Page<Contact> findByPhoneNumberContaining(String phonekeyword,Pageable pageable);

}
