package com.example.croplog.common.error;

/** 사용자에게 보여 줄 안전한 오류 응답 (내부 SQL·스택 트레이스는 담지 않는다) */
public record ErrorResponse(int status, String code, String message) {
}
