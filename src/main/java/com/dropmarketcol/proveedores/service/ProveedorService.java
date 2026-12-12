package com.dropmarketcol.proveedores.service;

import com.dropmarketcol.proveedores.dto.ProveedorRequest;
import com.dropmarketcol.proveedores.dto.ProveedorResponse;
import com.dropmarketcol.proveedores.entity.Proveedor;
import com.dropmarketcol.proveedores.repository.ProveedorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProveedorService {

    private final ProveedorRepository repository;

    public ProveedorService(ProveedorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponse> listar() {
        return repository.findByEstadoTrue()
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProveedorResponse buscarPorId(Long id) {
        return convertir(obtener(id));
    }

    public ProveedorResponse crear(ProveedorRequest request) {

        if (repository.existsByNit(request.nit())) {
            throw new IllegalArgumentException(
                    "Ya existe un proveedor con ese NIT"
            );
        }

        Proveedor proveedor = new Proveedor();
        asignarDatos(proveedor, request);

        return convertir(repository.save(proveedor));
    }

    public ProveedorResponse actualizar(Long id, ProveedorRequest request) {

        Proveedor proveedor = obtener(id);

        repository.findByNit(request.nit())
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException(
                            "El NIT pertenece a otro proveedor"
                    );
                });

        asignarDatos(proveedor, request);

        return convertir(repository.save(proveedor));
    }

    public void desactivar(Long id) {
        Proveedor proveedor = obtener(id);
        proveedor.setEstado(false);
        repository.save(proveedor);
    }

    private Proveedor obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Proveedor no encontrado: " + id
                ));
    }

    private void asignarDatos(
            Proveedor proveedor,
            ProveedorRequest request
    ) {
        proveedor.setRazonSocial(request.razonSocial());
        proveedor.setNit(request.nit());
        proveedor.setContacto(request.contacto());
        proveedor.setCorreo(request.correo());
        proveedor.setTelefono(request.telefono());
        proveedor.setDireccion(request.direccion());
        proveedor.setCiudad(request.ciudad());

        proveedor.setEstado(
                request.estado() == null ? true : request.estado()
        );
    }

    private ProveedorResponse convertir(Proveedor proveedor) {
        return new ProveedorResponse(
                proveedor.getId(),
                proveedor.getRazonSocial(),
                proveedor.getNit(),
                proveedor.getContacto(),
                proveedor.getCorreo(),
                proveedor.getTelefono(),
                proveedor.getDireccion(),
                proveedor.getCiudad(),
                proveedor.getEstado()
        );
    }
}
