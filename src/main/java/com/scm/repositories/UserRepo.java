package com.scm.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.scm.entities.User;


@Repository
public interface UserRepo extends JpaRepository<User,String>
{
    //Extrea methods db relatedoperations
    //custom query method

    //custom finder method
    Optional<User>findByEmail(String email);    //Userdefine query
    Optional<User>findByEmailAndPassword(String email,String password);   //Userdefine method
    Optional<User>findByEmailToken(String id);
}
