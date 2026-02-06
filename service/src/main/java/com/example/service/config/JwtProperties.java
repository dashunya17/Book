package com.example.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "development-jwt-secret-key-2024-change-in-production";
    private long expiration = 86400000;
    private String issuer = "auth-service";
    public String getSecret(){
        return secret;
    }
    public void setSecret(String secret){
        this.secret = secret;
    }
    public long getExpiration(){
        return expiration;
    }
    public void setExpiration(long expiration){
        this.expiration = expiration;
    }
    public String getIssuer(){
        return issuer;
    }
    public void setIssuer(String issuer){
        this.issuer = issuer;
    }
}
