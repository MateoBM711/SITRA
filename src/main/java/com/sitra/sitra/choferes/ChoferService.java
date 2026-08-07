package com.sitra.sitra.choferes;

import org.springframework.stereotype.Service;

@Service
public class ChoferService {
    private ChoferRepository choferRepository;

    public ChoferService(ChoferRepository choferRepository) {
        this.choferRepository = choferRepository;
    }

}
