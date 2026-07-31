package com.sitra.sitra.service;

import com.sitra.sitra.model.Camion;
import com.sitra.sitra.repository.CamionRepository;
import com.sitra.sitra.service.exception.CamionValidationException;
import com.sitra.sitra.util.PatenteCamion;
import org.springframework.stereotype.Service;

@Service
public class CamionService {
    private CamionRepository camionRepository;

    public CamionService(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    public void validarUnicidad(Camion camion, Long usuarioId) {
        if (!PatenteCamion.esValida(camion.getPatente())) {
            throw new CamionValidationException("patente", "Ingresá una patente con formato AAA-123 o AA-123-AA.");
        }

        camion.setPatente(PatenteCamion.formatear(camion.getPatente()));
        boolean patenteDuplicada = camion.getId() == null
                ? camionRepository.existsByPatenteAndUsuarioId(camion.getPatente(), usuarioId)
                : camionRepository.existsByPatenteAndUsuarioIdAndIdNot(camion.getPatente(), usuarioId, camion.getId());

        if (patenteDuplicada) {
            throw new CamionValidationException("patente", "Ya existe un camión con esa patente.");
        }
    }
}
