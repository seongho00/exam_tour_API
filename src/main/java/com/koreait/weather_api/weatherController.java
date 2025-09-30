package com.koreait.weather_api;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/usr")
@Slf4j
@RequiredArgsConstructor
public class weatherController {


    private static final String API_KEY = "CtMWbR%2BmYCIwYQmPYdFuMiP4LsJ6aVV3CcbyZUXI5bGiblyS1OilOVAYopA9VxwIcRyQ7pT%2FADS7FzuMVs3uEw%3D%3D";
    private static final String BASE_URL = "http://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getVilageFcst";
    private final LocationService locationService;
    private final KakaoLocalService kakaoLocalService;

    @GetMapping("/input")
    public String input() {
        return "/input";
    }

    @GetMapping("/weather")
    @ResponseBody
    public List<Map<String, Object>> weather(@RequestParam String city) {

        int[] coords = locationService.getGridXY(city)
                .orElseThrow(() -> new IllegalArgumentException("좌표를 찾을 수 없습니다."));
        int nx = coords[0];
        int ny = coords[1];


        // ✅ 관광지 정보 호출
        List<Map<String, Object>> touristPlaces = kakaoLocalService.getTouristPlaces(city);

        System.out.println(touristPlaces);

        return touristPlaces; // JSON으로 응답됨
    }


}
