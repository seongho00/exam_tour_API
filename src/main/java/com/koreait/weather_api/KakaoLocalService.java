package com.koreait.weather_api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class KakaoLocalService {
    @Value("${kakao.api.key}")
    private String kakaoApiKey;

    public List<Map<String, Object>> getTouristPlaces(String region) {
        String url = "https://dapi.kakao.com/v2/local/search/keyword.json?query=" + region + " 관광명소";

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + kakaoApiKey);

        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> json = mapper.readValue(response.getBody(), Map.class);

            // "documents" 배열만 뽑기
            return (List<Map<String, Object>>) json.get("documents");

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
