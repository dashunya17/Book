package com.example.service.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.Collections;

@Entity
@Table(name = "users")
public class User  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userName;
    private String email;
    private String password;
    private String roles = "USER";
    @Column(name = "enabled")
    private Boolean enabled = false;


    public User(){
        super();
    }

    public User(String userName, String email, String password, String roles){
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.roles = roles;
        this.enabled = false;
    }

    @Override
    public String toString(){
        return String.format(
                "Id = " + id + ", Имя пользователя = "+ userName +", Эл.почта = " +email+", Пароль = "+ password+", Роль = "+roles
        );
    }


    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public String getUserName(){
        return userName;
    }
    public void setUserName(String userName){
        this.userName =userName;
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
    public String getRoles(){
        return roles;
    }
    public void setRoles(String roles){
        this.roles = roles;
    }
    public boolean isEnabled(){
        return enabled != null ? enabled : false;
    }
    public void  setEnabled(Boolean enabled){
        this.enabled=enabled;
    }
}
