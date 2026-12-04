package com.example.croplog.crop.service;

public class CropLogNotFoundException extends RuntimeException {

    public CropLogNotFoundException(Long id) {
        super("재배 일지를 찾을 수 없습니다. id=" + id);
    }
}
