package com.example.croplog.crop.controller;

import com.example.croplog.crop.dto.CropLogForm;
import com.example.croplog.crop.entity.CropLog;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import com.example.croplog.crop.service.CropLogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller - 화면(View) 요청을 받아 Service를 호출하고, 결과를 Model에 담아 View로 넘긴다.
 *
 * 요청 흐름: 브라우저 → Controller(@Valid 검사) → Service → Repository → DB
 *                                    └ 실패 시 같은 입력 화면으로 되돌아가 오류 메시지 표시
 */
@Controller
public class CropLogController {

    private final CropLogService service;

    public CropLogController(CropLogService service) {
        this.service = service;
    }

    /** 모든 화면에서 쓰는 선택지 목록 */
    @ModelAttribute("cropTypes")
    public CropType[] cropTypes() {
        return CropType.values();
    }

    @ModelAttribute("statuses")
    public GrowthStatus[] statuses() {
        return GrowthStatus.values();
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/logs";
    }

    // ----------------------------------------------------
    // 목록 + 필터 + 정렬 + 통계
    // ----------------------------------------------------
    @GetMapping("/logs")
    public String list(@RequestParam(required = false) CropType crop,
                       @RequestParam(required = false) GrowthStatus status,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "harvest") String sort,
                       Model model) {
        List<CropLog> logs = service.search(crop, status, keyword, sort);
        model.addAttribute("logs", logs);
        model.addAttribute("stats", service.stats(logs));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("crop", crop);
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        return "logs/list";
    }

    // ----------------------------------------------------
    // 단건 조회
    // ----------------------------------------------------
    @GetMapping("/logs/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("log", service.findById(id));
        model.addAttribute("today", LocalDate.now());
        return "logs/detail";
    }

    // ----------------------------------------------------
    // 등록
    // ----------------------------------------------------
    @GetMapping("/logs/new")
    public String createForm(Model model) {
        CropLogForm form = new CropLogForm();
        form.setPlantedDate(LocalDate.now());
        form.setStatus(GrowthStatus.GROWING);
        model.addAttribute("form", form);
        model.addAttribute("mode", "create");
        return "logs/form";
    }

    @PostMapping("/logs")
    public String create(@Valid @ModelAttribute("form") CropLogForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            // 검증 실패: DB에 저장하지 않고, 입력값과 오류 메시지를 그대로 들고 화면으로 돌아간다
            model.addAttribute("mode", "create");
            return "logs/form";
        }
        CropLog saved = service.create(form);
        redirect.addFlashAttribute("message", "재배 일지를 등록했습니다.");
        return "redirect:/logs/" + saved.getId();   // PRG 패턴: 새로고침 시 중복 등록 방지
    }

    // ----------------------------------------------------
    // 수정
    // ----------------------------------------------------
    @GetMapping("/logs/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", CropLogForm.from(service.findById(id)));
        model.addAttribute("logId", id);
        model.addAttribute("mode", "edit");
        return "logs/form";
    }

    @PostMapping("/logs/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("form") CropLogForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            service.findById(id); // 없는 id면 404
            model.addAttribute("logId", id);
            model.addAttribute("mode", "edit");
            return "logs/form";
        }
        service.update(id, form);
        redirect.addFlashAttribute("message", "재배 일지를 수정했습니다.");
        return "redirect:/logs/" + id;
    }

    // ----------------------------------------------------
    // 삭제
    // ----------------------------------------------------
    @PostMapping("/logs/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.delete(id);
        redirect.addFlashAttribute("message", "재배 일지를 삭제했습니다.");
        return "redirect:/logs";
    }
}
