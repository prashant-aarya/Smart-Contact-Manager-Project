package com.scm.services.impl;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.scm.helpers.AppConstants;
import com.scm.services.ImageService;

@Service
public class ImageServiceImpl implements ImageService
{
    private Cloudinary cloudinary;

    public ImageServiceImpl(Cloudinary cloudinary) {     //Autowired ke place pr
        this.cloudinary = cloudinary;
    }

    //hmko cloudinary ka use kr ke contactImage ko upload krna hai server pr............................
    @Override
    public String uploadImage(MultipartFile contactImage,String filename) 
    {
        //Code likhna hai jo image ko uplaod kr raha ho server pr
        try 
        {
            byte[] data=new byte[contactImage.getInputStream().available()];
            //humare contactImage mai jo input stream hai usmai jitne bytes available hai utne byte ki array bn jayegi
            //But abhi ye blank array bni hai
            //ab esmai data dalege
            contactImage.getInputStream().read(data);   //data ke andr data aa jayega
            cloudinary.uploader().upload(data,ObjectUtils.asMap("public_id",filename));
             return this.getUrlFromPublicId(filename);

        } catch (IOException e) {
           
            e.printStackTrace();
            return null;
        }  

        //and return kr raha hoga : url

       
    }

    @Override
    public String getUrlFromPublicId(String publicId) {
        return cloudinary
        .url()
        .transformation(new Transformation<>()
        .width(AppConstants.CONTACT_IMAGE_WIDTH)
        .height(AppConstants.CONTACT_IMAGE_HEIGHT)
        .crop(AppConstants.CONTACT_IMAGE_CROP))
        .generate(publicId);
    }

    

}
