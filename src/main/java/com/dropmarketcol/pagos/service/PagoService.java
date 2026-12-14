package com.dropmarketcol.pagos.service;

import com.dropmarketcol.pagos.dto.PagoRequest;
import com.dropmarketcol.pagos.dto.PagoResponse;
import com.dropmarketcol.pagos.entity.Pago;
import com.dropmarketcol.pagos.repository.PagoRepository;
import com.dropmarketcol.pedidos.entity.Pedido;
import com.dropmarketcol.pedidos.repository.PedidoRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PagoService {

    private final PagoRepository pagoRepository;
    private final PedidoRepository pedidoRepository;

    public PagoService(
            PagoRepository pagoRepository,
            PedidoRepository pedidoRepository) {
        this.pagoRepository = pagoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // REGISTRAR PAGO
    public PagoResponse registrar(PagoRequest request) {

        Pedido pedido = pedidoRepository.findById(request.getPedidoId())
                .orElseThrow(() ->
                        new EntityNotFoundException("El pedido no existe"));

        if ("CANCELADO".equals(pedido.getEstado().name())) {
            throw new IllegalArgumentException(
                    "No se pueden registrar pagos para pedidos cancelados");
        }

        validarMetodoPago(request.getMetodoPago());

        if (request.getValor() == null ||
                request.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El valor del pago debe ser mayor que cero");
        }

        BigDecimal pagosRegistrados = pagoRepository
                .findByPedidoId(pedido.getId())
                .stream()
                .filter(p -> !p.getEstado().equals("RECHAZADO")
                        && !p.getEstado().equals("REEMBOLSADO"))
                .map(Pago::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal nuevoTotal = pagosRegistrados.add(request.getValor());

        if (nuevoTotal.compareTo(pedido.getTotal()) > 0) {
            throw new IllegalArgumentException(
                    "El valor de los pagos supera el total del pedido");
        }

        Pago pago = new Pago();
        pago.setPedido(pedido);
        pago.setMetodoPago(request.getMetodoPago());
        pago.setValor(request.getValor());
        pago.setEstado("PENDIENTE");
        pago.setReferenciaTransaccion(request.getReferenciaTransaccion());
        pago.setObservacion(request.getObservacion());

        return convertir(pagoRepository.save(pago));
    }

    // CONSULTAR TODOS LOS PAGOS
    @Transactional(readOnly = true)
    public List<PagoResponse> listarTodos() {
        return pagoRepository.findAllByOrderByFechaPagoDesc()
                .stream()
                .map(this::convertir)
                .toList();
    }

    // CONSULTAR PAGO POR ID
    @Transactional(readOnly = true)
    public PagoResponse buscarPorId(Long id) {
        Pago pago = obtenerPago(id);
        return convertir(pago);
    }

    // CONSULTAR PAGOS POR PEDIDO
    @Transactional(readOnly = true)
    public List<PagoResponse> buscarPorPedido(Long pedidoId) {

        if (!pedidoRepository.existsById(pedidoId)) {
            throw new EntityNotFoundException("El pedido no existe");
        }

        return pagoRepository.findByPedidoId(pedidoId)
                .stream()
                .map(this::convertir)
                .toList();
    }

    // CONSULTAR PAGOS POR ESTADO
    @Transactional(readOnly = true)
    public List<PagoResponse> buscarPorEstado(String estado) {

        validarEstado(estado);

        return pagoRepository.findByEstado(estado)
                .stream()
                .map(this::convertir)
                .toList();
    }

    // ACTUALIZAR ESTADO DEL PAGO
    public PagoResponse actualizarEstado(Long id, String nuevoEstado) {

        Pago pago = obtenerPago(id);

        validarEstado(nuevoEstado);

        String estadoActual = pago.getEstado();

        boolean transicionValida =
                (estadoActual.equals("PENDIENTE")
                        && (nuevoEstado.equals("APROBADO")
                        || nuevoEstado.equals("RECHAZADO")))
                        ||
                        (estadoActual.equals("APROBADO")
                                && nuevoEstado.equals("REEMBOLSADO"));

        if (!transicionValida) {
            throw new IllegalArgumentException(
                    "No se permite cambiar el pago de "
                            + estadoActual + " a " + nuevoEstado);
        }

        pago.setEstado(nuevoEstado);

        return convertir(pagoRepository.save(pago));
    }

    // VALIDAR MÉTODO DE PAGO
    private void validarMetodoPago(String metodo) {

        List<String> metodosValidos = List.of(
                "EFECTIVO",
                "TRANSFERENCIA",
                "CONSIGNACION",
                "TARJETA",
                "OTRO"
        );

        if (metodo == null ||
                !metodosValidos.contains(metodo.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Método de pago no válido");
        }
    }

    // VALIDAR ESTADO
    private void validarEstado(String estado) {

        List<String> estadosValidos = List.of(
                "PENDIENTE",
                "APROBADO",
                "RECHAZADO",
                "REEMBOLSADO"
        );

        if (estado == null ||
                !estadosValidos.contains(estado.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Estado de pago no válido");
        }
    }

    // BUSCAR PAGO
    private Pago obtenerPago(Long id) {
        return pagoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("El pago no existe"));
    }

    // CONVERTIR ENTIDAD A DTO
    private PagoResponse convertir(Pago pago) {

        PagoResponse response = new PagoResponse();

        response.setId(pago.getId());
        response.setPedidoId(pago.getPedido().getId());
        response.setNumeroPedido(pago.getPedido().getNumeroPedido());
        response.setMetodoPago(pago.getMetodoPago());
        response.setValor(pago.getValor());
        response.setFechaPago(pago.getFechaPago());
        response.setEstado(pago.getEstado());
        response.setReferenciaTransaccion(
                pago.getReferenciaTransaccion());
        response.setObservacion(pago.getObservacion());

        return response;
    }
}