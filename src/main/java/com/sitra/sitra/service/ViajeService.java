package com.sitra.sitra.service;

import com.sitra.sitra.repository.ViajeRepository;
import org.springframework.stereotype.Service;

@Service
public class ViajeService {
    private ViajeRepository viajeRepository;

    public ViajeService(ViajeRepository viajeRepository) {
        this.viajeRepository = viajeRepository;
    }

}