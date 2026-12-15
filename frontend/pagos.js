// =====================================================
// DROPMARKETCOL - GESTIÓN DE PAGOS
// =====================================================

// Utiliza las funciones existentes en app.js:
// consumirAPI(), elemento(), formatoMoneda(),
// escaparHTML(), mostrarMensaje(), mostrarError(),
// obtenerLista().

// =====================================================
// INTERFAZ DEL MÓDULO
// =====================================================

function construirInterfazPagos() {
  const contenedor = elemento("contenidoPagos");

  if (!contenedor) return;

  contenedor.innerHTML = `
        <div class="module-header">
            <div>
                <h2>Administración de pagos</h2>
                <p>Registra, consulta y administra los pagos de los pedidos.</p>
            </div>

            <button class="btn-primary" id="btnNuevoPago">
                Registrar pago
            </button>
        </div>

        <div id="mensajePagos"></div>

        <div
            id="formularioPago"
            class="form-container"
            style="display:none;"
        >
            <h3>Registrar nuevo pago</h3>

            <form id="formPago">

                <div class="form-grid">

                    <div class="form-group">
                        <label>Pedido</label>
                        <select id="pagoPedido" required>
                            <option value="">Selecciona un pedido</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label>Método de pago</label>
                        <select id="pagoMetodo" required>
                            <option value="">Selecciona método</option>
                            <option value="EFECTIVO">Efectivo</option>
                            <option value="TRANSFERENCIA">Transferencia</option>
                            <option value="CONSIGNACION">Consignación</option>
                            <option value="TARJETA">Tarjeta</option>
                            <option value="OTRO">Otro</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label>Valor del pago</label>
                        <input
                            type="number"
                            id="pagoValor"
                            min="1"
                            step="1"
                            required
                        >
                    </div>

                    <div class="form-group">
                        <label>Referencia de transacción</label>
                        <input
                            type="text"
                            id="pagoReferencia"
                            maxlength="100"
                        >
                    </div>

                    <div class="form-group form-full">
                        <label>Observación</label>
                        <textarea
                            id="pagoObservacion"
                            rows="3"
                            maxlength="250"
                        ></textarea>
                    </div>

                </div>

                <div class="form-actions">
                    <button
                        type="submit"
                        class="btn-primary"
                        id="btnGuardarPago"
                    >
                        Registrar pago
                    </button>

                    <button
                        type="button"
                        class="btn-secondary"
                        id="btnCancelarPago"
                    >
                        Cancelar
                    </button>
                </div>

            </form>
        </div>

        <br>

        <div class="form-group">
            <label>Consultar pagos por pedido</label>

            <div style="display:flex; gap:10px; max-width:500px;">
                <input
                    type="number"
                    id="filtroPedidoPago"
                    min="1"
                    placeholder="ID del pedido"
                >

                <button
                    class="btn-secondary"
                    id="btnFiltrarPagos"
                >
                    Buscar
                </button>

                <button
                    class="btn-secondary"
                    id="btnTodosPagos"
                >
                    Ver todos
                </button>
            </div>
        </div>

        <br>

        <div class="table-container">
            <table class="data-table">

                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Pedido</th>
                        <th>Método</th>
                        <th>Valor</th>
                        <th>Fecha</th>
                        <th>Estado</th>
                        <th>Referencia</th>
                        <th>Acciones</th>
                    </tr>
                </thead>

                <tbody id="tablaPagos">
                    <tr>
                        <td colspan="8">
                            Selecciona consultar pagos.
                        </td>
                    </tr>
                </tbody>

            </table>
        </div>

        <br>

        <button class="btn-primary" id="btnCargarPagos">
            Consultar pagos
        </button>
    `;

  configurarEventosPagos();
}

// =====================================================
// CONFIGURAR EVENTOS
// =====================================================

