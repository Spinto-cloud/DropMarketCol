// ============================================
// DROPMARKETCOL - MODULO DE PROVEEDORES
// ============================================

(() => {
  "use strict";

  let listaProveedores = [];
  let proveedorEditando = null;

  const contenedor = document.getElementById("contenidoProveedores");

  // ============================================
  // CARGAR PROVEEDORES
  // ============================================

  async function cargarProveedores() {
    if (!contenedor) return;

    contenedor.innerHTML = "<p>Cargando proveedores...</p>";

    try {
      const respuesta = await consumirAPI("/proveedores");

      listaProveedores = Array.isArray(respuesta) ? respuesta : [];

      renderizarProveedores();
    } catch (error) {
      console.error("Error cargando proveedores:", error);

      contenedor.innerHTML = `
                <p>Error al cargar proveedores: ${escaparHTML(error.message)}</p>
                <button class="btn-primary" id="btnReintentarProveedores">
                    Reintentar
                </button>
            `;

      document
        .getElementById("btnReintentarProveedores")
        ?.addEventListener("click", cargarProveedores);
    }
  }

  // ============================================
  // INTERFAZ PRINCIPAL
  // ============================================

  function renderizarProveedores() {
    contenedor.innerHTML = `

            <div class="module-header">
                <div>
                    <h3>Gestión de proveedores</h3>
                    <p>Administra los proveedores de DropMarketCol.</p>
                </div>

                <button class="btn-primary" id="btnNuevoProveedor">
                    Nuevo proveedor
                </button>
            </div>

            <div id="formularioProveedor"
                 class="form-container"
                 style="display:none;">

                <h3 id="tituloFormularioProveedor">
                    Registrar proveedor
                </h3>

                <form id="formProveedor">

                    <div class="form-grid">

                        <div class="form-group">
                            <label>Razón social</label>
                            <input
                                type="text"
                                id="proveedorRazonSocial"
                                maxlength="150"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>NIT</label>
                            <input
                                type="text"
                                id="proveedorNit"
                                maxlength="30"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Persona de contacto</label>
                            <input
                                type="text"
                                id="proveedorContacto"
                                maxlength="100"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Correo electrónico</label>
                            <input
                                type="email"
                                id="proveedorCorreo"
                                maxlength="120"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Teléfono</label>
                            <input
                                type="tel"
                                id="proveedorTelefono"
                                maxlength="30"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Ciudad</label>
                            <input
                                type="text"
                                id="proveedorCiudad"
                                maxlength="80"
                                required
                            >
                        </div>

                        <div class="form-group form-full">
                            <label>Dirección</label>
                            <input
                                type="text"
                                id="proveedorDireccion"
                                maxlength="180"
                                required
                            >
                        </div>

                        <div class="form-group">
                            <label>Estado</label>
                            <select id="proveedorEstado" required>
                                <option value="true">Activo</option>
                                <option value="false">Inactivo</option>
                            </select>
                        </div>

                    </div>

                    <div class="form-actions">

                        <button
                            type="submit"
                            class="btn-primary"
                            id="btnGuardarProveedor"
                        >
                            Guardar proveedor
                        </button>

                        <button
                            type="button"
                            class="btn-secondary"
                            id="btnCancelarProveedor"
                        >
                            Cancelar
                        </button>

                    </div>

                </form>
            </div>

            <div class="table-container">

                <table class="data-table">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Razón social</th>
                            <th>NIT</th>
                            <th>Contacto</th>
                            <th>Correo</th>
                            <th>Teléfono</th>
                            <th>Ciudad</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody id="tablaProveedores"></tbody>

                </table>

            </div>

            <p id="totalProveedores"></p>

            <button
                class="btn-primary"
                id="btnActualizarProveedores"
            >
                Actualizar proveedores
            </button>
        `;

    document
      .getElementById("btnNuevoProveedor")
      .addEventListener("click", mostrarFormulario);

    document
      .getElementById("btnCancelarProveedor")
      .addEventListener("click", cancelarFormulario);

    document
      .getElementById("formProveedor")
      .addEventListener("submit", guardarProveedor);

    document
      .getElementById("btnActualizarProveedores")
      .addEventListener("click", cargarProveedores);

    mostrarTablaProveedores();
  }

  // ============================================
  // MOSTRAR TABLA
  // ============================================

  function mostrarTablaProveedores() {
    const tabla = document.getElementById("tablaProveedores");

    if (!tabla) return;

    tabla.innerHTML = "";

    if (listaProveedores.length === 0) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="9">
                        No hay proveedores registrados.
                    </td>
                </tr>
            `;

      document.getElementById("totalProveedores").textContent =
        "Total de proveedores: 0";

      return;
    }

    listaProveedores.forEach((proveedor) => {
      const fila = document.createElement("tr");

      fila.innerHTML = `
                <td>${escaparHTML(proveedor.id)}</td>
                <td>${escaparHTML(proveedor.razonSocial || "-")}</td>
                <td>${escaparHTML(proveedor.nit || "-")}</td>
                <td>${escaparHTML(proveedor.contacto || "-")}</td>
                <td>${escaparHTML(proveedor.correo || "-")}</td>
                <td>${escaparHTML(proveedor.telefono || "-")}</td>
                <td>${escaparHTML(proveedor.ciudad || "-")}</td>

                <td>
                    ${
                      proveedor.estado
                        ? '<span class="badge badge-active">Activo</span>'
                        : '<span class="badge badge-inactive">Inactivo</span>'
                    }
                </td>

                <td>
                    <button
                        class="btn-secondary"
                        data-editar-proveedor="${proveedor.id}"
                    >
                        Editar
                    </button>

                    <button
                        class="btn-danger"
                        data-eliminar-proveedor="${proveedor.id}"
                    >
                        Eliminar
                    </button>
                </td>
            `;

      tabla.appendChild(fila);
    });

    document.getElementById("totalProveedores").textContent =
      `Total de proveedores: ${listaProveedores.length}`;

    tabla.querySelectorAll("[data-editar-proveedor]").forEach((boton) => {
      boton.addEventListener("click", () => {
        editarProveedor(Number(boton.dataset.editarProveedor));
      });
    });

    tabla.querySelectorAll("[data-eliminar-proveedor]").forEach((boton) => {
      boton.addEventListener("click", () => {
        eliminarProveedor(Number(boton.dataset.eliminarProveedor));
      });
    });
  }

  // ============================================
  // MOSTRAR FORMULARIO
  // ============================================

  function mostrarFormulario() {
    proveedorEditando = null;

    document.getElementById("formProveedor").reset();

    document.getElementById("tituloFormularioProveedor").textContent =
      "Registrar proveedor";

    document.getElementById("btnGuardarProveedor").textContent =
      "Guardar proveedor";

    document.getElementById("formularioProveedor").style.display = "block";

    document
      .getElementById("formularioProveedor")
      .scrollIntoView({ behavior: "smooth" });
  }

  // ============================================
  // CANCELAR FORMULARIO
  // ============================================

  function cancelarFormulario() {
    document.getElementById("formularioProveedor").style.display = "none";

    document.getElementById("formProveedor").reset();

    proveedorEditando = null;
  }

  // ============================================
  // GUARDAR PROVEEDOR
  // ============================================

  async function guardarProveedor(evento) {
    evento.preventDefault();

    const datos = {
      razonSocial: document.getElementById("proveedorRazonSocial").value.trim(),
      nit: document.getElementById("proveedorNit").value.trim(),
      contacto: document.getElementById("proveedorContacto").value.trim(),
      correo: document.getElementById("proveedorCorreo").value.trim(),
      telefono: document.getElementById("proveedorTelefono").value.trim(),
      direccion: document.getElementById("proveedorDireccion").value.trim(),
      ciudad: document.getElementById("proveedorCiudad").value.trim(),
      estado: document.getElementById("proveedorEstado").value === "true",
    };

    if (
      !datos.razonSocial ||
      !datos.nit ||
      !datos.contacto ||
      !datos.correo ||
      !datos.telefono ||
      !datos.direccion ||
      !datos.ciudad
    ) {
      alert("Completa todos los campos obligatorios.");
      return;
    }

    const boton = document.getElementById("btnGuardarProveedor");

    boton.disabled = true;
    boton.textContent = "Guardando...";

    try {
      if (proveedorEditando !== null) {
        await consumirAPI(`/proveedores/${proveedorEditando}`, {
          method: "PUT",
          body: JSON.stringify(datos),
        });

        alert("Proveedor actualizado correctamente.");
      } else {
        await consumirAPI("/proveedores", {
          method: "POST",
          body: JSON.stringify(datos),
        });

        alert("Proveedor registrado correctamente.");
      }

      cancelarFormulario();

      await cargarProveedores();
    } catch (error) {
      console.error("Error al guardar proveedor:", error);

      alert("No fue posible guardar el proveedor: " + error.message);
    } finally {
      boton.disabled = false;
      boton.textContent = "Guardar proveedor";
    }
  }

  // ============================================
  // EDITAR PROVEEDOR
  // ============================================

  function editarProveedor(id) {
    const proveedor = listaProveedores.find(
      (elemento) => Number(elemento.id) === id,
    );

    if (!proveedor) return;

    proveedorEditando = id;

    document.getElementById("proveedorRazonSocial").value =
      proveedor.razonSocial || "";

    document.getElementById("proveedorNit").value = proveedor.nit || "";

    document.getElementById("proveedorContacto").value =
      proveedor.contacto || "";

    document.getElementById("proveedorCorreo").value = proveedor.correo || "";

    document.getElementById("proveedorTelefono").value =
      proveedor.telefono || "";

    document.getElementById("proveedorDireccion").value =
      proveedor.direccion || "";

    document.getElementById("proveedorCiudad").value = proveedor.ciudad || "";

    document.getElementById("proveedorEstado").value = String(proveedor.estado);

    document.getElementById("tituloFormularioProveedor").textContent =
      "Editar proveedor";

    document.getElementById("btnGuardarProveedor").textContent =
      "Actualizar proveedor";

    document.getElementById("formularioProveedor").style.display = "block";

    document
      .getElementById("formularioProveedor")
      .scrollIntoView({ behavior: "smooth" });
  }

  // ============================================
  // ELIMINAR PROVEEDOR
  // ============================================

  async function eliminarProveedor(id) {
    const proveedor = listaProveedores.find(
      (elemento) => Number(elemento.id) === id,
    );

    if (!proveedor) return;

    const confirmar = confirm(
      `¿Estás seguro de eliminar al proveedor "${proveedor.razonSocial}"?`,
    );

    if (!confirmar) return;

    try {
      await consumirAPI(`/proveedores/${id}`, {
        method: "DELETE",
      });

      alert("Proveedor eliminado correctamente.");

      await cargarProveedores();
    } catch (error) {
      console.error("Error al eliminar proveedor:", error);

      alert("No fue posible eliminar el proveedor: " + error.message);
    }
  }

  // ============================================
  // NAVEGACIÓN
  // ============================================

  document.addEventListener("click", (evento) => {
    const boton = evento.target.closest(
      '.menu-item[data-section="proveedores"]',
    );

    if (boton) {
      cargarProveedores();
    }
  });
})();
