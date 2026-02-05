package com.example.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationRequest {
    @NotBlank(message = "Имя пользователя обязательно")
    @Size(min = 3, max = 30, message = "Имя пользователя должно быть от 3 до 30 символов")
    private String username;
    @NotBlank(message = "Email обязателен")
    @Email(message = "Email введен не правильно ")
    private String email;
    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен содержать больше 6 символов")
    private String password;
    @NotBlank(message = "Необходимо ввести капчу")
    private String captchaToken;
    public RegistrationRequest(){}
    public RegistrationRequest(String username, String email,String password, String captchaToken){
        this.username=username;
        this.email=email;
        this.password = password;
        this.captchaToken = captchaToken;
    }

    public String getUsername(){
        return username;
    }
    public void setUsername(String username){
        this.username =username;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public String getPassword(){
        return password;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public String getCaptchaToken(){
        return captchaToken;
    }
    public void setCaptchaToken(String captchaToken){
        this.captchaToken=captchaToken;
    }
}
