package com.example.croplog.crop.dto;

/**
 * 목록 화면 위쪽 요약 카드에 보여 줄 통계.
 *
 * @param total        전체 기록 수 (필터 적용 후)
 * @param growing      생육 중인 작물 수
 * @param harvested    수확 완료 수
 * @param avgTemp      평균 온도
 * @param avgHumidity  평균 습도
 * @param warningCount 온도·습도가 적정 범위를 벗어난 기록 수
 */
public record CropLogStats(long total, long growing, long harvested,
                           double avgTemp, double avgHumidity, long warningCount) {
}
