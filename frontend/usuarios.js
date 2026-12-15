// ============================================
// DROPMARKETCOL - MODULO DE USUARIOS
// ============================================

(() => {
  "use strict";

  let listaUsuarios = [];
  let listaSedes = [];
  let mostrarPendientes = false;

  const contenedor = document.getElementById("contenidoUsuarios");

  // ============================================
  // CARGAR USUARIOS Y SEDES
  // ============================================

  async function cargarUsuarios() {
    if (!contenedor) return;

    contenedor.innerHTML = "<p>Cargando usuarios...</p>";

    try {
      const [usuarios, sedes] = await Promise.all([
        consumirAPI(mostrarPendientes ? "/usuarios/pendientes" : "/usuarios"),
        consumirAPI("/sedes"),
      ]);

      listaUsuarios = Array.isArray(usuarios) ? usuarios : [];
      listaSedes = Array.isArray(sedes) ? sedes : [];

      renderizarUsuarios();
    } catch (error) {
      console.error("Error cargando usuarios:", error);

      contenedor.innerHTML = `
                <p>Error al cargar usuarios: ${escaparHTML(error.message)}</p>
                <button class="btn-primary" id="btnReintentarUsuarios">
                    Reintentar
                </button>
            `;

      document
        .getElementById("btnReintentarUsuarios")
        ?.addEventListener("click", cargarUsuarios);
    }
  }

  // ============================================
  // INTERFAZ PRINCIPAL
  // ============================================

  function renderizarUsuarios() {
    contenedor.innerHTML = `
            <div class="module-header">
                <div>
                    <h3>Gestión de usuarios</h3>
                    <p>Administra empleados y solicitudes de registro.</p>
                </div>

                <button class="btn-primary" id="btnNuevoUsuario">
                    Registrar usuario
                </button>
            </div>

            <div class="form-actions" style="margin-bottom:20px;">
                <button class="btn-secondary" id="btnTodosUsuarios">
                    Todos los usuarios
                </button>

                <button class="btn-secondary" id="btnPendientesUsuarios">
                    Solicitudes pendientes
                </button>

                <button class="btn-primary" id="btnActualizarUsuarios">
                    Actualizar
                </button>
            </div>

            <div id="formularioUsuario"
                 class="form-container"
                 style="display:none;">

                <h3>Registrar empleado</h3>

                <form id="formUsuario">
                    <div class="form-grid">

                        <div class="form-group">
                            <label>Nombre completo</label>
                            <input type="text"
                                   id="usuarioNombre"
                                   required
                                   maxlength="120">
                        </div>

                        <div class="form-group">
                            <label>Correo electrónico</label>
                            <input type="email"
                                   id="usuarioCorreo"
                                   required
                                   maxlength="150">
                        </div>

                        <div class="form-group">
                            <label>Contraseña</label>
                            <input type="password"
                                   id="usuarioPassword"
                                   required
                                   minlength="6">
                        </div>

                        <div class="form-group">
                            <label>Sede asignada</label>
                            <select id="usuarioSede" required>
                                <option value="">Seleccionar sede</option>

                                ${listaSedes
                                  .map(
                                    (sede) => `
                                    <option value="${sede.id}">
                                        ${escaparHTML(sede.nombre)}
                                    </option>
                                `,
                                  )
                                  .join("")}
                            </select>
                        </div>

                    </div>

                    <div class="form-actions">
                        <button type="submit"
                                class="btn-primary"
                                id="btnGuardarUsuario">
                            Registrar usuario
                        </button>

                        <button type="button"
                                class="btn-secondary"
                                id="btnCancelarUsuario">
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
                            <th>Nombre</th>
                            <th>Correo</th>
                            <th>Rol</th>
                            <th>Sede</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody id="tablaUsuarios"></tbody>
                </table>
            </div>

            <p id="totalUsuarios"></p>
        `;

    document
      .getElementById("btnNuevoUsuario")
      .addEventListener("click", mostrarFormulario);

    document
      .getElementById("btnCancelarUsuario")
      .addEventListener("click", cancelarFormulario);

    document
      .getElementById("formUsuario")
      .addEventListener("submit", registrarUsuario);

    document
      .getElementById("btnTodosUsuarios")
      .addEventListener("click", () => {
        mostrarPendientes = false;
        cargarUsuarios();
      });

    document
      .getElementById("btnPendientesUsuarios")
      .addEventListener("click", () => {
        mostrarPendientes = true;
        cargarUsuarios();
      });

    document
      .getElementById("btnActualizarUsuarios")
      .addEventListener("click", cargarUsuarios);

    mostrarTablaUsuarios();
  }

  // ============================================
  // TABLA DE USUARIOS
  // ============================================

  function mostrarTablaUsuarios() {
    const tabla = document.getElementById("tablaUsuarios");

    if (!tabla) return;

    tabla.innerHTML = "";

    if (listaUsuarios.length === 0) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="7">
                        No hay usuarios para mostrar.
                    </td>
                </tr>
            `;

      document.getElementById("totalUsuarios").textContent =
        "Total de usuarios: 0";

      return;
    }

    listaUsuarios.forEach((usuario) => {
      const fila = document.createElement("tr");

      const estado = String(usuario.estado || "").toUpperCase();

      let acciones = "-";

      if (estado === "PENDIENTE") {
        acciones = `
                    <button class="btn-primary"
                            data-aprobar="${usuario.id}">
                        Aprobar
                    </button>

                    <button class="btn-danger"
                            data-rechazar="${usuario.id}">
                        Rechazar
                    </button>
                `;
      }

      fila.innerHTML = `
                <td>${escaparHTML(usuario.id)}</td>

                <td>${escaparHTML(usuario.nombre || "-")}</td>

                <td>${escaparHTML(usuario.correo || "-")}</td>

                <td>${escaparHTML(usuario.rol || "-")}</td>

                <td>${escaparHTML(usuario.sede || "-")}</td>

                <td>
                    <span class="badge ${
                      estado === "ACTIVO" ? "badge-active" : "badge-inactive"
                    }">
                        ${escaparHTML(usuario.estado || "-")}
                    </span>
                </td>

                <td>${acciones}</td>
            `;

      tabla.appendChild(fila);
    });

    document.getElementById("totalUsuarios").textContent =
      `Total de usuarios: ${listaUsuarios.length}`;

    tabla.querySelectorAll("[data-aprobar]").forEach((boton) => {
      boton.addEventListener("click", () => {
        gestionarAprobacion(Number(boton.dataset.aprobar), true);
      });
    });

    tabla.querySelectorAll("[data-rechazar]").forEach((boton) => {
      boton.addEventListener("click", () => {
        gestionarAprobacion(Number(boton.dataset.rechazar), false);
      });
    });
  }

  // ============================================
  // FORMULARIO
  // ============================================

  function mostrarFormulario() {
    document.getElementById("formUsuario").reset();

    document.getElementById("formularioUsuario").style.display = "block";

    document
      .getElementById("formularioUsuario")
      .scrollIntoView({ behavior: "smooth" });
  }

  function cancelarFormulario() {
    document.getElementById("formularioUsuario").style.display = "none";

    document.getElementById("formUsuario").reset();
  }

  // ============================================
  // REGISTRAR USUARIO
  // ============================================

  async function registrarUsuario(evento) {
    evento.preventDefault();

    const datos = {
      nombre: document.getElementById("usuarioNombre").value.trim(),
      correo: document.getElementById("usuarioCorreo").value.trim(),
      password: document.getElementById("usuarioPassword").value,
      sedeId: Number(document.getElementById("usuarioSede").value),
    };

    if (!datos.nombre || !datos.correo || !datos.password || !datos.sedeId) {
      alert("Completa todos los campos.");
      return;
    }

    const boton = document.getElementById("btnGuardarUsuario");

    boton.disabled = true;
    boton.textContent = "Registrando...";

    try {
      await consumirAPI("/usuarios/registro", {
        method: "POST",
        body: JSON.stringify(datos),
      });

      alert(
        "Usuario registrado correctamente. " +
          "La cuenta queda pendiente de aprobación.",
      );

      cancelarFormulario();

      mostrarPendientes = false;
      await cargarUsuarios();
    } catch (error) {
      console.error("Error registrando usuario:", error);

      alert("No fue posible registrar el usuario: " + error.message);
    } finally {
      boton.disabled = false;
      boton.textContent = "Registrar usuario";
    }
  }

  // ============================================
  // APROBAR O RECHAZAR USUARIO
  // ============================================

  async function gestionarAprobacion(id, aprobado) {
    const accion = aprobado ? "aprobar" : "rechazar";

    const confirmar = confirm(`¿Estás seguro de ${accion} esta solicitud?`);

    if (!confirmar) return;

    try {
      await consumirAPI(`/usuarios/${id}/aprobacion`, {
        method: "PATCH",
        body: JSON.stringify({
          aprobado: aprobado,
        }),
      });

      alert(
        aprobado
          ? "Usuario aprobado correctamente."
          : "Solicitud rechazada correctamente.",
      );

      await cargarUsuarios();
    } catch (error) {
      console.error("Error al gestionar usuario:", error);

      alert("No fue posible procesar la solicitud: " + error.message);
    }
  }

  // ============================================
  // NAVEGACIÓN
  // ============================================

  document.addEventListener("click", (evento) => {
    const boton = evento.target.closest('.menu-item[data-section="usuarios"]');

    if (boton) {
      mostrarPendientes = false;
      cargarUsuarios();
    }
  });
})();
