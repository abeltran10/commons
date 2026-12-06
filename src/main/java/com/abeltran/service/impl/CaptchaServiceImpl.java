package com.abeltran.service.impl;

import com.abeltran.dto.CaptchaDTO;
import com.abeltran.service.CaptchaService;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class CaptchaServiceImpl implements CaptchaService {

    @Value("${captcha.secret.key}")
    private String secretKey;

    private final OkHttpClient httpClient = new OkHttpClient();


    @Override
    public boolean isValidToken(String token) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        RequestBody formBody = new FormBody.Builder()
                .add("secret", secretKey)
                .add("response", token)
                .build();

        String verifyUrl = "https://www.google.com/recaptcha/api/siteverify";
        Request request = new Request.Builder()
                .url(verifyUrl)
                .post(formBody)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return false;
            }

            String responseString = response.body().string();
            CaptchaDTO captchaResponse = objectMapper.readValue(responseString, CaptchaDTO.class);

            return captchaResponse != null
                    && captchaResponse.isSuccess()
                    && captchaResponse.getScore() >= 0.5; //Umbral de confianza

        } catch (IOException e) {
            return false;
        }
    }
}