function configurarEventosPagos() {
  elemento("btnNuevoPago").addEventListener("click", abrirFormularioPago);

  elemento("btnCancelarPago").addEventListener("click", cerrarFormularioPago);

  elemento("formPago").addEventListener("submit", guardarPago);

  elemento("btnCargarPagos").addEventListener("click", cargarPagos);

  elemento("btnFiltrarPagos").addEventListener("click", filtrarPagosPorPedido);

  elemento("btnTodosPagos").addEventListener("click", cargarPagos);

  elemento("tablaPagos").addEventListener("click", (evento) => {
    const boton = evento.target.closest("button");

    if (!boton) return;

    if (boton.dataset.aprobarPago) {
      cambiarEstadoPago(boton.dataset.aprobarPago, "APROBADO");
    }

    if (boton.dataset.rechazarPago) {
      cambiarEstadoPago(boton.dataset.rechazarPago, "RECHAZADO");
    }

    if (boton.dataset.reembolsarPago) {
      cambiarEstadoPago(boton.dataset.reembolsarPago, "REEMBOLSADO");
    }
  });
}

// =====================================================
// CONSULTAR PEDIDOS PARA EL FORMULARIO
// =====================================================

async function cargarPedidosEnPagos() {
  const selector = elemento("pagoPedido");

  const respuesta = await consumirAPI("/pedidos");

  const pedidos = obtenerLista(respuesta);

  selector.innerHTML = `
        <option value="">Selecciona un pedido</option>
    `;

  pedidos
    .filter((pedido) => pedido.estado !== "CANCELADO")
    .forEach((pedido) => {
      const opcion = document.createElement("option");

      opcion.value = pedido.id;

      opcion.textContent = `${pedido.numeroPedido} - ${pedido.clienteNombre} - ${formatoMoneda(pedido.total)}`;

      selector.appendChild(opcion);
    });
}

// =====================================================
// ABRIR FORMULARIO
// =====================================================

async function abrirFormularioPago() {
  try {
    elemento("formularioPago").style.display = "block";

    elemento("formPago").reset();

    await cargarPedidosEnPagos();

    elemento("formularioPago").scrollIntoView({
      behavior: "smooth",
    });
  } catch (error) {
    mostrarError("mensajePagos", error);
  }
}

// =====================================================
// CERRAR FORMULARIO
// =====================================================

function cerrarFormularioPago() {
  elemento("formularioPago").style.display = "none";

  elemento("formPago").reset();
}

// =====================================================
// REGISTRAR PAGO
// =====================================================

async function guardarPago(evento) {
  evento.preventDefault();

  const boton = elemento("btnGuardarPago");

  const datos = {
    pedidoId: Number(elemento("pagoPedido").value),

    metodoPago: elemento("pagoMetodo").value,

    valor: Number(elemento("pagoValor").value),

    referenciaTransaccion: elemento("pagoReferencia").value.trim(),

    observacion: elemento("pagoObservacion").value.trim(),
  };

  if (!datos.pedidoId || datos.valor <= 0) {
    alert("Selecciona un pedido e ingresa un valor válido.");

    return;
  }

  try {
    boton.disabled = true;

    boton.textContent = "Registrando...";

    const respuesta = await consumirAPI("/pagos", {
      method: "POST",

      body: JSON.stringify(datos),
    });

    alert("Pago registrado correctamente.\n" + "Estado: " + respuesta.estado);

    cerrarFormularioPago();

    await cargarPagos();
  } catch (error) {
    mostrarError("mensajePagos", error);

    alert("Error al registrar el pago:\n" + error.message);
  } finally {
    boton.disabled = false;

    boton.textContent = "Registrar pago";
  }
}

// =====================================================
// CONSULTAR TODOS LOS PAGOS
// =====================================================

async function cargarPagos() {
  const tabla = elemento("tablaPagos");

  if (!tabla) return;

  try {
    tabla.innerHTML = `
            <tr>
                <td colspan="8">Consultando pagos...</td>
            </tr>
        `;

    const respuesta = await consumirAPI("/pagos");

    const pagos = obtenerLista(respuesta);

    pintarPagos(pagos);
  } catch (error) {
    tabla.innerHTML = `
            <tr>
                <td colspan="8">No fue posible consultar los pagos.</td>
            </tr>
        `;

    mostrarError("mensajePagos", error);
  }
}

