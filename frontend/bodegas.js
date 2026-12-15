// ============================================
// DROPMARKETCOL - MODULO DE BODEGAS
// ============================================

(() => {
  "use strict";

  let bodegas = [];
  let sedes = [];
  let usuarios = [];
  let bodegaEditando = null;

  const contenedor = document.getElementById("contenidoBodegas");

  // ============================================
  // CARGAR INFORMACION
  // ============================================

  async function cargarBodegas() {
    if (!contenedor) return;

    contenedor.innerHTML = "<p>Cargando bodegas...</p>";

    try {
      const resultados = await Promise.all([
        consumirAPI("/bodegas"),
        consumirAPI("/sedes"),
        consumirAPI("/usuarios"),
      ]);

      bodegas = Array.isArray(resultados[0]) ? resultados[0] : [];
      sedes = Array.isArray(resultados[1]) ? resultados[1] : [];
      usuarios = Array.isArray(resultados[2]) ? resultados[2] : [];

      renderizarBodegas();
    } catch (error) {
      console.error("Error cargando bodegas:", error);

      contenedor.innerHTML = `
                <p>Error al cargar bodegas: ${escaparHTML(error.message)}</p>
                <button id="btnReintentarBodegas" class="btn-primary">
                    Reintentar
                </button>
            `;

      document
        .getElementById("btnReintentarBodegas")
        ?.addEventListener("click", cargarBodegas);
    }
  }

  // ============================================
  // INTERFAZ PRINCIPAL
  // ============================================

  function renderizarBodegas() {
    contenedor.innerHTML = `

            <div class="module-header">
                <div>
                    <h3>Gestión de bodegas</h3>
                    <p>Administra las bodegas de DropMarketCol.</p>
                </div>

                <button class="btn-primary" id="btnNuevaBodega">
                    Nueva bodega
                </button>
            </div>

            <div id="formularioBodega"
                 class="form-container"
                 style="display:none;">

                <h3 id="tituloFormularioBodega">
                    Registrar bodega
                </h3>

                <form id="formBodega">

                    <div class="form-grid">

                        <div class="form-group">
                            <label>Nombre de la bodega</label>
                            <input type="text"
                                   id="bodegaNombre"
                                   maxlength="100"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Ciudad</label>
                            <input type="text"
                                   id="bodegaCiudad"
                                   maxlength="80"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Dirección</label>
                            <input type="text"
                                   id="bodegaDireccion"
                                   maxlength="180"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Capacidad</label>
                            <input type="number"
                                   id="bodegaCapacidad"
                                   min="1"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Sede</label>

                            <select id="bodegaSede" required>
                                <option value="">Seleccionar sede</option>

                                ${sedes
                                  .map(
                                    (s) => `
                                    <option value="${s.id}">
                                        ${escaparHTML(s.nombre)}
                                    </option>
                                `,
                                  )
                                  .join("")}
                            </select>
                        </div>

                        <div class="form-group">
                            <label>Encargado</label>

                            <select id="bodegaEncargado">
                                <option value="">Sin encargado</option>

                                ${usuarios
                                  .map(
                                    (u) => `
                                    <option value="${u.id}">
                                        ${escaparHTML(
                                          u.nombreCompleto ||
                                            u.nombre ||
                                            u.correo ||
                                            "Usuario " + u.id,
                                        )}
                                    </option>
                                `,
                                  )
                                  .join("")}
                            </select>
                        </div>

                        <div class="form-group">
                            <label>Estado</label>

                            <select id="bodegaEstado">
                                <option value="true">Activa</option>
                                <option value="false">Inactiva</option>
                            </select>
                        </div>

                    </div>

                    <div class="form-actions">

                        <button type="submit"
                                class="btn-primary"
                                id="btnGuardarBodega">
                            Guardar bodega
                        </button>

                        <button type="button"
                                class="btn-secondary"
                                id="btnCancelarBodega">
                            Cancelar
                        </button>

                    </div>

                </form>
            </div>

            <div id="mensajeBodegas"></div>

            <div class="table-container">

                <table class="data-table">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Ciudad</th>
                            <th>Dirección</th>
                            <th>Capacidad</th>
                            <th>Sede</th>
                            <th>Encargado</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody id="tablaBodegas"></tbody>

                </table>

            </div>

            <p id="totalBodegas"></p>

            <button class="btn-primary" id="btnActualizarBodegas">
                Actualizar bodegas
            </button>
        `;

    document
      .getElementById("btnNuevaBodega")
      .addEventListener("click", mostrarFormulario);

    document
      .getElementById("btnCancelarBodega")
      .addEventListener("click", cancelarFormulario);

    document
      .getElementById("formBodega")
      .addEventListener("submit", guardarBodega);

    document
      .getElementById("btnActualizarBodegas")
      .addEventListener("click", cargarBodegas);

    mostrarTablaBodegas();
  }

  // ============================================
  // MOSTRAR TABLA
  // ============================================

  function mostrarTablaBodegas() {
    const tabla = document.getElementById("tablaBodegas");

    if (!tabla) return;

    tabla.innerHTML = "";

    if (bodegas.length === 0) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="9">
                        No hay bodegas registradas.
                    </td>
                </tr>
            `;

      document.getElementById("totalBodegas").textContent =
        "Total de bodegas: 0";

      return;
    }

    bodegas.forEach((b) => {
      const fila = document.createElement("tr");

      fila.innerHTML = `
                <td>${escaparHTML(b.id)}</td>

                <td>${escaparHTML(b.nombre)}</td>

                <td>${escaparHTML(b.ciudad)}</td>

                <td>${escaparHTML(b.direccion)}</td>

                <td>${escaparHTML(b.capacidad)}</td>

                <td>${escaparHTML(b.sedeNombre || "-")}</td>

                <td>${escaparHTML(b.encargadoNombre || "-")}</td>

                <td>
                    ${
                      b.estado
                        ? '<span class="badge badge-active">Activa</span>'
                        : '<span class="badge badge-inactive">Inactiva</span>'
                    }
                </td>

                <td>
                    <button class="btn-secondary"
                            data-editar-bodega="${b.id}">
                        Editar
                    </button>

                    <button class="btn-danger"
                            data-eliminar-bodega="${b.id}">
                        Eliminar
                    </button>
                </td>
            `;

      tabla.appendChild(fila);
    });

    document.getElementById("totalBodegas").textContent =
      `Total de bodegas: ${bodegas.length}`;

    tabla.querySelectorAll("[data-editar-bodega]").forEach((boton) => {
      boton.addEventListener("click", () => {
        editarBodega(Number(boton.dataset.editarBodega));
      });
    });

    tabla.querySelectorAll("[data-eliminar-bodega]").forEach((boton) => {
      boton.addEventListener("click", () => {
        eliminarBodega(Number(boton.dataset.eliminarBodega));
      });
    });
  }

  // ============================================
  // MOSTRAR FORMULARIO
  // ============================================

  function mostrarFormulario() {
    bodegaEditando = null;

    document.getElementById("formBodega").reset();

    document.getElementById("tituloFormularioBodega").textContent =
      "Registrar bodega";

    document.getElementById("btnGuardarBodega").textContent = "Guardar bodega";

    document.getElementById("formularioBodega").style.display = "block";

    document
      .getElementById("formularioBodega")
      .scrollIntoView({ behavior: "smooth" });
  }

  // ============================================
  // CANCELAR FORMULARIO
  // ============================================

  function cancelarFormulario() {
    document.getElementById("formularioBodega").style.display = "none";

    document.getElementById("formBodega").reset();

    bodegaEditando = null;
  }

  // ============================================
  // GUARDAR BODEGA
  // ============================================

  async function guardarBodega(evento) {
    evento.preventDefault();

    const nombre = document.getElementById("bodegaNombre").value.trim();
    const ciudad = document.getElementById("bodegaCiudad").value.trim();
    const direccion = document.getElementById("bodegaDireccion").value.trim();

    const capacidad = Number(document.getElementById("bodegaCapacidad").value);

    const sedeId = Number(document.getElementById("bodegaSede").value);

    const encargadoValor = document.getElementById("bodegaEncargado").value;

    const estado = document.getElementById("bodegaEstado").value === "true";

    if (!nombre || !ciudad || !direccion || capacidad <= 0 || !sedeId) {
      alert("Completa todos los campos obligatorios.");
      return;
    }

    const datos = {
      nombre,
      ciudad,
      direccion,
      capacidad,
      encargadoId: encargadoValor ? Number(encargadoValor) : null,
      sedeId,
      estado,
    };

    const boton = document.getElementById("btnGuardarBodega");

    boton.disabled = true;
    boton.textContent = "Guardando...";

    try {
      if (bodegaEditando) {
        await consumirAPI(`/bodegas/${bodegaEditando}`, {
          method: "PUT",
          body: JSON.stringify(datos),
        });
      } else {
        await consumirAPI("/bodegas", {
          method: "POST",
          body: JSON.stringify(datos),
        });
      }

      alert(
        bodegaEditando
          ? "Bodega actualizada correctamente."
          : "Bodega registrada correctamente.",
      );

      cancelarFormulario();

      await cargarBodegas();
    } catch (error) {
      console.error(error);
      alert("Error al guardar bodega: " + error.message);
    } finally {
      boton.disabled = false;
      boton.textContent = "Guardar bodega";
    }
  }

  // ============================================
  // EDITAR BODEGA
  // ============================================

  function editarBodega(id) {
    const bodega = bodegas.find((b) => Number(b.id) === id);

    if (!bodega) return;

    bodegaEditando = id;

    document.getElementById("bodegaNombre").value = bodega.nombre || "";
    document.getElementById("bodegaCiudad").value = bodega.ciudad || "";
    document.getElementById("bodegaDireccion").value = bodega.direccion || "";
    document.getElementById("bodegaCapacidad").value = bodega.capacidad || "";

    document.getElementById("bodegaSede").value = bodega.sedeId || "";

    document.getElementById("bodegaEncargado").value = bodega.encargadoId || "";

    document.getElementById("bodegaEstado").value = String(bodega.estado);

    document.getElementById("tituloFormularioBodega").textContent =
      "Editar bodega";

    document.getElementById("btnGuardarBodega").textContent =
      "Actualizar bodega";

    document.getElementById("formularioBodega").style.display = "block";

    document
      .getElementById("formularioBodega")
      .scrollIntoView({ behavior: "smooth" });
  }

  // ============================================
  // ELIMINAR BODEGA
  // ============================================

  async function eliminarBodega(id) {
    const confirmar = confirm("¿Estás seguro de eliminar esta bodega?");

    if (!confirmar) return;

    try {
      await consumirAPI(`/bodegas/${id}`, {
        method: "DELETE",
      });

      alert("Bodega eliminada correctamente.");

      await cargarBodegas();
    } catch (error) {
      console.error(error);

      alert("No fue posible eliminar la bodega: " + error.message);
    }
  }

  // ============================================
  // NAVEGACIÓN
  // ============================================

  document.addEventListener("click", (evento) => {
    const boton = evento.target.closest('.menu-item[data-section="bodegas"]');

    if (boton) {
      cargarBodegas();
    }
  });
})();
