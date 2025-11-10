package com.udipsai.ms_citas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.udipsai.ms_citas.service.dto.ProfesionalDTO;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ProfesionalService {

    private final RestTemplate restTemplate;

    private static final Logger logger = LoggerFactory.getLogger(ProfesionalService.class);

    @Autowired
    public ProfesionalService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ProfesionalDTO obtenerProfesionalPorId(Long id, HttpServletRequest request) {
        String url = "http://ms-usuarios:8081/api/profesionales/id/" + id;

        String authorizationHeader = request.getHeader("Authorization");
        HttpHeaders headers = new HttpHeaders();
        if (authorizationHeader != null && !authorizationHeader.isEmpty()) {
            headers.set("Authorization", authorizationHeader);
        }

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ProfesionalDTO> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, ProfesionalDTO.class);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            logger.error("HttpClientErrorException: {}", e.getMessage());
            return null;
        } catch (HttpServerErrorException e) {
            logger.error("HttpServerErrorException: {}", e.getMessage());
            return null;
        } catch (RestClientException e) {
            logger.error("RestClientException: {}", e.getMessage());
            return null;
        }
    }
}
