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

import static com.example.croplog.crop.entity.CropType.BASIL;
import static com.example.croplog.crop.entity.CropType.LETTUCE;
import static com.example.croplog.crop.entity.CropType.PAPRIKA;
import static com.example.croplog.crop.entity.CropType.STRAWBERRY;
import static com.example.croplog.crop.entity.CropType.TOMATO;
import static com.example.croplog.crop.entity.GrowthStatus.DISCARDED;
import static com.example.croplog.crop.entity.GrowthStatus.GROWING;
import static com.example.croplog.crop.entity.GrowthStatus.HARVESTED;

/**
 * 실행하자마자 화면을 확인할 수 있도록 예시 데이터를 넣는다 (테스트 실행 시에는 제외).
 * 날짜는 오늘을 기준으로 계산해서, 언제 실행해도 D-day가 자연스럽게 보이게 했다.
 */
@Configuration
@Profile("!test")
public class CropLogDataInitializer {

    @Bean
    CommandLineRunner seedCropLogs(CropLogRepository repository) {
        return args -> {
            // A동 - 잎채소·딸기
            save(repository, LETTUCE, "A-1", -25, 5, 21.5, 70, GROWING, "잎 색 양호, 수확 임박");
            save(repository, STRAWBERRY, "A-2", -60, 20, 26.0, 68, GROWING, "온도 높음 - 환기 필요");
            save(repository, STRAWBERRY, "A-3", -55, 25, 20.5, 70, GROWING, "꽃 수정 확인, 착과 시작");
            save(repository, LETTUCE, "A-4", -18, 12, 18.0, 72, GROWING, "2차 파종분, 생육 균일");
            save(repository, LETTUCE, "A-5", -40, -8, 17.5, 68, HARVESTED, "1차 수확 3.4kg");
            save(repository, BASIL, "A-6", -15, 30, 24.0, 45, GROWING, "습도 낮음 - 잎 끝 마름, 관수 늘리기");

            // B동 - 열매채소
            save(repository, TOMATO, "B-1", -40, 35, 24.0, 72, GROWING, "곁순 제거 완료");
            save(repository, TOMATO, "B-2", -45, 30, 29.5, 78, GROWING, "고온 - 차광막 설치 검토");
            save(repository, TOMATO, "B-4", -90, -10, 23.0, 70, HARVESTED, "총 수확 12kg, 당도 양호");
            save(repository, BASIL, "B-3", -50, -3, 23.0, 60, HARVESTED, "1차 수확 1.2kg");
            save(repository, BASIL, "B-5", -10, 40, 22.5, 62, GROWING, "발아율 90%");

            // C동 - 파프리카
            save(repository, PAPRIKA, "C-1", -35, 45, 23.5, 75, GROWING, "1번 화방 착과");
            save(repository, PAPRIKA, "C-2", -30, 50, 18.5, 90, GROWING, "습도 과다 - 곰팡이 주의");
            save(repository, PAPRIKA, "C-3", -70, 2, 24.5, 78, GROWING, "착색 80%, 수확 준비");
            save(repository, LETTUCE, "C-5", -20, 10, 19.0, 75, DISCARDED, "뿌리 썩음으로 폐기");
            save(repository, STRAWBERRY, "C-6", -65, -1, 21.0, 66, GROWING, "수확 예정일 지남 - 확인 필요");
            save(repository, PAPRIKA, "C-7", -28, 40, 13.0, 70, DISCARDED, "야간 저온 피해로 폐기");
        };
    }

    /**
     * @param plantedOffset 오늘 기준 심은 날 (음수 = 며칠 전)
     * @param harvestOffset 오늘 기준 수확 예정일 (양수 = 며칠 뒤)
     */
    private static void save(CropLogRepository repository, CropType crop, String bed,
                             int plantedOffset, int harvestOffset, double temp, int humidity,
                             GrowthStatus status, String memo) {
        LocalDate today = LocalDate.now();
        repository.save(new CropLog(crop, bed, today.plusDays(plantedOffset), today.plusDays(harvestOffset),
                temp, humidity, status, memo));
    }
}
