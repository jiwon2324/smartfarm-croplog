package com.example.croplog.crop.controller;

import com.example.croplog.crop.entity.CropLog;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import com.example.croplog.crop.repository.CropLogRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;

/** 실행하자마자 화면을 확인할 수 있도록 예시 데이터를 넣는다 (테스트 실행 시에는 제외) */
@Configuration
@Profile("!test")
public class CropLogDataInitializer {

    @Bean
    CommandLineRunner seedCropLogs(CropLogRepository repository) {
        LocalDate today = LocalDate.now();
        return args -> {
            repository.save(new CropLog(CropType.LETTUCE, "A-1", today.minusDays(25), today.plusDays(5),
                    21.5, 70, GrowthStatus.GROWING, "잎 색 양호, 수확 임박"));
            repository.save(new CropLog(CropType.STRAWBERRY, "A-2", today.minusDays(60), today.plusDays(20),
                    26.0, 68, GrowthStatus.GROWING, "온도 높음 - 환기 필요"));
            repository.save(new CropLog(CropType.TOMATO, "B-1", today.minusDays(40), today.plusDays(35),
                    24.0, 72, GrowthStatus.GROWING, "곁순 제거 완료"));
            repository.save(new CropLog(CropType.BASIL, "B-3", today.minusDays(50), today.minusDays(3),
                    23.0, 60, GrowthStatus.HARVESTED, "1차 수확 1.2kg"));
            repository.save(new CropLog(CropType.PAPRIKA, "C-2", today.minusDays(30), today.plusDays(50),
                    18.5, 90, GrowthStatus.GROWING, "습도 과다 - 곰팡이 주의"));
            repository.save(new CropLog(CropType.LETTUCE, "C-5", today.minusDays(20), today.plusDays(10),
                    19.0, 75, GrowthStatus.DISCARDED, "뿌리 썩음으로 폐기"));
        };
    }
}
