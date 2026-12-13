package com.dropmarketcol.clientes.service;

import com.dropmarketcol.clientes.dto.ClienteRequest;
import com.dropmarketcol.clientes.dto.ClienteResponse;
import com.dropmarketcol.clientes.entity.Cliente;
import com.dropmarketcol.clientes.repository.ClienteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // Registrar cliente
    public ClienteResponse crear(ClienteRequest request) {

        validarNombre(request.getNombre());

        Cliente cliente = new Cliente();
        cliente.setNombre(request.getNombre().trim());
        cliente.setCorreo(request.getCorreo());
        cliente.setTelefono(request.getTelefono());
        cliente.setDireccion(request.getDireccion());
        cliente.setCiudad(request.getCiudad());

        Cliente guardado = clienteRepository.save(cliente);

        return convertirRespuesta(guardado);
    }

    // Listar todos los clientes
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarTodos() {

        return clienteRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // Buscar cliente por ID
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado con ID: " + id));

        return convertirRespuesta(cliente);
    }

    // Actualizar cliente
    public ClienteResponse actualizar(Long id, ClienteRequest request) {

        validarNombre(request.getNombre());

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado con ID: " + id));

        cliente.setNombre(request.getNombre().trim());
        cliente.setCorreo(request.getCorreo());
        cliente.setTelefono(request.getTelefono());
        cliente.setDireccion(request.getDireccion());
        cliente.setCiudad(request.getCiudad());

        Cliente actualizado = clienteRepository.save(cliente);

        return convertirRespuesta(actualizado);
    }

    // Eliminar cliente
    public void eliminar(Long id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado con ID: " + id));

        clienteRepository.delete(cliente);
    }

    // Validar nombre
    private void validarNombre(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio");
        }

        if (nombre.trim().length() > 120) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 120 caracteres");
        }
    }

    // Convertir entidad a DTO
    private ClienteResponse convertirRespuesta(Cliente cliente) {

        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getCorreo(),
                cliente.getTelefono(),
                cliente.getDireccion(),
                cliente.getCiudad(),
                cliente.getFechaCreacion()
        );
    }
}