package com.sitra.sitra.service;

import com.sitra.sitra.repository.ChoferRepository;
import org.springframework.stereotype.Service;

@Service
public class ChoferService {
    private ChoferRepository choferRepository;

    public ChoferService(ChoferRepository choferRepository) {
        this.choferRepository = choferRepository;
    }

}
