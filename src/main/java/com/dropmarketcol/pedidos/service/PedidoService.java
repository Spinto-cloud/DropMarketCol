package com.dropmarketcol.pedidos.service;

import com.dropmarketcol.bodegas.entity.Bodega;
import com.dropmarketcol.enums.EstadoAbastecimiento;
import com.dropmarketcol.enums.EstadoUsuario;
import com.dropmarketcol.enums.ModalidadProducto;
import com.dropmarketcol.enums.TipoAbastecimiento;
import com.dropmarketcol.inventario.entity.Inventario;
import com.dropmarketcol.inventario.repository.InventarioRepository;
import com.dropmarketcol.pedidos.dto.*;
import com.dropmarketcol.pedidos.entity.*;
import com.dropmarketcol.pedidos.repository.AbastecimientoPedidoRepository;
import com.dropmarketcol.pedidos.repository.PedidoRepository;
import com.dropmarketcol.proveedores.entity.ProductoProveedor;
import com.dropmarketcol.proveedores.repository.ProductoProveedorRepository;
import com.dropmarketcol.clientes.entity.Cliente;
import com.dropmarketcol.clientes.repository.ClienteRepository;
import com.dropmarketcol.productos.entity.Producto;
import com.dropmarketcol.productos.repository.ProductoRepository;
import com.dropmarketcol.usuarios.entity.Usuario;
import com.dropmarketcol.usuarios.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final ProductoProveedorRepository productoProveedorRepository;
    private final AbastecimientoPedidoRepository abastecimientoPedidoRepository;
    private final EntityManager entityManager;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            InventarioRepository inventarioRepository,
            ProductoProveedorRepository productoProveedorRepository,
            AbastecimientoPedidoRepository abastecimientoPedidoRepository,
            EntityManager entityManager
    ) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.inventarioRepository = inventarioRepository;
        this.productoProveedorRepository = productoProveedorRepository;
        this.abastecimientoPedidoRepository = abastecimientoPedidoRepository;
        this.entityManager = entityManager;
    }

    // =====================================================
    // REGISTRAR PEDIDO
    // =====================================================

    public PedidoResponse crear(PedidoRequest request, String correoUsuario) {

        validarSolicitud(request);

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() ->
                        new RuntimeException("El cliente no existe"));

        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() ->
                        new RuntimeException("El usuario no existe"));

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new RuntimeException("El usuario no está activo");
        }

        Pedido pedido = new Pedido();

        pedido.setNumeroPedido(generarNumeroPedido());
        pedido.setCliente(cliente);
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setDireccionEntrega(request.getDireccionEntrega().trim());
        pedido.setCiudadEntrega(request.getCiudadEntrega().trim());

        BigDecimal costoEnvio = request.getCostoEnvio() == null
                ? BigDecimal.ZERO
                : request.getCostoEnvio().setScale(2, RoundingMode.HALF_UP);

        if (costoEnvio.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(
                    "El costo de envío no puede ser negativo");
        }

        pedido.setCostoEnvio(costoEnvio);

        BigDecimal subtotalGeneral = BigDecimal.ZERO;

        List<DetallePedido> detalles = new ArrayList<>();

        for (DetallePedidoRequest detalleRequest : request.getDetalles()) {

            if (detalleRequest == null) {
                throw new RuntimeException(
                        "El detalle del pedido no puede estar vacío");
            }

            if (detalleRequest.getProductoId() == null) {
                throw new RuntimeException("Debe indicar el producto");
            }

            if (detalleRequest.getCantidad() == null ||
                    detalleRequest.getCantidad() <= 0) {
                throw new RuntimeException(
                        "La cantidad debe ser mayor que cero");
            }

            Producto producto = productoRepository
                    .findById(detalleRequest.getProductoId())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Producto no encontrado: "
                                            + detalleRequest.getProductoId()));

            if (!Boolean.TRUE.equals(producto.getEstado())) {
                throw new RuntimeException(
                        "El producto está inactivo: " + producto.getNombre());
            }

            BigDecimal precioUnitario = producto.getPrecioVenta()
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal subtotalDetalle = precioUnitario
                    .multiply(BigDecimal.valueOf(detalleRequest.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            DetallePedido detalle = new DetallePedido();

            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(detalleRequest.getCantidad());
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotalDetalle);
            detalle.setModalidadDespacho(
                    convertirModalidad(producto.getModalidad()));

            detalles.add(detalle);

            subtotalGeneral = subtotalGeneral.add(subtotalDetalle);
        }

        BigDecimal total = subtotalGeneral.add(costoEnvio)
                .setScale(2, RoundingMode.HALF_UP);

        pedido.setSubtotal(subtotalGeneral);
        pedido.setTotal(total);
        pedido.setDetalles(detalles);

        Pedido guardado = pedidoRepository.saveAndFlush(pedido);

        entityManager.refresh(guardado);

        return convertirRespuesta(guardado);
    }

    // =====================================================
    // LISTAR PEDIDOS
    // =====================================================

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {

        return pedidoRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // =====================================================
    // BUSCAR PEDIDO POR ID
    // =====================================================

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pedido no encontrado"));

        return convertirRespuesta(pedido);
    }

    // =====================================================
    // BUSCAR PEDIDOS POR ESTADO
    // =====================================================

    @Transactional(readOnly = true)
    public List<PedidoResponse> buscarPorEstado(EstadoPedido estado) {

        return pedidoRepository.findByEstado(estado)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // =====================================================
    // BUSCAR PEDIDOS POR CLIENTE
    // =====================================================

    @Transactional(readOnly = true)
    public List<PedidoResponse> buscarPorCliente(Long clienteId) {

        return pedidoRepository.findByClienteId(clienteId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // =====================================================
    // VALIDAR SOLICITUD
    // =====================================================

    private void validarSolicitud(PedidoRequest request) {

        if (request == null) {
            throw new RuntimeException(
                    "La solicitud del pedido es obligatoria");
        }

        if (request.getClienteId() == null) {
            throw new RuntimeException("Debe seleccionar un cliente");
        }

        if (request.getDireccionEntrega() == null ||
                request.getDireccionEntrega().isBlank()) {
            throw new RuntimeException(
                    "La dirección de entrega es obligatoria");
        }

        if (request.getCiudadEntrega() == null ||
                request.getCiudadEntrega().isBlank()) {
            throw new RuntimeException(
                    "La ciudad de entrega es obligatoria");
        }

        if (request.getDetalles() == null ||
                request.getDetalles().isEmpty()) {
            throw new RuntimeException(
                    "El pedido debe contener productos");
        }

        if (request.getCostoEnvio() != null &&
                request.getCostoEnvio().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(
                    "El costo de envío no puede ser negativo");
        }
    }

    // =====================================================
    // GENERAR NÚMERO DE PEDIDO
    // =====================================================

    private String generarNumeroPedido() {

        String numero;

        do {
            numero = "PED-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (pedidoRepository.existsByNumeroPedido(numero));

        return numero;
    }

    // =====================================================
    // CONVERTIR MODALIDAD
    // =====================================================

    private ModalidadDespacho convertirModalidad(
            ModalidadProducto modalidad) {

        return switch (modalidad) {
            case PROPIO -> ModalidadDespacho.PROPIO;
            case DROPSHIPPING -> ModalidadDespacho.PROVEEDOR;
            case HIBRIDO -> ModalidadDespacho.MIXTO;
        };
    }

    // =====================================================
    // ACTUALIZAR ESTADO DEL PEDIDO
    // =====================================================

    public PedidoResponse actualizarEstado(
            Long id,
            EstadoPedido nuevoEstado) {

        if (nuevoEstado == null) {
            throw new RuntimeException(
                    "Debe indicar el nuevo estado del pedido");
        }

        Pedido pedido = pedidoRepository.buscarPorIdParaActualizar(id)
                .orElseThrow(() ->
                        new RuntimeException("Pedido no encontrado"));

        EstadoPedido estadoActual = pedido.getEstado();

        boolean permitido = switch (estadoActual) {
            case PENDIENTE ->
                    nuevoEstado == EstadoPedido.CONFIRMADO ||
                            nuevoEstado == EstadoPedido.CANCELADO;
            case CONFIRMADO ->
                    nuevoEstado == EstadoPedido.EN_PROCESO ||
                            nuevoEstado == EstadoPedido.CANCELADO;
            case EN_PROCESO ->
                    nuevoEstado == EstadoPedido.CANCELADO;
            case DESPACHADO ->
                    nuevoEstado == EstadoPedido.ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };

        if (!permitido) {
            throw new RuntimeException(
                    "Transición no permitida: "
                            + estadoActual + " -> " + nuevoEstado);
        }

        if (nuevoEstado == EstadoPedido.CONFIRMADO) {
            reservarAbastecimiento(pedido);
        }

        if (nuevoEstado == EstadoPedido.CANCELADO) {
            liberarReservas(pedido);
        }

        if (nuevoEstado == EstadoPedido.ENTREGADO) {
            registrarEntrega(pedido);
        }

        pedido.setEstado(nuevoEstado);
        Pedido actualizado = pedidoRepository.saveAndFlush(pedido);

        return convertirRespuesta(actualizado);
    }

    // =====================================================
    // CONFIRMAR ABASTECIMIENTO DEL PROVEEDOR
    // =====================================================

    public void confirmarAbastecimientoProveedor(Long abastecimientoId) {

        AbastecimientoPedido abastecimiento =
                abastecimientoPedidoRepository.findById(abastecimientoId)
                        .orElseThrow(() ->
                                new RuntimeException("Abastecimiento no encontrado"));

        Long pedidoId = abastecimiento.getDetallePedido()
                .getPedido().getId();

        Pedido pedido = pedidoRepository.buscarPorIdParaActualizar(pedidoId)
                .orElseThrow(() ->
                        new RuntimeException("Pedido no encontrado"));

        if (pedido.getEstado() != EstadoPedido.EN_PROCESO) {
            throw new RuntimeException(
                    "El pedido debe estar EN_PROCESO para confirmar al proveedor");
        }

        if (abastecimiento.getTipoAbastecimiento()
                != TipoAbastecimiento.PROVEEDOR) {
            throw new RuntimeException(
                    "Este abastecimiento no corresponde a un proveedor");
        }

        if (abastecimiento.getEstado()
                != EstadoAbastecimiento.SOLICITADO) {
            throw new RuntimeException(
                    "El abastecimiento no está en estado SOLICITADO");
        }

        abastecimiento.setEstado(EstadoAbastecimiento.CONFIRMADO);
        abastecimiento.setFechaActualizacion(LocalDateTime.now());
        abastecimientoPedidoRepository.save(abastecimiento);
    }

    // =====================================================
    // DESPACHAR PEDIDO
    // =====================================================

    public PedidoResponse despacharPedido(Long id) {

        Pedido pedido = pedidoRepository.buscarPorIdParaActualizar(id)
                .orElseThrow(() ->
                        new RuntimeException("Pedido no encontrado"));

        if (pedido.getEstado() != EstadoPedido.EN_PROCESO) {
            throw new RuntimeException(
                    "El pedido debe estar EN_PROCESO para despacharse");
        }

        List<AbastecimientoPedido> abastecimientos =
                abastecimientoPedidoRepository
                        .findByDetallePedidoPedidoId(id);

        if (abastecimientos.isEmpty()) {
            throw new RuntimeException(
                    "El pedido no tiene abastecimientos registrados");
        }

        // Validar todos antes de descontar existencias.
        for (AbastecimientoPedido abastecimiento : abastecimientos) {

            if (abastecimiento.getTipoAbastecimiento()
                    == TipoAbastecimiento.PROVEEDOR
                    && abastecimiento.getEstado()
                    != EstadoAbastecimiento.CONFIRMADO) {
                throw new RuntimeException(
                        "El proveedor debe confirmar todos los abastecimientos "
                                + "antes del despacho");
            }

            if (abastecimiento.getTipoAbastecimiento()
                    == TipoAbastecimiento.PROPIO
                    && abastecimiento.getEstado()
                    != EstadoAbastecimiento.RESERVADO) {
                throw new RuntimeException(
                        "Existe un abastecimiento propio que no está reservado");
            }
        }

        for (AbastecimientoPedido abastecimiento : abastecimientos) {

            int cantidad = abastecimiento.getCantidad();

            if (abastecimiento.getTipoAbastecimiento()
                    == TipoAbastecimiento.PROPIO) {
                despacharInventarioPropio(abastecimiento, cantidad);
            } else if (abastecimiento.getTipoAbastecimiento()
                    == TipoAbastecimiento.PROVEEDOR) {
                despacharInventarioProveedor(abastecimiento, cantidad);
            } else {
                throw new RuntimeException(
                        "Tipo de abastecimiento no reconocido");
            }

            abastecimiento.setEstado(EstadoAbastecimiento.DESPACHADO);
            abastecimiento.setFechaActualizacion(LocalDateTime.now());
            abastecimientoPedidoRepository.save(abastecimiento);
        }

        pedido.setEstado(EstadoPedido.DESPACHADO);
        Pedido actualizado = pedidoRepository.saveAndFlush(pedido);

        return convertirRespuesta(actualizado);
    }

    // =====================================================
    // DESCONTAR INVENTARIO PROPIO AL DESPACHAR
    // =====================================================

    private void despacharInventarioPropio(
            AbastecimientoPedido abastecimiento,
            int cantidad) {

        Long productoId = abastecimiento.getDetallePedido()
                .getProducto().getId();
        Long bodegaId = abastecimiento.getBodega().getId();

        Inventario inventario = inventarioRepository
                .buscarParaActualizar(productoId, bodegaId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el inventario reservado"));

        int stockActual = valorSeguro(inventario.getStockActual());
        int stockReservado = valorSeguro(inventario.getStockReservado());

        if (stockActual < cantidad || stockReservado < cantidad) {
            throw new RuntimeException(
                    "Stock propio insuficiente o reserva inconsistente");
        }

        inventario.setStockActual(stockActual - cantidad);
        inventario.setStockReservado(stockReservado - cantidad);
        inventarioRepository.save(inventario);
    }

    // =====================================================
    // DESCONTAR STOCK DEL PROVEEDOR AL DESPACHAR
    // =====================================================

    private void despacharInventarioProveedor(
            AbastecimientoPedido abastecimiento,
            int cantidad) {

        Long productoId = abastecimiento.getDetallePedido()
                .getProducto().getId();
        Long proveedorId = abastecimiento.getProveedor().getId();

        List<ProductoProveedor> relaciones =
                productoProveedorRepository.findByProductoId(productoId);

        ProductoProveedor relacion = relaciones.stream()
                .filter(pp -> pp.getProveedor().getId().equals(proveedorId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la relación producto-proveedor"));

        ProductoProveedor productoProveedor = productoProveedorRepository
                .buscarPorIdParaActualizar(relacion.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se pudo bloquear el stock del proveedor"));

        int stockInformado = valorSeguro(productoProveedor.getStockInformado());
        int stockReservado = valorSeguro(productoProveedor.getStockReservado());

        if (stockInformado < cantidad || stockReservado < cantidad) {
            throw new RuntimeException(
                    "Stock del proveedor insuficiente o reserva inconsistente");
        }

        productoProveedor.setStockInformado(stockInformado - cantidad);
        productoProveedor.setStockReservado(stockReservado - cantidad);
        productoProveedor.setFechaActualizacionStock(LocalDateTime.now());

        productoProveedorRepository.save(productoProveedor);
    }

    // =====================================================
    // REGISTRAR ENTREGA DEL PEDIDO
    // =====================================================

    private void registrarEntrega(Pedido pedido) {

        List<AbastecimientoPedido> abastecimientos =
                abastecimientoPedidoRepository
                        .findByDetallePedidoPedidoId(pedido.getId());

        if (abastecimientos.isEmpty()) {
            throw new RuntimeException(
                    "El pedido no tiene abastecimientos registrados");
        }

        for (AbastecimientoPedido abastecimiento : abastecimientos) {

            if (abastecimiento.getEstado()
                    != EstadoAbastecimiento.DESPACHADO) {
                throw new RuntimeException(
                        "Todos los abastecimientos deben estar DESPACHADOS "
                                + "antes de registrar la entrega");
            }
        }

        for (AbastecimientoPedido abastecimiento : abastecimientos) {
            abastecimiento.setEstado(EstadoAbastecimiento.ENTREGADO);
            abastecimiento.setFechaActualizacion(LocalDateTime.now());
            abastecimientoPedidoRepository.save(abastecimiento);
        }
    }

    // =====================================================
    // RESERVAR ABASTECIMIENTO
    // =====================================================

    private void reservarAbastecimiento(Pedido pedido) {

        for (DetallePedido detalle : pedido.getDetalles()) {

            Producto producto = detalle.getProducto();

            int cantidadPendiente = detalle.getCantidad();

            ModalidadProducto modalidad = producto.getModalidad();

            // PRODUCTO PROPIO
            if (modalidad == ModalidadProducto.PROPIO) {

                cantidadPendiente = reservarInventarioPropio(
                        detalle,
                        cantidadPendiente
                );
            }

            // PRODUCTO DROPSHIPPING
            else if (modalidad == ModalidadProducto.DROPSHIPPING) {

                cantidadPendiente = reservarProveedores(
                        detalle,
                        cantidadPendiente
                );
            }

            // PRODUCTO HÍBRIDO
            else if (modalidad == ModalidadProducto.HIBRIDO) {

                cantidadPendiente = reservarInventarioPropio(
                        detalle,
                        cantidadPendiente
                );

                if (cantidadPendiente > 0) {
                    cantidadPendiente = reservarProveedores(
                            detalle,
                            cantidadPendiente
                    );
                }
            }

            if (cantidadPendiente > 0) {
                throw new RuntimeException(
                        "Stock insuficiente para el producto: "
                                + producto.getNombre()
                                + ". Unidades faltantes: "
                                + cantidadPendiente
                );
            }
        }
    }

    // =====================================================
    // RESERVAR INVENTARIO PROPIO
    // =====================================================

    private int reservarInventarioPropio(
            DetallePedido detalle,
            int cantidadPendiente) {

        Long productoId = detalle.getProducto().getId();

        List<Inventario> inventarios =
                inventarioRepository.findByProductoId(productoId);

        List<Long> bodegasOrdenadas = inventarios.stream()
                .filter(i -> i.getBodega() != null)
                .map(i -> i.getBodega().getId())
                .distinct()
                .sorted()
                .toList();

        for (Long bodegaId : bodegasOrdenadas) {

            if (cantidadPendiente <= 0) {
                break;
            }

            Inventario inventario = inventarioRepository
                    .buscarParaActualizar(productoId, bodegaId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "No se pudo bloquear el inventario"));

            Bodega bodega = inventario.getBodega();

            if (!Boolean.TRUE.equals(bodega.getEstado())) {
                continue;
            }

            int stockActual = valorSeguro(inventario.getStockActual());
            int stockReservado = valorSeguro(inventario.getStockReservado());

            int disponible = stockActual - stockReservado;

            if (disponible <= 0) {
                continue;
            }

            int cantidadReservar = Math.min(
                    disponible,
                    cantidadPendiente
            );

            inventario.setStockReservado(
                    stockReservado + cantidadReservar
            );

            inventarioRepository.save(inventario);

            AbastecimientoPedido abastecimiento =
                    new AbastecimientoPedido();

            abastecimiento.setDetallePedido(detalle);
            abastecimiento.setTipoAbastecimiento(
                    TipoAbastecimiento.PROPIO
            );
            abastecimiento.setBodega(bodega);
            abastecimiento.setProveedor(null);
            abastecimiento.setCantidad(cantidadReservar);
            abastecimiento.setEstado(
                    EstadoAbastecimiento.RESERVADO
            );

            abastecimientoPedidoRepository.save(abastecimiento);

            cantidadPendiente -= cantidadReservar;
        }

        return cantidadPendiente;
    }

    // =====================================================
    // RESERVAR STOCK DE PROVEEDORES
    // =====================================================

    private int reservarProveedores(
            DetallePedido detalle,
            int cantidadPendiente) {

        Long productoId = detalle.getProducto().getId();

        List<ProductoProveedor> proveedores =
                productoProveedorRepository
                        .buscarProveedoresDisponiblesParaActualizar(
                                productoId
                        );

        // Priorizar los proveedores con mayor disponibilidad neta.
        proveedores = proveedores.stream()
                .sorted(Comparator.comparingInt(
                        (ProductoProveedor pp) ->
                                valorSeguro(pp.getStockInformado())
                                        - valorSeguro(pp.getStockReservado())
                ).reversed())
                .toList();

        for (ProductoProveedor productoProveedor : proveedores) {

            if (cantidadPendiente <= 0) {
                break;
            }

            int stockInformado =
                    valorSeguro(productoProveedor.getStockInformado());

            int stockReservado =
                    valorSeguro(productoProveedor.getStockReservado());

            int disponible = stockInformado - stockReservado;

            if (disponible <= 0) {
                continue;
            }

            int cantidadReservar = Math.min(
                    disponible,
                    cantidadPendiente
            );

            productoProveedor.setStockReservado(
                    stockReservado + cantidadReservar
            );

            productoProveedorRepository.save(productoProveedor);

            AbastecimientoPedido abastecimiento =
                    new AbastecimientoPedido();

            abastecimiento.setDetallePedido(detalle);
            abastecimiento.setTipoAbastecimiento(
                    TipoAbastecimiento.PROVEEDOR
            );
            abastecimiento.setBodega(null);
            abastecimiento.setProveedor(
                    productoProveedor.getProveedor()
            );
            abastecimiento.setCantidad(cantidadReservar);
            abastecimiento.setEstado(
                    EstadoAbastecimiento.SOLICITADO
            );

            abastecimientoPedidoRepository.save(abastecimiento);

            cantidadPendiente -= cantidadReservar;
        }

        return cantidadPendiente;
    }

    // =====================================================
    // LIBERAR RESERVAS AL CANCELAR
    // =====================================================

    private void liberarReservas(Pedido pedido) {

        List<AbastecimientoPedido> abastecimientos =
                abastecimientoPedidoRepository
                        .findByDetallePedidoPedidoId(pedido.getId());

        for (AbastecimientoPedido abastecimiento : abastecimientos) {

            if (abastecimiento.getEstado() ==
                    EstadoAbastecimiento.CANCELADO) {
                continue;
            }

            int cantidad = abastecimiento.getCantidad();

            if (abastecimiento.getTipoAbastecimiento() ==
                    TipoAbastecimiento.PROPIO) {

                liberarInventarioPropio(abastecimiento, cantidad);

            } else if (abastecimiento.getTipoAbastecimiento() ==
                    TipoAbastecimiento.PROVEEDOR) {

                liberarInventarioProveedor(abastecimiento, cantidad);
            }

            abastecimiento.setEstado(
                    EstadoAbastecimiento.CANCELADO
            );

            abastecimiento.setFechaActualizacion(
                    LocalDateTime.now()
            );

            abastecimientoPedidoRepository.save(abastecimiento);
        }
    }

    // =====================================================
    // LIBERAR INVENTARIO PROPIO
    // =====================================================

    private void liberarInventarioPropio(
            AbastecimientoPedido abastecimiento,
            int cantidad) {

        Long productoId =
                abastecimiento.getDetallePedido()
                        .getProducto().getId();

        Long bodegaId = abastecimiento.getBodega().getId();

        Inventario inventario = inventarioRepository
                .buscarParaActualizar(productoId, bodegaId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el inventario reservado"));

        int reservado = valorSeguro(inventario.getStockReservado());

        if (reservado < cantidad) {
            throw new RuntimeException(
                    "Error al liberar inventario: reserva inconsistente");
        }

        inventario.setStockReservado(reservado - cantidad);

        inventarioRepository.save(inventario);
    }

    // =====================================================
    // LIBERAR STOCK DEL PROVEEDOR
    // =====================================================

    private void liberarInventarioProveedor(
            AbastecimientoPedido abastecimiento,
            int cantidad) {

        Long productoId =
                abastecimiento.getDetallePedido()
                        .getProducto().getId();

        Long proveedorId = abastecimiento.getProveedor().getId();

        List<ProductoProveedor> relaciones =
                productoProveedorRepository.findByProductoId(productoId);

        ProductoProveedor productoProveedor = relaciones.stream()
                .filter(pp ->
                        pp.getProveedor().getId().equals(proveedorId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la relación producto-proveedor"));

        productoProveedor = productoProveedorRepository
                .buscarPorIdParaActualizar(productoProveedor.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se pudo bloquear el stock del proveedor"));

        int reservado = valorSeguro(
                productoProveedor.getStockReservado()
        );

        if (reservado < cantidad) {
            throw new RuntimeException(
                    "Error al liberar stock del proveedor: reserva inconsistente");
        }

        productoProveedor.setStockReservado(reservado - cantidad);

        productoProveedorRepository.save(productoProveedor);
    }

    // =====================================================
    // VALORES NULOS
    // =====================================================

    private int valorSeguro(Integer valor) {
        return valor == null ? 0 : valor;
    }

    // =====================================================
    // CONVERTIR PEDIDO A RESPUESTA
    // =====================================================

    private PedidoResponse convertirRespuesta(Pedido pedido) {

        PedidoResponse response = new PedidoResponse();

        response.setId(pedido.getId());
        response.setNumeroPedido(pedido.getNumeroPedido());

        response.setClienteId(pedido.getCliente().getId());
        response.setClienteNombre(pedido.getCliente().getNombre());

        response.setUsuarioId(pedido.getUsuario().getId());
        response.setUsuarioNombre(pedido.getUsuario().getNombre());

        response.setFechaPedido(pedido.getFechaPedido());
        response.setEstado(pedido.getEstado());

        response.setDireccionEntrega(pedido.getDireccionEntrega());
        response.setCiudadEntrega(pedido.getCiudadEntrega());

        response.setSubtotal(pedido.getSubtotal());
        response.setCostoEnvio(pedido.getCostoEnvio());
        response.setTotal(pedido.getTotal());

        List<DetallePedidoResponse> detallesResponse =
                pedido.getDetalles()
                        .stream()
                        .map(this::convertirDetalleRespuesta)
                        .toList();

        response.setDetalles(detallesResponse);

        return response;
    }

    // =====================================================
    // CONVERTIR DETALLE A RESPUESTA
    // =====================================================

    private DetallePedidoResponse convertirDetalleRespuesta(
            DetallePedido detalle) {

        DetallePedidoResponse response = new DetallePedidoResponse();

        response.setId(detalle.getId());
        response.setProductoId(detalle.getProducto().getId());
        response.setProductoNombre(detalle.getProducto().getNombre());
        response.setSku(detalle.getProducto().getSku());
        response.setCantidad(detalle.getCantidad());
        response.setPrecioUnitario(detalle.getPrecioUnitario());
        response.setSubtotal(detalle.getSubtotal());
        response.setModalidadDespacho(detalle.getModalidadDespacho());

        return response;
    }

}