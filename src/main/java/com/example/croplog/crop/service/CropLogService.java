package com.example.croplog.crop.service;

import com.example.croplog.crop.dto.CropLogForm;
import com.example.croplog.crop.dto.CropLogStats;
import com.example.croplog.crop.entity.CropLog;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import com.example.croplog.crop.repository.CropLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 재배 일지 업무 로직.
 * Controller는 화면 흐름만 담당하고, 저장·조회·필터·통계는 이곳에서 처리한다.
 */
@Service
@Transactional(readOnly = true)
public class CropLogService {

    private final CropLogRepository repository;

    public CropLogService(CropLogRepository repository) {
        this.repository = repository;
    }

    /**
     * 조건에 맞는 일지 목록.
     *
     * @param crop    작물 필터 (null 이면 전체)
     * @param status  생육 상태 필터 (null 이면 전체)
     * @param keyword 구역·메모 검색어. 띄어쓰기나 쉼표로 여러 단어를 넣으면
     *                그중 하나라도 들어 있는 일지를 찾는다 (예: "A-1 환기")
     * @param sort    harvest(수확 임박순) / planted(최근 심은 순) / temp(온도 높은 순)
     */
    public List<CropLog> search(CropType crop, GrowthStatus status, String keyword, String sort) {
        List<String> words = keyword == null ? List.of()
                : Arrays.stream(keyword.toLowerCase().split("[\\s,]+"))
                        .filter(word -> !word.isBlank())
                        .toList();
        return repository.findAll().stream()
                .filter(log -> crop == null || log.getCropType() == crop)
                .filter(log -> status == null || log.getStatus() == status)
                .filter(log -> words.isEmpty() || words.stream().anyMatch(word -> matches(log, word)))
                .sorted(comparator(sort))
                .toList();
    }

    /** 구역 코드나 메모에 검색 단어가 들어 있는가? */
    private boolean matches(CropLog log, String word) {
        return log.getBedCode().toLowerCase().contains(word)
                || (log.getMemo() != null && log.getMemo().toLowerCase().contains(word));
    }

    private Comparator<CropLog> comparator(String sort) {
        if ("planted".equals(sort)) {
            return Comparator.comparing(CropLog::getPlantedDate).reversed();
        }
        if ("temp".equals(sort)) {
            return Comparator.comparingDouble(CropLog::getTemperature).reversed();
        }
        return Comparator.comparing(CropLog::getExpectedHarvestDate); // 기본: 수확 임박순
    }

    /** 목록에 보이는 기록으로 요약 통계를 계산한다 */
    public CropLogStats stats(List<CropLog> logs) {
        return new CropLogStats(
                logs.size(),
                logs.stream().filter(log -> log.getStatus() == GrowthStatus.GROWING).count(),
                logs.stream().filter(log -> log.getStatus() == GrowthStatus.HARVESTED).count(),
                logs.stream().mapToDouble(CropLog::getTemperature).average().orElse(0),
                logs.stream().mapToInt(CropLog::getHumidity).average().orElse(0),
                logs.stream().filter(log -> !log.isEnvironmentOk()).count());
    }

    public CropLog findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CropLogNotFoundException(id));
    }

    @Transactional
    public CropLog create(CropLogForm form) {
        CropLog log = new CropLog(form.getCropType(), form.getBedCode(), form.getPlantedDate(),
                form.getExpectedHarvestDate(), form.getTemperature(), form.getHumidity(),
                form.getStatus(), blankToNull(form.getMemo()));
        return repository.save(log);
    }

    @Transactional
    public CropLog update(Long id, CropLogForm form) {
        CropLog log = findById(id);
        log.update(form.getCropType(), form.getBedCode(), form.getPlantedDate(),
                form.getExpectedHarvestDate(), form.getTemperature(), form.getHumidity(),
                form.getStatus(), blankToNull(form.getMemo()));
        return log; // 변경 감지(dirty checking)로 자동 저장
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
