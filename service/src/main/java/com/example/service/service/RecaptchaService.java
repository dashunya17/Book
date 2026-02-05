package com.example.service.service;

import com.example.service.config.RecaptchaConfig;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;


@Service
public class RecaptchaService {
private static final Logger logger = LoggerFactory.getLogger(RecaptchaService.class);
private final RecaptchaConfig recaptchaConfig;
private final WebClient webClient;

@Autowired
    public RecaptchaService(RecaptchaConfig recaptchaConfig){
    this.recaptchaConfig = recaptchaConfig;
    this.webClient = WebClient.builder().baseUrl("https://www.google.com").build();
}
public static class RecaptchaResponse{
    private boolean success;
    private String challengeTs;
    private String hostname;
    private double score;
    private String action;

    @JsonProperty("error-codes")
    private String [] errorCodes;

    public boolean isSuccess(){
        return success;
    }
    public void setSuccess(boolean success){
        this.success = success;
    }
    public String getChallengeTs(){
        return challengeTs;
    }
    public void setChallengeTs(String challengeTs){
        this.challengeTs = challengeTs;
    }
    public String getHostname(){
        return hostname;
    }
    public void setHostname(String hostname){
        this.hostname = hostname;
    }
    public double getScore(){
        return score;
    }
    public void setScore(double score){
        this.score = score;
    }
    public String getAction(){
        return action;
    }
    public void setAction(String action){
        this.action =action;
    }
    public String [] getErrorCodes(){
        return errorCodes;
    }
    public void setErrorCodes(String [] errorCodes){
        this.errorCodes =errorCodes;
    }
}
public boolean verifyRecaptcha(String recaptchaToken, String remoteIp){
    if(!recaptchaConfig.isEnabled()){
        logger.warn("reCAPTCHA отключена");
        return true;
    }
    if(recaptchaToken == null ||recaptchaToken.isEmpty()){
        logger.error("CAPTCHA пустая");
        return false;
    }
    try{
        MultiValueMap<String, String > formData = new LinkedMultiValueMap<>();
        formData.add("secret", recaptchaConfig.getSecretKey());
        formData.add("response", recaptchaToken);

        if(remoteIp != null && !remoteIp.isEmpty()){
            formData.add("remoteip", remoteIp);
        }
        RecaptchaResponse response = webClient.post()
                .uri("/recaptcha/api/siteverify")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(formData))
                .retrieve()
                .bodyToMono(RecaptchaResponse.class)
                .timeout(Duration.ofSeconds(5))
                .onErrorResume(e -> {logger.error("Ошибка при запросе к Google reCAPTCHA API: {}", e.getMessage());
                return Mono.just(createErrorResponse());
                })
                .block();
        if(response == null){
            logger.error("Пустой ответ от Google reCAPTCHA API");
            return false;
        }
        if (!response.isSuccess()) {
            String errors = response.getErrorCodes() != null ?
                    String.join(", ", response.getErrorCodes()) : "Неизвестная ошибка";
            logger.error("reCAPTCHA проверка не пройдена: {}", errors);
            return false;
        }

        logger.info("reCAPTCHA успешно проверена для хоста: {}", response.getHostname());
        return true;

    } catch (Exception e) {
        logger.error("Исключение при проверке reCAPTCHA: {}", e.getMessage());
        return false;
    }

}
    private RecaptchaResponse createErrorResponse() {
        RecaptchaResponse response = new RecaptchaResponse();
        response.setSuccess(false);
        response.setErrorCodes(new String[]{"connection-failed"});
        return response;
    }
    public boolean verifyRecaptcha(String recaptchaToken) {
        return verifyRecaptcha(recaptchaToken, null);
    }
    public String getSiteKey() {
        return recaptchaConfig.getSiteKey();
    }
    public boolean isConfigured() {
        return recaptchaConfig.getSiteKey() != null &&
                recaptchaConfig.getSecretKey() != null &&
                !recaptchaConfig.getSiteKey().isEmpty() &&
                !recaptchaConfig.getSecretKey().isEmpty();
    }
}
