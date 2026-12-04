package com.example.croplog.common.error;

import com.example.croplog.crop.controller.CropLogController;
import com.example.croplog.crop.service.CropLogNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** 화면용 오류 처리 - 없는 일지나 잘못된 주소는 친절한 404 화면으로 안내 */
@ControllerAdvice(assignableTypes = CropLogController.class)
public class ViewExceptionHandler {

    @ExceptionHandler(CropLogNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(CropLogNotFoundException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "error/404";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleBadPath(Model model) {
        model.addAttribute("message", "잘못된 주소입니다.");
        return "error/404";
    }
}
