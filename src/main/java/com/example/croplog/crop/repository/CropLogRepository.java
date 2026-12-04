package com.example.croplog.crop.repository;

import com.example.croplog.crop.entity.CropLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CropLogRepository extends JpaRepository<CropLog, Long> {
}
