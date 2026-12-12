package com.dropmarketcol.sedes.service;

import com.dropmarketcol.sedes.dto.SedeRequest;
import com.dropmarketcol.sedes.dto.SedeResponse;
import com.dropmarketcol.sedes.entity.Sede;
import com.dropmarketcol.sedes.repository.SedeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SedeService {

    private final SedeRepository sedeRepository;

    public SedeService(SedeRepository sedeRepository) {
        this.sedeRepository = sedeRepository;
    }

    @Transactional(readOnly = true)
    public List<SedeResponse> listar() {
        return sedeRepository.findAll()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public SedeResponse buscarPorId(Long id) {
        return convertir(obtenerSede(id));
    }

    public SedeResponse crear(SedeRequest request) {
        Sede sede = new Sede();

        sede.setNombre(request.getNombre());
        sede.setCiudad(request.getCiudad());
        sede.setDireccion(request.getDireccion());
        sede.setTelefono(request.getTelefono());
        sede.setEstado(request.getEstado() != null
                ? request.getEstado() : true);

        return convertir(sedeRepository.save(sede));
    }

    public SedeResponse actualizar(Long id, SedeRequest request) {
        Sede sede = obtenerSede(id);

        sede.setNombre(request.getNombre());
        sede.setCiudad(request.getCiudad());
        sede.setDireccion(request.getDireccion());
        sede.setTelefono(request.getTelefono());

        if (request.getEstado() != null) {
            sede.setEstado(request.getEstado());
        }

        return convertir(sedeRepository.save(sede));
    }

    public void desactivar(Long id) {
        Sede sede = obtenerSede(id);
        sede.setEstado(false);
        sedeRepository.save(sede);
    }

    private Sede obtenerSede(Long id) {
        return sedeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La sede no existe."
                        ));
    }

    private SedeResponse convertir(Sede sede) {
        return new SedeResponse(
                sede.getId(),
                sede.getNombre(),
                sede.getCiudad(),
                sede.getDireccion(),
                sede.getTelefono(),
                sede.getEstado()
        );
    }
}