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

import com.udipsai.ms_citas.service.dto.AreaDTO;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AreaService {
    private final RestTemplate restTemplate;
    private static final Logger logger = LoggerFactory.getLogger(AreaService.class);

    @Autowired
    public AreaService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AreaDTO obtenerArea(Long idArea, HttpServletRequest request) {
        String url = "http://ms-usuarios:8081/api/areas/id/" + idArea;

        String authorizationHeader = request.getHeader("Authorization");
        HttpHeaders headers = new HttpHeaders();
        if (authorizationHeader != null && !authorizationHeader.isEmpty()) {
            headers.set("Authorization", authorizationHeader);
        }

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<AreaDTO> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, AreaDTO.class);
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
