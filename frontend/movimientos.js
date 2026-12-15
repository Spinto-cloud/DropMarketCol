// ============================================
// DROPMARKETCOL - MOVIMIENTOS DE INVENTARIO
// ============================================

(() => {
  "use strict";

  let listaMovimientos = [];
  let listaProductosMovimiento = [];
  let listaBodegasMovimiento = [];

  // ============================================
  // CARGAR INFORMACIÓN
  // ============================================

  async function cargarMovimientos() {
    const contenedor = document.getElementById("contenidoMovimientos");

    if (!contenedor) return;

    contenedor.innerHTML = "<p>Consultando movimientos...</p>";

    try {
      const [movimientos, productos, bodegas] = await Promise.all([
        consumirAPI("/movimientos"),
        consumirAPI("/productos"),
        consumirAPI("/bodegas"),
      ]);

      listaMovimientos = Array.isArray(movimientos) ? movimientos : [];
      listaProductosMovimiento = Array.isArray(productos) ? productos : [];
      listaBodegasMovimiento = Array.isArray(bodegas) ? bodegas : [];

      renderizarMovimientos();
    } catch (error) {
      console.error(error);

      contenedor.innerHTML = `
                <p class="mensaje-error">
                    Error al cargar movimientos: ${escaparHTML(error.message)}
                </p>
                <button class="btn-primary" id="reintentarMovimientos">
                    Reintentar
                </button>
            `;

      document
        .getElementById("reintentarMovimientos")
        ?.addEventListener("click", cargarMovimientos);
    }
  }

  // ============================================
  // RENDERIZAR INTERFAZ
  // ============================================

  function renderizarMovimientos() {
    const contenedor = document.getElementById("contenidoMovimientos");

    if (!contenedor) return;

    contenedor.innerHTML = `
            <div class="module-header">
                <div>
                    <h3>Movimientos de inventario</h3>
                    <p>Control de entradas, salidas y traslados.</p>
                </div>

                <button class="btn-primary" id="btnNuevoMovimiento">
                    Registrar movimiento
                </button>
            </div>

            <div id="formularioMovimiento" class="form-container" style="display:none;">
                <h3>Registrar movimiento</h3>

                <form id="formMovimiento">

                    <div class="form-grid">

                        <div class="form-group">
                            <label>Tipo de movimiento</label>
                            <select id="movimientoTipo" required>
                                <option value="ENTRADA">ENTRADA</option>
                                <option value="SALIDA">SALIDA</option>
                                <option value="TRASLADO">TRASLADO</option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label>Producto</label>
                            <select id="movimientoProducto" required>
                                <option value="">Seleccionar producto</option>
                                ${listaProductosMovimiento
                                  .map(
                                    (p) => `
                                    <option value="${p.id}">
                                        ${escaparHTML(p.nombre)} - ${escaparHTML(p.sku || "")}
                                    </option>
                                `,
                                  )
                                  .join("")}
                            </select>
                        </div>

                        <div class="form-group" id="grupoBodegaOrigen" style="display:none;">
                            <label>Bodega de origen</label>
                            <select id="movimientoOrigen">
                                <option value="">Seleccionar bodega</option>
                                ${opcionesBodegas()}
                            </select>
                        </div>

                        <div class="form-group" id="grupoBodegaDestino">
                            <label>Bodega de destino</label>
                            <select id="movimientoDestino">
                                <option value="">Seleccionar bodega</option>
                                ${opcionesBodegas()}
                            </select>
                        </div>

                        <div class="form-group">
                            <label>Cantidad</label>
                            <input type="number" id="movimientoCantidad"
                                   min="1" step="1" required>
                        </div>

                        <div class="form-group form-full">
                            <label>Observación</label>
                            <textarea id="movimientoObservacion"
                                      maxlength="250"
                                      rows="3"
                                      placeholder="Descripción del movimiento"></textarea>
                        </div>

                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn-primary">
                            Guardar movimiento
                        </button>

                        <button type="button" class="btn-secondary"
                                id="btnCancelarMovimiento">
                            Cancelar
                        </button>
                    </div>

                </form>
            </div>

            <div class="form-grid" style="margin:20px 0;">

                <div class="form-group">
                    <label>Filtrar por tipo</label>
                    <select id="filtroTipoMovimiento">
                        <option value="">Todos</option>
                        <option value="ENTRADA">ENTRADA</option>
                        <option value="SALIDA">SALIDA</option>
                        <option value="TRASLADO">TRASLADO</option>
                    </select>
                </div>

                <div class="form-group">
                    <label>Filtrar por producto</label>
                    <select id="filtroProductoMovimiento">
                        <option value="">Todos los productos</option>
                        ${listaProductosMovimiento
                          .map(
                            (p) => `
                            <option value="${p.id}">
                                ${escaparHTML(p.nombre)}
                            </option>
                        `,
                          )
                          .join("")}
                    </select>
                </div>

            </div>

            <div class="table-container">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Fecha</th>
                            <th>Producto</th>
                            <th>SKU</th>
                            <th>Tipo</th>
                            <th>Origen</th>
                            <th>Destino</th>
                            <th>Cantidad</th>
                            <th>Usuario</th>
                            <th>Observación</th>
                        </tr>
                    </thead>

                    <tbody id="tablaMovimientos"></tbody>
                </table>
            </div>

            <p id="totalMovimientos"></p>

            <button class="btn-primary" id="btnConsultarMovimientos">
                Actualizar movimientos
            </button>
        `;

    document
      .getElementById("btnNuevoMovimiento")
      .addEventListener("click", mostrarFormulario);

    document
      .getElementById("btnCancelarMovimiento")
      .addEventListener("click", ocultarFormulario);

    document
      .getElementById("movimientoTipo")
      .addEventListener("change", cambiarTipoMovimiento);

    document
      .getElementById("formMovimiento")
      .addEventListener("submit", registrarMovimiento);

    document
      .getElementById("filtroTipoMovimiento")
      .addEventListener("change", filtrarMovimientos);

    document
      .getElementById("filtroProductoMovimiento")
      .addEventListener("change", filtrarMovimientos);

    document
      .getElementById("btnConsultarMovimientos")
      .addEventListener("click", cargarMovimientos);

    cambiarTipoMovimiento();
    mostrarFilasMovimientos(listaMovimientos);
  }

  // ============================================
  // BODEGAS
  // ============================================

  function opcionesBodegas() {
    return listaBodegasMovimiento
      .map(
        (b) => `
                <option value="${b.id}">
                    ${escaparHTML(b.nombre)}
                </option>
            `,
      )
      .join("");
  }

  // ============================================
  // FORMULARIO
  // ============================================

  function mostrarFormulario() {
    document.getElementById("formularioMovimiento").style.display = "block";

    document
      .getElementById("formularioMovimiento")
      .scrollIntoView({ behavior: "smooth" });
  }

  function ocultarFormulario() {
    document.getElementById("formularioMovimiento").style.display = "none";
    document.getElementById("formMovimiento").reset();
    cambiarTipoMovimiento();
  }

  // ============================================
  // CAMPOS SEGÚN TIPO
  // ============================================

  function cambiarTipoMovimiento() {
    const tipo = document.getElementById("movimientoTipo").value;

    const grupoOrigen = document.getElementById("grupoBodegaOrigen");
    const grupoDestino = document.getElementById("grupoBodegaDestino");

    const origen = document.getElementById("movimientoOrigen");
    const destino = document.getElementById("movimientoDestino");

    grupoOrigen.style.display = "none";
    grupoDestino.style.display = "none";

    origen.required = false;
    destino.required = false;

    if (tipo === "ENTRADA") {
      grupoDestino.style.display = "block";
      origen.value = "";
      destino.required = true;
    }

    if (tipo === "SALIDA") {
      grupoOrigen.style.display = "block";
      destino.value = "";
      origen.required = true;
    }

    if (tipo === "TRASLADO") {
      grupoOrigen.style.display = "block";
      grupoDestino.style.display = "block";

      origen.required = true;
      destino.required = true;
    }
  }

  // ============================================
  // REGISTRAR MOVIMIENTO
  // ============================================

  async function registrarMovimiento(evento) {
    evento.preventDefault();

    const tipo = document.getElementById("movimientoTipo").value;
    const productoId = Number(
      document.getElementById("movimientoProducto").value,
    );

    const origenValor = document.getElementById("movimientoOrigen").value;
    const destinoValor = document.getElementById("movimientoDestino").value;

    const cantidad = Number(
      document.getElementById("movimientoCantidad").value,
    );

    const observacion = document
      .getElementById("movimientoObservacion")
      .value.trim();

    if (!productoId || !Number.isInteger(cantidad) || cantidad <= 0) {
      alert("Selecciona un producto e ingresa una cantidad válida.");
      return;
    }

    const bodegaOrigenId =
      tipo !== "ENTRADA" && origenValor ? Number(origenValor) : null;

    const bodegaDestinoId =
      tipo !== "SALIDA" && destinoValor ? Number(destinoValor) : null;

    if (tipo === "ENTRADA" && !bodegaDestinoId) {
      alert("Selecciona la bodega de destino.");
      return;
    }

    if (tipo === "SALIDA" && !bodegaOrigenId) {
      alert("Selecciona la bodega de origen.");
      return;
    }

    if (tipo === "TRASLADO") {
      if (!bodegaOrigenId || !bodegaDestinoId) {
        alert("Selecciona las dos bodegas.");
        return;
      }

      if (bodegaOrigenId === bodegaDestinoId) {
        alert("Las bodegas deben ser diferentes.");
        return;
      }
    }

    const movimiento = {
      productoId,
      bodegaOrigenId,
      bodegaDestinoId,
      tipo,
      cantidad,
      observacion,
    };

    const boton = document.querySelector(
      '#formMovimiento button[type="submit"]',
    );

    boton.disabled = true;
    boton.textContent = "Registrando...";

    try {
      await consumirAPI("/movimientos", {
        method: "POST",
        headers: {
          "Idempotency-Key": crypto.randomUUID(),
        },
        body: JSON.stringify(movimiento),
      });

      alert("Movimiento registrado correctamente.");

      ocultarFormulario();
      await cargarMovimientos();
    } catch (error) {
      console.error(error);
      alert("Error al registrar movimiento: " + error.message);
    } finally {
      boton.disabled = false;
      boton.textContent = "Guardar movimiento";
    }
  }

  // ============================================
  // MOSTRAR TABLA
  // ============================================

  function mostrarFilasMovimientos(datos) {
    const tabla = document.getElementById("tablaMovimientos");

    if (!tabla) return;

    tabla.innerHTML = "";

    if (!datos.length) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="10">No hay movimientos registrados.</td>
                </tr>
            `;

      document.getElementById("totalMovimientos").textContent =
        "No se encontraron movimientos.";

      return;
    }

    datos.forEach((m) => {
      const fecha = m.fecha ? new Date(m.fecha).toLocaleString("es-CO") : "-";

      const fila = document.createElement("tr");

      fila.innerHTML = `
                <td>${escaparHTML(m.id)}</td>
                <td>${escaparHTML(fecha)}</td>
                <td>${escaparHTML(m.producto || "-")}</td>
                <td>${escaparHTML(m.sku || "-")}</td>
                <td>${escaparHTML(m.tipo || "-")}</td>
                <td>${escaparHTML(m.bodegaOrigen || "-")}</td>
                <td>${escaparHTML(m.bodegaDestino || "-")}</td>
                <td><strong>${escaparHTML(m.cantidad)}</strong></td>
                <td>${escaparHTML(m.usuario || "-")}</td>
                <td>${escaparHTML(m.observacion || "-")}</td>
            `;

      tabla.appendChild(fila);
    });

    document.getElementById("totalMovimientos").textContent =
      `Se encontraron ${datos.length} movimientos registrados.`;
  }

  // ============================================
  // FILTROS
  // ============================================

  function filtrarMovimientos() {
    const tipo = document.getElementById("filtroTipoMovimiento").value;

    const productoId = document.getElementById(
      "filtroProductoMovimiento",
    ).value;

    let filtrados = [...listaMovimientos];

    if (tipo) {
      filtrados = filtrados.filter((m) => m.tipo === tipo);
    }

    if (productoId) {
      filtrados = filtrados.filter(
        (m) => Number(m.productoId) === Number(productoId),
      );
    }

    mostrarFilasMovimientos(filtrados);
  }

  // ============================================
  // NAVEGACIÓN
  // ============================================

  document.addEventListener("click", (evento) => {
    const boton = evento.target.closest(
      '.menu-item[data-section="movimientos"]',
    );

    if (boton) {
      cargarMovimientos();
    }
  });
})();