// =====================================================
// FILTRAR PAGOS POR PEDIDO
// =====================================================

async function filtrarPagosPorPedido() {
  const pedidoId = Number(elemento("filtroPedidoPago").value);

  if (!pedidoId) {
    alert("Ingresa el ID del pedido.");

    return;
  }

  try {
    const respuesta = await consumirAPI(`/pagos/pedido/${pedidoId}`);

    pintarPagos(obtenerLista(respuesta));
  } catch (error) {
    mostrarError("mensajePagos", error);
  }
}

// =====================================================
// PINTAR TABLA
// =====================================================

function pintarPagos(pagos) {
  const tabla = elemento("tablaPagos");

  tabla.innerHTML = "";

  if (!pagos || pagos.length === 0) {
    tabla.innerHTML = `
            <tr>
                <td colspan="8">No hay pagos registrados.</td>
            </tr>
        `;

    mostrarMensaje("mensajePagos", "No se encontraron pagos.");

    return;
  }

  pagos.forEach((pago) => {
    const fecha = pago.fechaPago
      ? new Date(pago.fechaPago).toLocaleDateString("es-CO")
      : "Pendiente";

    let acciones = "";

    if (pago.estado === "PENDIENTE") {
      acciones = `
                <button
                    class="btn-primary"
                    data-aprobar-pago="${pago.id}">
                    Aprobar
                </button>

                <button
                    class="btn-danger"
                    data-rechazar-pago="${pago.id}">
                    Rechazar
                </button>
            `;
    } else if (pago.estado === "APROBADO") {
      acciones = `
                <button
                    class="btn-secondary"
                    data-reembolsar-pago="${pago.id}">
                    Reembolsar
                </button>
            `;
    } else {
      acciones = "-";
    }

    const fila = document.createElement("tr");

    fila.innerHTML = `
            <td>${pago.id}</td>

            <td>
                ${escaparHTML(pago.numeroPedido || pago.pedidoId)}
            </td>

            <td>
                ${escaparHTML(pago.metodoPago)}
            </td>

            <td>
                <strong>${formatoMoneda(pago.valor)}</strong>
            </td>

            <td>${fecha}</td>

            <td>
                <span class="badge ${
                  pago.estado === "APROBADO"
                    ? "badge-active"
                    : pago.estado === "RECHAZADO"
                      ? "badge-inactive"
                      : ""
                }">
                    ${escaparHTML(pago.estado)}
                </span>
            </td>

            <td>
                ${escaparHTML(pago.referenciaTransaccion || "-")}
            </td>

            <td>${acciones}</td>
        `;

    tabla.appendChild(fila);
  });

  mostrarMensaje(
    "mensajePagos",
    `Se encontraron ${pagos.length} pagos registrados.`,
  );
}

// =====================================================
// CAMBIAR ESTADO DEL PAGO
// =====================================================

async function cambiarEstadoPago(id, estado) {
  const confirmacion = confirm(
    `¿Deseas cambiar el estado del pago ${id} a ${estado}?`,
  );

  if (!confirmacion) return;

  try {
    await consumirAPI(`/pagos/${id}/estado?estado=${estado}`, {
      method: "PATCH",
    });

    alert("Estado del pago actualizado correctamente.");

    await cargarPagos();
  } catch (error) {
    mostrarError("mensajePagos", error);

    alert("No fue posible actualizar el pago:\n" + error.message);
  }
}

// =====================================================
// INICIALIZAR MÓDULO
// =====================================================

document.addEventListener("DOMContentLoaded", () => {
  construirInterfazPagos();
});

// =====================================================
// FIN DEL MÓDULO DE PAGOS
// =====================================================
