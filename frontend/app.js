// ========================================
// CONFIGURACIÓN GENERAL
// ========================================

const API_BASE_URL = "http://localhost:8080/api";

const TOKEN_KEY = "dropmarketcol_token";
const USUARIO_KEY = "dropmarketcol_usuario";

// ========================================
// AUTENTICACIÓN JWT
// ========================================

function obtenerToken() {
  return sessionStorage.getItem(TOKEN_KEY);
}

function obtenerUsuarioActual() {
  const usuario = sessionStorage.getItem(USUARIO_KEY);

  try {
    return usuario ? JSON.parse(usuario) : null;
  } catch (error) {
    return null;
  }
}

function actualizarInformacionUsuario() {
  const usuario = obtenerUsuarioActual();

  const nombreElemento = elemento("nombreUsuarioActual");
  const avatarElemento = document.querySelector(".user-avatar");

  if (nombreElemento) {
    nombreElemento.textContent = usuario?.nombre || "Usuario";
  }

  if (avatarElemento) {
    avatarElemento.textContent = (usuario?.nombre || "U")
      .charAt(0)
      .toUpperCase();
  }
}

function cerrarSesion() {
  sessionStorage.removeItem(TOKEN_KEY);
  sessionStorage.removeItem(USUARIO_KEY);
}

