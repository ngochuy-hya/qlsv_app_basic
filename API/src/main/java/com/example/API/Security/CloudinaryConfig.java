package com.example.API.Security;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {
    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dn4l1otfz",
                "api_key", "473799745296454",
                "api_secret", "PlNyuFd5Dk0qn53vCcFdW7nqyo0",
                "secure", true
        ));
    }
}
