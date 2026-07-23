package com.sitra.sitra.service;

import com.sitra.sitra.repository.CamionRepository;
import org.springframework.stereotype.Service;

@Service
public class CamionService {
    private CamionRepository camionRepository;

    public CamionService(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }
}
