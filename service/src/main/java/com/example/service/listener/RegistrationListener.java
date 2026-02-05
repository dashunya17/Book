package com.example.service.listener;

import com.example.service.dto.OnRegistrationCompleteEvent;
import com.example.service.entity.User;
import com.example.service.service.VerificationTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.MessageSource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RegistrationListener implements ApplicationListener <OnRegistrationCompleteEvent> {
    @Autowired
    private VerificationTokenService tokenService;

    @Autowired
    private MessageSource messages;

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void onApplicationEvent(OnRegistrationCompleteEvent event){

        this.confirmRegistration(event);
    }
    private void confirmRegistration(OnRegistrationCompleteEvent event){
        User user = event.getUser();
        String token = UUID.randomUUID().toString();
        tokenService.createVerificationToken(user, token);

        String recipientAddress = user.getEmail();
        String subject = "Подтверждение регистрации";
        String confirmationUrl = event.getAppUrl() + "/confirm?token=" + token;
        String message = "Для завершения регистрации перейдите по ссылке: ";

        SimpleMailMessage email = new SimpleMailMessage();
        email.setTo(recipientAddress);
        email.setSubject(subject);
        email.setText(message + "\r\n"+ confirmationUrl);
        mailSender.send(email);
    }
}
