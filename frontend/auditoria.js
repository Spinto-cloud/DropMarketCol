// ============================================
// DROPMARKETCOL - MODULO DE AUDITORIA
// ============================================

(() => {
  "use strict";

  let listaAuditoria = [];

  const contenedor = document.getElementById("contenidoAuditoria");

  async function cargarAuditoria(endpoint = "/auditoria") {
    if (!contenedor) return;

    contenedor.innerHTML = "<p>Cargando registros de auditoría...</p>";

    try {
      const respuesta = await consumirAPI(endpoint);

      listaAuditoria = Array.isArray(respuesta) ? respuesta : [];

      renderizarAuditoria();
    } catch (error) {
      console.error("Error al cargar auditoría:", error);

      contenedor.innerHTML = `
                <p>Error: ${escaparHTML(error.message)}</p>
                <button class="btn-primary" id="btnReintentarAuditoria">
                    Reintentar
                </button>
            `;

      document
        .getElementById("btnReintentarAuditoria")
        ?.addEventListener("click", () => cargarAuditoria());
    }
  }

  // ============================================
  // INTERFAZ
  // ============================================

  function renderizarAuditoria() {
    contenedor.innerHTML = `
            <div class="module-header">
                <div>
                    <h3>Registro de auditoría</h3>
                    <p>Consulta las operaciones realizadas en DropMarketCol.</p>
                </div>

                <button class="btn-primary" id="btnActualizarAuditoria">
                    Actualizar registros
                </button>
            </div>

            <div class="form-container">
                <h3>Filtros de búsqueda</h3>

                <div class="form-grid">

                    <div class="form-group">
                        <label>Filtrar por usuario ID</label>
                        <input type="number" id="filtroUsuarioAuditoria"
                               min="1" placeholder="ID del usuario">
                    </div>

                    <div class="form-group">
                        <label>Filtrar por módulo</label>
                        <input type="text" id="filtroModuloAuditoria"
                               placeholder="Ej. PRODUCTOS">
                    </div>

                    <div class="form-group">
                        <label>Filtrar por acción</label>
                        <input type="text" id="filtroAccionAuditoria"
                               placeholder="Ej. CREAR">
                    </div>

                </div>

                <div class="form-actions">
                    <button class="btn-primary" id="btnFiltrarAuditoria">
                        Buscar
                    </button>

                    <button class="btn-secondary" id="btnLimpiarAuditoria">
                        Limpiar filtros
                    </button>
                </div>
            </div>

            <div class="table-container">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Usuario</th>
                            <th>Módulo</th>
                            <th>Acción</th>
                            <th>Descripción</th>
                            <th>Fecha</th>
                            <th>IP origen</th>
                        </tr>
                    </thead>

                    <tbody id="tablaAuditoria"></tbody>
                </table>
            </div>

            <p id="totalAuditoria"></p>
        `;

    document
      .getElementById("btnActualizarAuditoria")
      .addEventListener("click", () => cargarAuditoria());

    document
      .getElementById("btnFiltrarAuditoria")
      .addEventListener("click", aplicarFiltros);

    document
      .getElementById("btnLimpiarAuditoria")
      .addEventListener("click", () => {
        document.getElementById("filtroUsuarioAuditoria").value = "";
        document.getElementById("filtroModuloAuditoria").value = "";
        document.getElementById("filtroAccionAuditoria").value = "";

        cargarAuditoria();
      });

    mostrarTablaAuditoria();
  }

  // ============================================
  // TABLA
  // ============================================

  function mostrarTablaAuditoria() {
    const tabla = document.getElementById("tablaAuditoria");

    if (!tabla) return;

    tabla.innerHTML = "";

    if (listaAuditoria.length === 0) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="7">
                        No hay registros de auditoría.
                    </td>
                </tr>
            `;

      document.getElementById("totalAuditoria").textContent =
        "Total de registros: 0";

      return;
    }

    listaAuditoria.forEach((registro) => {
      const fila = document.createElement("tr");

      fila.innerHTML = `
                <td>${escaparHTML(registro.id)}</td>
                <td>${escaparHTML(registro.usuarioNombre || "-")}</td>
                <td>${escaparHTML(registro.modulo || "-")}</td>
                <td>${escaparHTML(registro.accion || "-")}</td>
                <td>${escaparHTML(registro.descripcion || "-")}</td>
                <td>${formatearFecha(registro.fecha)}</td>
                <td>${escaparHTML(registro.ipOrigen || "-")}</td>
            `;

      tabla.appendChild(fila);
    });

    document.getElementById("totalAuditoria").textContent =
      `Total de registros: ${listaAuditoria.length}`;
  }

  // ============================================
  // FILTROS
  // ============================================

  async function aplicarFiltros() {
    const usuario = document
      .getElementById("filtroUsuarioAuditoria")
      .value.trim();

    const modulo = document
      .getElementById("filtroModuloAuditoria")
      .value.trim();

    const accion = document
      .getElementById("filtroAccionAuditoria")
      .value.trim();

    const cantidad = [usuario, modulo, accion].filter(
      (valor) => valor !== "",
    ).length;

    if (cantidad > 1) {
      alert("Aplica un filtro a la vez.");
      return;
    }

    if (usuario) {
      if (!Number.isInteger(Number(usuario)) || Number(usuario) <= 0) {
        alert("Ingresa un ID de usuario válido.");
        return;
      }

      await cargarAuditoria(
        `/auditoria/usuario/${encodeURIComponent(usuario)}`,
      );
    } else if (modulo) {
      await cargarAuditoria(`/auditoria/modulo/${encodeURIComponent(modulo)}`);
    } else if (accion) {
      await cargarAuditoria(`/auditoria/accion/${encodeURIComponent(accion)}`);
    } else {
      await cargarAuditoria();
    }
  }

  // ============================================
  // FORMATO DE FECHA
  // ============================================

  function formatearFecha(fecha) {
    if (!fecha) return "-";

    const valor = new Date(fecha);

    if (Number.isNaN(valor.getTime())) {
      return escaparHTML(fecha);
    }

    return valor.toLocaleString("es-CO");
  }

  // ============================================
  // NAVEGACIÓN
  // ============================================

  document.addEventListener("click", (evento) => {
    const boton = evento.target.closest('.menu-item[data-section="auditoria"]');

    if (boton) {
      cargarAuditoria();
    }
  });
})();
