package com.example.croplog.crop.controller;

import com.example.croplog.crop.dto.CropLogForm;
import com.example.croplog.crop.dto.CropLogResponse;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import com.example.croplog.crop.service.CropLogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 같은 기능을 JSON으로 제공하는 REST API (20주차 Safe API 방식).
 * 화면용 Controller와 같은 DTO·같은 검증 규칙·같은 Service를 재사용한다.
 */
@RestController
@RequestMapping("/api/logs")
public class CropLogApiController {

    private final CropLogService service;

    public CropLogApiController(CropLogService service) {
        this.service = service;
    }

    @GetMapping
    public List<CropLogResponse> list(@RequestParam(required = false) CropType crop,
                                      @RequestParam(required = false) GrowthStatus status,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(defaultValue = "harvest") String sort) {
        return service.search(crop, status, keyword, sort).stream().map(CropLogResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CropLogResponse findById(@PathVariable Long id) {
        return CropLogResponse.from(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CropLogResponse create(@Valid @RequestBody CropLogForm form) {
        return CropLogResponse.from(service.create(form));
    }

    @PutMapping("/{id}")
    public CropLogResponse update(@PathVariable Long id, @Valid @RequestBody CropLogForm form) {
        return CropLogResponse.from(service.update(id, form));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
