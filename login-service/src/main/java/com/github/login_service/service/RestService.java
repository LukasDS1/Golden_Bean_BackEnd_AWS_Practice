package com.github.login_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.github.login_service.DTO.ExternalUserDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestService {

     private final RestTemplate restTemplate;

    @Value("${app.register-service.url:http://localhost:8082}")
    private String registerServiceUrl;

    public ExternalUserDTO getUser(String username) {
        return restTemplate.getForObject(
                registerServiceUrl + "/api-v1/register/{username}",
                ExternalUserDTO.class,
                username
        );
    }

}
