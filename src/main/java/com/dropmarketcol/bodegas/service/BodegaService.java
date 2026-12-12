package com.dropmarketcol.bodegas.service;

import com.dropmarketcol.bodegas.dto.BodegaRequest;
import com.dropmarketcol.bodegas.dto.BodegaResponse;
import com.dropmarketcol.bodegas.entity.Bodega;
import com.dropmarketcol.bodegas.repository.BodegaRepository;
import com.dropmarketcol.sedes.entity.Sede;
import com.dropmarketcol.sedes.repository.SedeRepository;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BodegaService {

    private final BodegaRepository bodegaRepository;
    private final SedeRepository sedeRepository;
    private final UsuarioRepository usuarioRepository;

    public BodegaService(
            BodegaRepository bodegaRepository,
            SedeRepository sedeRepository,
            UsuarioRepository usuarioRepository) {

        this.bodegaRepository = bodegaRepository;
        this.sedeRepository = sedeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<BodegaResponse> listar() {
        return bodegaRepository.findAll()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public BodegaResponse buscarPorId(Long id) {
        return convertir(obtenerBodega(id));
    }

    @Transactional(readOnly = true)
    public List<BodegaResponse> listarPorSede(Long sedeId) {
        return bodegaRepository.findBySedeId(sedeId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    public BodegaResponse crear(BodegaRequest request) {
        Bodega bodega = new Bodega();

        asignarDatos(bodega, request);

        return convertir(bodegaRepository.save(bodega));
    }

    public BodegaResponse actualizar(
            Long id, BodegaRequest request) {

        Bodega bodega = obtenerBodega(id);

        asignarDatos(bodega, request);

        return convertir(bodegaRepository.save(bodega));
    }

    public void desactivar(Long id) {
        Bodega bodega = obtenerBodega(id);
        bodega.setEstado(false);
        bodegaRepository.save(bodega);
    }

    private void asignarDatos(
            Bodega bodega, BodegaRequest request) {

        Sede sede = sedeRepository.findById(request.getSedeId())
                .filter(s -> Boolean.TRUE.equals(s.getEstado()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La sede no existe o está inactiva."
                        ));

        Usuario encargado = null;

        if (request.getEncargadoId() != null) {
            encargado = usuarioRepository
                    .findById(request.getEncargadoId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "El encargado no existe."
                            ));
        }

        bodega.setNombre(request.getNombre());
        bodega.setCiudad(request.getCiudad());
        bodega.setDireccion(request.getDireccion());
        bodega.setCapacidad(request.getCapacidad());
        bodega.setSede(sede);
        bodega.setEncargado(encargado);

        if (request.getEstado() != null) {
            bodega.setEstado(request.getEstado());
        } else if (bodega.getEstado() == null) {
            bodega.setEstado(true);
        }
    }

    private Bodega obtenerBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La bodega no existe."
                        ));
    }

    private BodegaResponse convertir(Bodega bodega) {
        return new BodegaResponse(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getCiudad(),
                bodega.getDireccion(),
                bodega.getCapacidad(),
                bodega.getEncargado() != null
                        ? bodega.getEncargado().getId() : null,
                bodega.getEncargado() != null
                        ? bodega.getEncargado().getNombre() : null,
                bodega.getSede().getId(),
                bodega.getSede().getNombre(),
                bodega.getEstado()
        );
    }
}