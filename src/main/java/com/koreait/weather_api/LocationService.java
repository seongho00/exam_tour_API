package com.koreait.weather_api;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LocationService {

    private List<Map<String, String>> locationData = new ArrayList<>();

    // 애플리케이션 시작 시 엑셀 로드
    @PostConstruct
    public void loadExcel() {
        ZipSecureFile.setMinInflateRatio(0.001);

        try {

            InputStream is = new ClassPathResource(
                    "static/기상청41_단기예보 조회서비스_오픈API활용가이드_격자_위경도(2411).xlsx"
            ).getInputStream();

            Workbook workbook = WorkbookFactory.create(is);
            Sheet sheet = workbook.getSheetAt(0);

            // 헤더 스킵하고 데이터만 읽기
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> map = new HashMap<>();
                map.put("sido", getCellValue(row.getCell(2)));   // 1단계
                map.put("sigungu", getCellValue(row.getCell(3)));
                map.put("dong", getCellValue(row.getCell(4)));
                map.put("nx", getCellValue(row.getCell(5)));  // 격자 X
                map.put("ny", getCellValue(row.getCell(6)));  // 격자 Y

                locationData.add(map);
            }


            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 도시명 → 격자 좌표 찾기
    public Optional<int[]> getGridXY(String input) {
        String[] parts = input.split(" ");
        if (parts.length < 2) return Optional.empty();

        String sido = parts[0];
        String sigungu = parts.length > 1 ? parts[1] : "";
        String dong = parts.length > 2 ? parts[2] : "";

        System.out.println(sido);
        System.out.println(sigungu);
        System.out.println(dong);
        return locationData.stream()
                .filter(loc -> loc.get("sido").equals(sido))
                .filter(loc -> sigungu.isEmpty() || loc.get("sigungu").equals(sigungu))
                .filter(loc -> dong.isEmpty() || loc.get("dong").equals(dong))
                .findFirst()
                .map(loc -> new int[]{
                        Integer.parseInt(loc.get("nx")),
                        Integer.parseInt(loc.get("ny"))
                });
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                // 날짜 같은 경우도 NUMERIC으로 오니까 구분 필요
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((int) cell.getNumericCellValue()); // 정수로 변환
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

}
