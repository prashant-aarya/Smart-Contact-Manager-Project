package com.scm.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.scm.entities.User;
import com.scm.helpers.AppConstants;
import com.scm.helpers.Helper;
import com.scm.helpers.ResourceNotFoundException;
import com.scm.repositories.UserRepo;
import com.scm.services.EmailService;
import com.scm.services.UserService;

@Service
public class UserServiceImpl implements UserService
{
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    private org.slf4j.Logger logger=LoggerFactory.getLogger(this.getClass());

    @Override
    public User saveUser(User user) 
{
    // 1️⃣ Generate User ID
    String userId = UUID.randomUUID().toString();
    user.setUserId(userId);

    // 2️⃣ Encode password
    user.setPassword(passwordEncoder.encode(user.getPassword()));

    // 3️⃣ Set default role
    user.setRoleList(List.of(AppConstants.ROLE_USER));
    logger.info(user.getProvider().toString());

    // 4️⃣ Generate email verification token
    String emailToken = UUID.randomUUID().toString();
    user.setEmailToken(emailToken);
    user.setEmailVerified(false);
    user.setEnabled(false);

    // 5️⃣ Save user with token
    User savedUser = userRepo.save(user);

    // 6️⃣ Generate email verification link
    String emailLink = Helper.getLinkForEmailVerification(emailToken);

    // 7️⃣ Send verification email
    emailService.sendEmail(
        savedUser.getEmail(),
        "Verify Account : Smart Contact Manager",
        "Hi there,\r\n" + //
                        "\r\n" + //
                        "Thank you for registering with Smart Contact Manager! 🌟  \r\n" + //
                        "Before you start organizing your contacts, please verify your email address.\r\n" + //
                        "\r\n" + //
                        "Click the link below to verify your account:" + emailLink +"\n\nIf you didn’t create this account, you can safely ignore this email.\r\n" + //
                                                        "\r\n" + //
                                                        "Warm regards,  \r\n" + //
                                                        "Prashant Arya  \r\n" + //
                                                        "Developer, Smart Contact Manager"
    );

    return savedUser;
}


    @Override
    public Optional<User> getUserById(String id) 
    {
        return userRepo.findById(id);
    }

    @Override
    public Optional<User> updateUser(User user) {
    
        User user2=userRepo.findById(user.getUserId()).orElseThrow(()->new ResourceNotFoundException("User not found"));
        //update karenge user2 from user
        user2.setName(user.getName());
        user2.setEmail(user.getEmail());
        user2.setPassword(user.getPassword());
        user2.setAbout(user.getAbout());
        user2.setPhoneNumber(user.getPhoneNumber());
        user2.setProfilePic(user.getProfilePic());
        user2.setEnabled(user.isEnabled());
        user2.setEmailVerified(user.isEmailVerified());
        user2.setPhoneVerified(user.isPhoneVerified());
        user2.setProvider(user.getProvider());
        user2.setProviderUserId(user.getProviderUserId());

        User save=userRepo.save(user2);
        return Optional.ofNullable(save);
    
    
    }

    @Override
    public void deleteUser(String id) 
    {
        User user2=userRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found"));
        userRepo.delete(user2);
    }

    @Override
    public boolean isUserExist(String userId) 
    {
        User user2=userRepo.findById(userId).orElse(null);
        return user2!=null ? true : false;
    }

    @Override
    public boolean isUserExistByEmail(String email) 
    {
        //We will create Userdefine Query findByEmailId
        User user=userRepo.findByEmail(email).orElse(null);
        return user!=null ? true:false;
    }

    @Override
    public List<User> getAllUsers() 
    {
       return userRepo.findAll();
    }

    @Override
    public User getUserByEmail(String email) 
    {
        // return userRepo.findByEmail(email)
        // .orElse(null); // don’t throw error here

        return userRepo.findByEmail(email).orElse(null);
    }

}
