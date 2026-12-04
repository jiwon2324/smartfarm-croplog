package com.example.croplog;

import com.example.croplog.crop.entity.CropLog;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import com.example.croplog.crop.repository.CropLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** 화면(MVC) 흐름과 REST API를 실제 요청처럼 보내 확인하는 통합 테스트 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CropLogControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    CropLogRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void 정상_등록은_저장_후_상세화면으로_이동() throws Exception {
        mockMvc.perform(post("/logs")
                        .param("cropType", "LETTUCE")
                        .param("bedCode", "a-1")
                        .param("plantedDate", LocalDate.now().minusDays(5).toString())
                        .param("expectedHarvestDate", LocalDate.now().plusDays(25).toString())
                        .param("temperature", "21.5")
                        .param("humidity", "70")
                        .param("status", "GROWING"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/logs/*"));

        assertThat(repository.findAll()).hasSize(1);
        assertThat(repository.findAll().get(0).getBedCode()).isEqualTo("A-1");
    }

    @Test
    void 잘못된_입력은_저장하지_않고_폼으로_돌아가_오류표시() throws Exception {
        mockMvc.perform(post("/logs")
                        .param("cropType", "")
                        .param("bedCode", "1번")
                        .param("plantedDate", LocalDate.now().toString())
                        .param("expectedHarvestDate", LocalDate.now().minusDays(1).toString())
                        .param("temperature", "99")
                        .param("humidity", "-5")
                        .param("status", "GROWING"))
                .andExpect(status().isOk())
                .andExpect(view().name("logs/form"))
                .andExpect(model().attributeHasFieldErrors("form",
                        "cropType", "bedCode", "expectedHarvestDate", "temperature", "humidity"))
                .andExpect(content().string(containsString("온도는 50℃ 이하여야 합니다.")))
                .andExpect(content().string(containsString("수확 예정일은 심은 날보다 뒤여야 합니다.")));

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void 숫자칸에_문자를_넣어도_500이_아닌_검증오류() throws Exception {
        mockMvc.perform(post("/logs")
                        .param("cropType", "BASIL")
                        .param("bedCode", "B-2")
                        .param("plantedDate", LocalDate.now().toString())
                        .param("expectedHarvestDate", LocalDate.now().plusDays(30).toString())
                        .param("temperature", "덥다")
                        .param("humidity", "70")
                        .param("status", "GROWING"))
                .andExpect(status().isOk())
                .andExpect(view().name("logs/form"))
                .andExpect(model().attributeHasFieldErrors("form", "temperature"));
    }

    @Test
    void 여러_단어_검색은_하나라도_맞으면_보여준다() throws Exception {
        LocalDate today = LocalDate.now();
        repository.save(new CropLog(CropType.LETTUCE, "A-1", today.minusDays(5), today.plusDays(5),
                20, 70, GrowthStatus.GROWING, "잎 색 양호"));
        repository.save(new CropLog(CropType.STRAWBERRY, "B-2", today.minusDays(5), today.plusDays(5),
                26, 68, GrowthStatus.GROWING, "환기 필요"));
        repository.save(new CropLog(CropType.TOMATO, "C-3", today.minusDays(5), today.plusDays(5),
                24, 72, GrowthStatus.GROWING, "곁순 제거"));

        mockMvc.perform(get("/logs").param("keyword", "a-1 환기"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("logs", hasSize(2)));
    }

    @Test
    void 없는_일지는_404_화면() throws Exception {
        mockMvc.perform(get("/logs/999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void API_잘못된_요청은_400_JSON() throws Exception {
        mockMvc.perform(post("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cropType":"TOMATO","bedCode":"","plantedDate":"2026-01-01",
                                 "expectedHarvestDate":"2026-03-01","temperature":25,"humidity":120,"status":"GROWING"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.message", containsString("humidity")));
    }

    @Test
    void API_없는_일지는_404_JSON() throws Exception {
        mockMvc.perform(get("/api/logs/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
