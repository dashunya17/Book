package com.example.service.service;

import com.example.service.entity.User;
import com.example.service.entity.VerificationToken;
import com.example.service.repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
@Service
public class VerificationTokenService {
    @Autowired
    private VerificationTokenRepository tokenRepository;

    public VerificationToken createVerificationToken(User user, String token ){
        VerificationToken verificationToken = new VerificationToken(token, user);
        return tokenRepository.save(verificationToken);
    }
    public VerificationToken getVerificationToken(String token){
        return tokenRepository.findByToken(token);
    }
    public VerificationToken getVerificationToken(User user ){
        return tokenRepository.findByUser(user);
    }
    public void deleteToken(VerificationToken token){
        tokenRepository.delete(token);
    }
    public boolean isTokenExpired(VerificationToken token){
        Calendar cal = Calendar.getInstance();
        return token.getExpiryDate().before(cal.getTime());
    }
}