async function iniciarSesion() {
  const correo = prompt("Ingresa tu correo de usuario:");

  if (!correo) {
    throw new Error("Debes ingresar tu correo para iniciar sesión.");
  }

  const password = prompt("Ingresa tu contraseña:");

  if (!password) {
    throw new Error("Debes ingresar tu contraseña.");
  }

  const respuesta = await fetch(`${API_BASE_URL}/auth/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
    },
    body: JSON.stringify({
      correo: correo.trim(),
      password,
    }),
  });

  const datos = await respuesta.json().catch(() => ({}));

  if (!respuesta.ok) {
    throw new Error(
      datos.mensaje ||
        datos.message ||
        (respuesta.status === 401
          ? "Correo o contraseña incorrectos."
          : `No fue posible iniciar sesión. Error HTTP ${respuesta.status}.`),
    );
  }

  if (!datos.token) {
    throw new Error("El servidor no devolvió un token de autenticación.");
  }

  sessionStorage.setItem(TOKEN_KEY, datos.token);

  sessionStorage.setItem(
    USUARIO_KEY,
    JSON.stringify({
      id: datos.usuarioId,
      nombre: datos.nombre,
      correo: datos.correo,
      rol: datos.rol,
      estado: datos.estado,
    }),
  );

  actualizarInformacionUsuario();

  alert(`Bienvenido(a), ${datos.nombre}. Sesión iniciada correctamente.`);

  return datos.token;
}

async function obtenerTokenValido() {
  const tokenExistente = obtenerToken();

  if (tokenExistente) {
    return tokenExistente;
  }

  return await iniciarSesion();
}

// ========================================
// CONSUMO GENERAL DE API CON JWT
// ========================================

async function consumirAPI(endpoint, opciones = {}) {
  const token = await obtenerTokenValido();

  const respuesta = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...opciones,
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
      Accept: "application/json",
      ...(opciones.headers || {}),
    },
  });

  if (respuesta.status === 401) {
    cerrarSesion();

    throw new Error(
      "Tu sesión expiró o el token no es válido. Vuelve a iniciar sesión.",
    );
  }

  if (!respuesta.ok) {
    const detalle = await respuesta.text();
    let mensaje = detalle;

    try {
      const datosError = JSON.parse(detalle);

      mensaje =
        datosError.mensaje || datosError.message || datosError.error || detalle;
    } catch (_) {
      // La respuesta no contiene JSON.
    }

    throw new Error(mensaje || `Error HTTP ${respuesta.status}`);
  }

  if (respuesta.status === 204) return null;

  const texto = await respuesta.text();

  return texto ? JSON.parse(texto) : null;
}

// ========================================
// FUNCIONES AUXILIARES
// ========================================

function elemento(id) {
  return document.getElementById(id);
}

function formatoMoneda(valor) {
  return new Intl.NumberFormat("es-CO", {
    style: "currency",
    currency: "COP",
    maximumFractionDigits: 0,
  }).format(valor || 0);
}

function escaparHTML(valor) {
  return String(valor ?? "").replace(/[&<>"']/g, (caracter) => {
    const caracteres = {
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      '"': "&quot;",
      "'": "&#039;",
    };

    return caracteres[caracter];
  });
}

function mostrarMensaje(id, texto, tipo = "exito") {
  const contenedor = elemento(id);

  if (!contenedor) return;

  contenedor.textContent = texto;

  contenedor.className = tipo === "error" ? "mensaje-error" : "mensaje-exito";
}

function mostrarError(id, error) {
  console.error(error);

  mostrarMensaje(id, error.message, "error");
}

function obtenerLista(datos) {
  if (Array.isArray(datos)) return datos;

  if (datos && Array.isArray(datos.content)) return datos.content;

  return [];
}

// ========================================
// NOMBRES DE LAS SECCIONES
// ========================================

const nombresSecciones = {
  dashboard: "Dashboard",
  productos: "Productos",
  categorias: "Categorías",
  clientes: "Clientes",
  pedidos: "Pedidos y ventas",
  pagos: "Pagos",
  inventario: "Inventario",
  movimientos: "Movimientos",
  bodegas: "Bodegas",
  sedes: "Sedes",
  proveedores: "Proveedores",
  usuarios: "Usuarios",
  auditoria: "Auditoría",
};

// ========================================
// NAVEGACIÓN
// ========================================

document.querySelectorAll(".menu-item").forEach((boton) => {
  boton.addEventListener("click", async () => {
    const seleccion = boton.dataset.section;

    document.querySelectorAll(".menu-item").forEach((item) => {
      item.classList.remove("active");
    });

    boton.classList.add("active");

    document.querySelectorAll(".page-section").forEach((seccion) => {
      seccion.classList.remove("active");
    });

    const seccion = elemento(seleccion);

    if (seccion) {
      seccion.classList.add("active");
    }

    const titulo = elemento("pageTitle");

    if (titulo) {
      titulo.textContent = nombresSecciones[seleccion] || seleccion;
    }

    try {
      if (seleccion === "dashboard") await consultarDashboard();
      if (seleccion === "productos") await cargarProductos();
      if (seleccion === "categorias") await cargarCategorias();
      if (seleccion === "clientes") await cargarClientes();
      if (seleccion === "pedidos") await cargarPedidos();
      if (seleccion === "pagos") await cargarPagos();
    } catch (error) {
      console.error(error);
    }
  });
});

// ========================================
// DASHBOARD
// ========================================

async function consultarDashboard() {
  try {
    const estado = elemento("estadoConexion");

    if (estado) {
      estado.textContent = "Conectando con el servidor...";
    }

    const datos = await consumirAPI("/reportes/dashboard");

    if (elemento("totalPedidos")) {
      elemento("totalPedidos").textContent = datos.totalPedidos ?? 0;
    }

    if (elemento("totalVentas")) {
      elemento("totalVentas").textContent = formatoMoneda(datos.totalVentas);
    }

    if (elemento("productosActivos")) {
      elemento("productosActivos").textContent = datos.productosActivos ?? 0;
    }

    if (elemento("proveedoresActivos")) {
      elemento("proveedoresActivos").textContent =
        datos.proveedoresActivos ?? 0;
    }

    if (estado) {
      estado.textContent = "Conexión exitosa. Datos actualizados.";
    }
  } catch (error) {
    mostrarError("estadoConexion", error);
  }
}

// ========================================
// PRODUCTOS - CONSULTAR
// ========================================

async function cargarProductos() {
  const tabla = elemento("tablaProductos");

  if (!tabla) return;

  try {
    tabla.innerHTML = `
      <tr><td colspan="8">Cargando productos...</td></tr>
    `;

    const respuesta = await consumirAPI("/productos");
    const productos = obtenerLista(respuesta);

    tabla.innerHTML = "";

    if (productos.length === 0) {
      tabla.innerHTML = `
        <tr><td colspan="8">No hay productos registrados.</td></tr>
      `;

      mostrarMensaje("mensajeProductos", "No hay productos registrados.");
      return;
    }

    productos.forEach((producto) => {
      const fila = document.createElement("tr");

      const categoria =
        producto.categoriaNombre ?? producto.categoria?.nombre ?? "";

      fila.innerHTML = `
        <td>${producto.id ?? ""}</td>
        <td>${escaparHTML(producto.nombre)}</td>
        <td>${escaparHTML(producto.sku)}</td>
        <td>${escaparHTML(categoria)}</td>
        <td>${formatoMoneda(producto.precioVenta)}</td>
        <td>${escaparHTML(producto.modalidad)}</td>
        <td>
          <span class="badge ${producto.estado ? "badge-active" : "badge-inactive"}">
            ${producto.estado ? "Activo" : "Inactivo"}
          </span>
        </td>
        <td>
          <button class="btn-secondary" data-editar-producto="${producto.id}">
            Editar
          </button>
          <button class="btn-danger" data-eliminar-producto="${producto.id}">
            Eliminar
          </button>
        </td>
      `;

      tabla.appendChild(fila);
    });

    mostrarMensaje(
      "mensajeProductos",
      `Se encontraron ${productos.length} productos registrados.`,
    );
  } catch (error) {
    tabla.innerHTML = `
      <tr><td colspan="8">No fue posible cargar los productos.</td></tr>
    `;

    mostrarError("mensajeProductos", error);
  }
}

// ========================================
// PRODUCTOS - FORMULARIO
// ========================================

async function cargarCategoriasEnProductos() {
  const select = elemento("productoCategoria");

  if (!select) return;

  const categorias = obtenerLista(await consumirAPI("/categorias"));

  select.innerHTML = '<option value="">Selecciona una categoría</option>';

  categorias
    .filter((categoria) => categoria.estado !== false)
    .forEach((categoria) => {
      const opcion = document.createElement("option");

      opcion.value = categoria.id;
      opcion.textContent = categoria.nombre;

      select.appendChild(opcion);
    });
}

function abrirFormularioProducto(producto = null) {
  elemento("formularioProducto").style.display = "block";

  elemento("tituloFormularioProducto").textContent = producto
    ? "Editar producto"
    : "Registrar producto";

  elemento("productoId").value = producto?.id ?? "";
  elemento("productoNombre").value = producto?.nombre ?? "";
  elemento("productoSku").value = producto?.sku ?? "";
  elemento("productoPrecio").value = producto?.precioVenta ?? "";
  elemento("productoDescripcion").value = producto?.descripcion ?? "";
  elemento("productoModalidad").value = producto?.modalidad ?? "PROPIO";
  elemento("productoEstado").value = String(producto?.estado ?? true);

  cargarCategoriasEnProductos().then(() => {
    if (producto) {
      const categoriaId = producto.categoriaId ?? producto.categoria?.id ?? "";

      elemento("productoCategoria").value = categoriaId;
    }
  });
}

function cerrarFormularioProducto() {
  elemento("formularioProducto").style.display = "none";
  elemento("formProducto").reset();
  elemento("productoId").value = "";
}

async function guardarProducto(evento) {
  evento.preventDefault();

  try {
    const id = elemento("productoId").value;

    const producto = {
      nombre: elemento("productoNombre").value.trim(),
      sku: elemento("productoSku").value.trim(),
      categoriaId: Number(elemento("productoCategoria").value),
      precioVenta: Number(elemento("productoPrecio").value),
      modalidad: elemento("productoModalidad").value,
      estado: elemento("productoEstado").value === "true",
      descripcion: elemento("productoDescripcion").value.trim(),
    };

    await consumirAPI(id ? `/productos/${id}` : "/productos", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(producto),
    });

    cerrarFormularioProducto();

    mostrarMensaje("mensajeProductos", "Producto guardado correctamente.");

    await cargarProductos();
  } catch (error) {
    mostrarError("mensajeProductos", error);
  }
}

async function editarProducto(id) {
  try {
    const producto = await consumirAPI(`/productos/${id}`);

    abrirFormularioProducto(producto);
  } catch (error) {
    mostrarError("mensajeProductos", error);
  }
}

async function eliminarProducto(id) {
  if (!confirm("¿Deseas eliminar este producto?")) return;

  try {
    await consumirAPI(`/productos/${id}`, {
      method: "DELETE",
    });

    mostrarMensaje("mensajeProductos", "Producto eliminado correctamente.");

    await cargarProductos();
  } catch (error) {
    mostrarError("mensajeProductos", error);
  }
}

// ========================================
// CATEGORÍAS - CONSULTAR
// ========================================

async function cargarCategorias() {
  const tabla = elemento("tablaCategorias");

  if (!tabla) return;

  try {
    tabla.innerHTML = `
      <tr><td colspan="5">Cargando categorías...</td></tr>
    `;

    const respuesta = await consumirAPI("/categorias");
    const categorias = obtenerLista(respuesta);

    tabla.innerHTML = "";

    if (categorias.length === 0) {
      tabla.innerHTML = `
        <tr><td colspan="5">No hay categorías registradas.</td></tr>
      `;

      mostrarMensaje("mensajeCategorias", "No hay categorías registradas.");
      return;
    }

    categorias.forEach((categoria) => {
      const fila = document.createElement("tr");

      fila.innerHTML = `
        <td>${categoria.id}</td>
        <td>${escaparHTML(categoria.nombre)}</td>
        <td>${escaparHTML(categoria.descripcion)}</td>
        <td>
          <span class="badge ${categoria.estado ? "badge-active" : "badge-inactive"}">
            ${categoria.estado ? "Activa" : "Inactiva"}
          </span>
        </td>
        <td>
          <button class="btn-secondary" data-editar-categoria="${categoria.id}">
            Editar
          </button>
          <button class="btn-danger" data-eliminar-categoria="${categoria.id}">
            Eliminar
          </button>
        </td>
      `;

      tabla.appendChild(fila);
    });

    mostrarMensaje(
      "mensajeCategorias",
      `Se encontraron ${categorias.length} categorías registradas.`,
    );
  } catch (error) {
    tabla.innerHTML = `
      <tr><td colspan="5">No fue posible cargar las categorías.</td></tr>
    `;

    mostrarError("mensajeCategorias", error);
  }
}

// ========================================
// CATEGORÍAS - FORMULARIO
// ========================================

function abrirFormularioCategoria(categoria = null) {
  elemento("formularioCategoria").style.display = "block";

  elemento("tituloFormularioCategoria").textContent = categoria
    ? "Editar categoría"
    : "Registrar categoría";

  elemento("categoriaId").value = categoria?.id ?? "";
  elemento("categoriaNombre").value = categoria?.nombre ?? "";
  elemento("categoriaDescripcion").value = categoria?.descripcion ?? "";
  elemento("categoriaEstado").value = String(categoria?.estado ?? true);
}

function cerrarFormularioCategoria() {
  elemento("formularioCategoria").style.display = "none";
  elemento("formCategoria").reset();
  elemento("categoriaId").value = "";
}

async function guardarCategoria(evento) {
  evento.preventDefault();

  try {
    const id = elemento("categoriaId").value;

    const categoria = {
      nombre: elemento("categoriaNombre").value.trim(),
      descripcion: elemento("categoriaDescripcion").value.trim(),
      estado: elemento("categoriaEstado").value === "true",
    };

    await consumirAPI(id ? `/categorias/${id}` : "/categorias", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(categoria),
    });

    cerrarFormularioCategoria();

    mostrarMensaje("mensajeCategorias", "Categoría guardada correctamente.");

    await cargarCategorias();
  } catch (error) {
    mostrarError("mensajeCategorias", error);
  }
}

async function editarCategoria(id) {
  try {
    const categoria = await consumirAPI(`/categorias/${id}`);

    abrirFormularioCategoria(categoria);
  } catch (error) {
    mostrarError("mensajeCategorias", error);
  }
}

async function eliminarCategoria(id) {
  if (!confirm("¿Deseas eliminar esta categoría?")) return;

  try {
    await consumirAPI(`/categorias/${id}`, {
      method: "DELETE",
    });

    mostrarMensaje("mensajeCategorias", "Categoría eliminada correctamente.");

    await cargarCategorias();
  } catch (error) {
    mostrarError("mensajeCategorias", error);
  }
}

// ========================================
// CLIENTES - CONSULTAR
// ========================================

async function cargarClientes() {
  const tabla = elemento("tablaClientes");

  if (!tabla) return;

  try {
    tabla.innerHTML = `
      <tr><td colspan="7">Cargando clientes...</td></tr>
    `;

    const respuesta = await consumirAPI("/clientes");
    const clientes = obtenerLista(respuesta);

    tabla.innerHTML = "";

    if (clientes.length === 0) {
      tabla.innerHTML = `
        <tr><td colspan="7">No hay clientes registrados.</td></tr>
      `;

      mostrarMensaje("mensajeClientes", "No hay clientes registrados.");
      return;
    }

    clientes.forEach((cliente) => {
      const fila = document.createElement("tr");

      fila.innerHTML = `
        <td>${cliente.id}</td>
        <td>${escaparHTML(cliente.nombre)}</td>
        <td>${escaparHTML(cliente.correo)}</td>
        <td>${escaparHTML(cliente.telefono)}</td>
        <td>${escaparHTML(cliente.direccion)}</td>
        <td>${escaparHTML(cliente.ciudad)}</td>
        <td>
          <button class="btn-secondary" data-editar-cliente="${cliente.id}">
            Editar
          </button>
          <button class="btn-danger" data-eliminar-cliente="${cliente.id}">
            Eliminar
          </button>
        </td>
      `;

      tabla.appendChild(fila);
    });

    mostrarMensaje(
      "mensajeClientes",
      `Se encontraron ${clientes.length} clientes registrados.`,
    );
  } catch (error) {
    tabla.innerHTML = `
      <tr><td colspan="7">No fue posible cargar los clientes.</td></tr>
    `;

    mostrarError("mensajeClientes", error);
  }
}

// ========================================
// CLIENTES - FORMULARIO
// ========================================

function abrirFormularioCliente(cliente = null) {
  elemento("formularioCliente").style.display = "block";

  elemento("tituloFormularioCliente").textContent = cliente
    ? "Editar cliente"
    : "Registrar cliente";

  elemento("clienteId").value = cliente?.id ?? "";
  elemento("clienteNombre").value = cliente?.nombre ?? "";
  elemento("clienteCorreo").value = cliente?.correo ?? "";
  elemento("clienteTelefono").value = cliente?.telefono ?? "";
  elemento("clienteDireccion").value = cliente?.direccion ?? "";
  elemento("clienteCiudad").value = cliente?.ciudad ?? "";
}

function cerrarFormularioCliente() {
  elemento("formularioCliente").style.display = "none";
  elemento("formCliente").reset();
  elemento("clienteId").value = "";
}

async function guardarCliente(evento) {
  evento.preventDefault();

  try {
    const id = elemento("clienteId").value;

    const cliente = {
      nombre: elemento("clienteNombre").value.trim(),
      correo: elemento("clienteCorreo").value.trim(),
      telefono: elemento("clienteTelefono").value.trim(),
      direccion: elemento("clienteDireccion").value.trim(),
      ciudad: elemento("clienteCiudad").value.trim(),
    };

    await consumirAPI(id ? `/clientes/${id}` : "/clientes", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(cliente),
    });

    cerrarFormularioCliente();

    mostrarMensaje("mensajeClientes", "Cliente guardado correctamente.");

    await cargarClientes();
  } catch (error) {
    mostrarError("mensajeClientes", error);
  }
}

async function editarCliente(id) {
  try {
    const cliente = await consumirAPI(`/clientes/${id}`);

    abrirFormularioCliente(cliente);
  } catch (error) {
    mostrarError("mensajeClientes", error);
  }
}

async function eliminarCliente(id) {
  if (!confirm("¿Deseas eliminar este cliente?")) return;

  try {
    await consumirAPI(`/clientes/${id}`, {
      method: "DELETE",
    });

    mostrarMensaje("mensajeClientes", "Cliente eliminado correctamente.");

    await cargarClientes();
  } catch (error) {
    mostrarError("mensajeClientes", error);
  }
}

// ========================================
// CONECTAR BOTONES Y FORMULARIOS
// ========================================

function configurarEventos() {
  // Cerrar sesión
  elemento("btnCerrarSesion")?.addEventListener("click", () => {
    if (!confirm("¿Deseas cerrar sesión?")) return;

    cerrarSesion();

    alert("Has cerrado sesión correctamente.");

    window.location.reload();
  });

  // Dashboard
  elemento("btnConectar")?.addEventListener("click", consultarDashboard);

  // Productos
  elemento("btnCargarProductos")?.addEventListener("click", cargarProductos);

  elemento("btnNuevoProducto")?.addEventListener("click", () =>
    abrirFormularioProducto(),
  );

  elemento("btnCancelarProducto")?.addEventListener(
    "click",
    cerrarFormularioProducto,
  );

  elemento("formProducto")?.addEventListener("submit", guardarProducto);

  // Categorías
  elemento("btnCargarCategorias")?.addEventListener("click", cargarCategorias);

  elemento("btnNuevaCategoria")?.addEventListener("click", () =>
    abrirFormularioCategoria(),
  );

  elemento("btnCancelarCategoria")?.addEventListener(
    "click",
    cerrarFormularioCategoria,
  );

  elemento("formCategoria")?.addEventListener("submit", guardarCategoria);

  // Clientes
  elemento("btnCargarClientes")?.addEventListener("click", cargarClientes);

  elemento("btnNuevoCliente")?.addEventListener("click", () =>
    abrirFormularioCliente(),
  );

  elemento("btnCancelarCliente")?.addEventListener(
    "click",
    cerrarFormularioCliente,
  );

  elemento("formCliente")?.addEventListener("submit", guardarCliente);

  // Botones dinámicos de las tablas
  document.addEventListener("click", (evento) => {
    const objetivo = evento.target.closest("button");

    if (!objetivo) return;

    if (objetivo.dataset.editarProducto) {
      editarProducto(objetivo.dataset.editarProducto);
    }

    if (objetivo.dataset.eliminarProducto) {
      eliminarProducto(objetivo.dataset.eliminarProducto);
    }

    if (objetivo.dataset.editarCategoria) {
      editarCategoria(objetivo.dataset.editarCategoria);
    }

    if (objetivo.dataset.eliminarCategoria) {
      eliminarCategoria(objetivo.dataset.eliminarCategoria);
    }

    if (objetivo.dataset.editarCliente) {
      editarCliente(objetivo.dataset.editarCliente);
    }

    if (objetivo.dataset.eliminarCliente) {
      eliminarCliente(objetivo.dataset.eliminarCliente);
    }
  });
}

// ========================================
// INICIALIZACIÓN
// ========================================

document.addEventListener("DOMContentLoaded", () => {
  configurarEventos();

  actualizarInformacionUsuario();

  consultarDashboard();
});
