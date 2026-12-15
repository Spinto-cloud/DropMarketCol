// ============================================
// DROPMARKETCOL - MODULO DE SEDES
// ============================================

(() => {
  "use strict";

  let listaSedes = [];
  let sedeEditando = null;

  const contenedor = document.getElementById("contenidoSedes");

  // ============================================
  // CARGAR SEDES
  // ============================================

  async function cargarSedes() {
    if (!contenedor) return;

    contenedor.innerHTML = "<p>Cargando sedes...</p>";

    try {
      const respuesta = await consumirAPI("/sedes");

      listaSedes = Array.isArray(respuesta) ? respuesta : [];

      renderizarSedes();
    } catch (error) {
      console.error("Error al cargar sedes:", error);

      contenedor.innerHTML = `
                <p>Error al cargar las sedes: ${escaparHTML(error.message)}</p>
                <button class="btn-primary" id="btnReintentarSedes">
                    Reintentar
                </button>
            `;

      document
        .getElementById("btnReintentarSedes")
        ?.addEventListener("click", cargarSedes);
    }
  }

  // ============================================
  // INTERFAZ PRINCIPAL
  // ============================================

  function renderizarSedes() {
    contenedor.innerHTML = `

            <div class="module-header">
                <div>
                    <h3>Gestión de sedes</h3>
                    <p>Administra las sedes de DropMarketCol.</p>
                </div>

                <button class="btn-primary" id="btnNuevaSede">
                    Nueva sede
                </button>
            </div>

            <div id="formularioSede"
                 class="form-container"
                 style="display:none;">

                <h3 id="tituloFormularioSede">
                    Registrar sede
                </h3>

                <form id="formSede">

                    <div class="form-grid">

                        <div class="form-group">
                            <label>Nombre de la sede</label>
                            <input
                                type="text"
                                id="sedeNombre"
                                maxlength="100"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Ciudad</label>
                            <input
                                type="text"
                                id="sedeCiudad"
                                maxlength="80"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Dirección</label>
                            <input
                                type="text"
                                id="sedeDireccion"
                                maxlength="180"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Teléfono</label>
                            <input
                                type="tel"
                                id="sedeTelefono"
                                maxlength="20"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Estado</label>
                            <select id="sedeEstado" required>
                                <option value="true">Activa</option>
                                <option value="false">Inactiva</option>
                            </select>
                        </div>

                    </div>

                    <div class="form-actions">

                        <button
                            type="submit"
                            class="btn-primary"
                            id="btnGuardarSede"
                        >
                            Guardar sede
                        </button>

                        <button
                            type="button"
                            class="btn-secondary"
                            id="btnCancelarSede"
                        >
                            Cancelar
                        </button>

                    </div>

                </form>
            </div>

            <div id="mensajeSedes"></div>

            <div class="table-container">

                <table class="data-table">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Ciudad</th>
                            <th>Dirección</th>
                            <th>Teléfono</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody id="tablaSedes"></tbody>

                </table>

            </div>

            <p id="totalSedes"></p>

            <button
                class="btn-primary"
                id="btnActualizarSedes"
            >
                Actualizar sedes
            </button>
        `;

    document
      .getElementById("btnNuevaSede")
      .addEventListener("click", mostrarFormulario);

    document
      .getElementById("btnCancelarSede")
      .addEventListener("click", cancelarFormulario);

    document.getElementById("formSede").addEventListener("submit", guardarSede);

    document
      .getElementById("btnActualizarSedes")
      .addEventListener("click", cargarSedes);

    mostrarTablaSedes();
  }

  // ============================================
  // MOSTRAR TABLA
  // ============================================

  function mostrarTablaSedes() {
    const tabla = document.getElementById("tablaSedes");

    if (!tabla) return;

    tabla.innerHTML = "";

    if (listaSedes.length === 0) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="7">
                        No hay sedes registradas.
                    </td>
                </tr>
            `;

      document.getElementById("totalSedes").textContent = "Total de sedes: 0";

      return;
    }

    listaSedes.forEach((sede) => {
      const fila = document.createElement("tr");

      fila.innerHTML = `
                <td>${escaparHTML(sede.id)}</td>

                <td>${escaparHTML(sede.nombre || "-")}</td>

                <td>${escaparHTML(sede.ciudad || "-")}</td>

                <td>${escaparHTML(sede.direccion || "-")}</td>

                <td>${escaparHTML(sede.telefono || "-")}</td>

                <td>
                    ${
                      sede.estado
                        ? '<span class="badge badge-active">Activa</span>'
                        : '<span class="badge badge-inactive">Inactiva</span>'
                    }
                </td>

                <td>
                    <button
                        class="btn-secondary"
                        data-editar-sede="${sede.id}"
                    >
                        Editar
                    </button>

                    <button
                        class="btn-danger"
                        data-eliminar-sede="${sede.id}"
                    >
                        Eliminar
                    </button>
                </td>
            `;

      tabla.appendChild(fila);
    });

    document.getElementById("totalSedes").textContent =
      `Total de sedes: ${listaSedes.length}`;

    tabla.querySelectorAll("[data-editar-sede]").forEach((boton) => {
      boton.addEventListener("click", () => {
        editarSede(Number(boton.dataset.editarSede));
      });
    });

    tabla.querySelectorAll("[data-eliminar-sede]").forEach((boton) => {
      boton.addEventListener("click", () => {
        eliminarSede(Number(boton.dataset.eliminarSede));
      });
    });
  }

  // ============================================
  // MOSTRAR FORMULARIO
  // ============================================

  function mostrarFormulario() {
    sedeEditando = null;

    document.getElementById("formSede").reset();

    document.getElementById("tituloFormularioSede").textContent =
      "Registrar sede";

    document.getElementById("btnGuardarSede").textContent = "Guardar sede";

    document.getElementById("formularioSede").style.display = "block";

    document
      .getElementById("formularioSede")
      .scrollIntoView({ behavior: "smooth" });
  }

  // ============================================
  // CANCELAR FORMULARIO
  // ============================================

  function cancelarFormulario() {
    document.getElementById("formularioSede").style.display = "none";

    document.getElementById("formSede").reset();

    sedeEditando = null;
  }

  // ============================================
  // GUARDAR SEDE
  // ============================================

  async function guardarSede(evento) {
    evento.preventDefault();

    const datos = {
      nombre: document.getElementById("sedeNombre").value.trim(),
      ciudad: document.getElementById("sedeCiudad").value.trim(),
      direccion: document.getElementById("sedeDireccion").value.trim(),
      telefono: document.getElementById("sedeTelefono").value.trim(),
      estado: document.getElementById("sedeEstado").value === "true",
    };

    if (!datos.nombre || !datos.ciudad || !datos.direccion || !datos.telefono) {
      alert("Completa todos los campos obligatorios.");
      return;
    }

    const boton = document.getElementById("btnGuardarSede");

    boton.disabled = true;
    boton.textContent = "Guardando...";

    try {
      if (sedeEditando !== null) {
        await consumirAPI(`/sedes/${sedeEditando}`, {
          method: "PUT",
          body: JSON.stringify(datos),
        });

        alert("Sede actualizada correctamente.");
      } else {
        await consumirAPI("/sedes", {
          method: "POST",
          body: JSON.stringify(datos),
        });

        alert("Sede registrada correctamente.");
      }

      cancelarFormulario();

      await cargarSedes();
    } catch (error) {
      console.error("Error al guardar sede:", error);

      alert("No fue posible guardar la sede: " + error.message);
    } finally {
      boton.disabled = false;
      boton.textContent = "Guardar sede";
    }
  }

  // ============================================
  // EDITAR SEDE
  // ============================================

  function editarSede(id) {
    const sede = listaSedes.find((elemento) => Number(elemento.id) === id);

    if (!sede) return;

    sedeEditando = id;

    document.getElementById("sedeNombre").value = sede.nombre || "";

    document.getElementById("sedeCiudad").value = sede.ciudad || "";

    document.getElementById("sedeDireccion").value = sede.direccion || "";

    document.getElementById("sedeTelefono").value = sede.telefono || "";

    document.getElementById("sedeEstado").value = String(sede.estado);

    document.getElementById("tituloFormularioSede").textContent = "Editar sede";

    document.getElementById("btnGuardarSede").textContent = "Actualizar sede";

    document.getElementById("formularioSede").style.display = "block";

    document
      .getElementById("formularioSede")
      .scrollIntoView({ behavior: "smooth" });
  }

  // ============================================
  // ELIMINAR SEDE
  // ============================================

  async function eliminarSede(id) {
    const sede = listaSedes.find((elemento) => Number(elemento.id) === id);

    if (!sede) return;

    const confirmar = confirm(
      `¿Estás seguro de eliminar la sede "${sede.nombre}"?`,
    );

    if (!confirmar) return;

    try {
      await consumirAPI(`/sedes/${id}`, {
        method: "DELETE",
      });

      alert("Sede eliminada correctamente.");

      await cargarSedes();
    } catch (error) {
      console.error("Error al eliminar sede:", error);

      alert("No fue posible eliminar la sede: " + error.message);
    }
  }

  // ============================================
  // NAVEGACION
  // ============================================

  document.addEventListener("click", (evento) => {
    const boton = evento.target.closest('.menu-item[data-section="sedes"]');

    if (boton) {
      cargarSedes();
    }
  });
})();
