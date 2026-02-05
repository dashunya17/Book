package com.example.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "google.recaptcha")
public class RecaptchaConfig {
    private String siteKey;
    private String secretKey;
    private String verifyUrl ="https://www.google.com/recaptcha/api/siteverify";
    private boolean enabled = true;

    public String getSiteKey(){
        return siteKey;
    }
    public void setSiteKey(String siteKey){
        this.siteKey=siteKey;
    }
    public String getSecretKey(){
        return secretKey;
    }
    public void setSecretKey(String secretKey){
        this.secretKey = secretKey;
    }
    public String getVerifyUrl(){
        return verifyUrl;
    }
    public void setVerifyUrl(String verifyUrl){
        this.verifyUrl = verifyUrl;
    }
    public boolean isEnabled(){
        return enabled;
    }
    public void setEnabled(boolean enabled){
        this.enabled = enabled;
    }
}
