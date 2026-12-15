// =====================================================
// DROP MARKET COL - MÓDULO DE PEDIDOS Y VENTAS
// =====================================================

// Este archivo utiliza las funciones globales de app.js:
// consumirAPI(), elemento(), formatoMoneda(), obtenerLista()

let productosDisponiblesPedido = [];

let clientesDisponiblesPedido = [];

// =====================================================
// CONSULTAR PEDIDOS
// =====================================================

async function cargarPedidos() {
  const tabla = elemento("tablaPedidos");

  if (!tabla) return;

  tabla.innerHTML = `
        <tr>
            <td colspan="9">Consultando pedidos...</td>
        </tr>
    `;

  try {
    const respuesta = await consumirAPI("/pedidos");
    const pedidos = obtenerLista(respuesta);

    if (pedidos.length === 0) {
      tabla.innerHTML = `
                <tr>
                    <td colspan="9">No hay pedidos registrados.</td>
                </tr>
            `;

      mostrarMensaje("mensajePedidos", "No hay pedidos registrados.");
      return;
    }

    tabla.innerHTML = pedidos
      .map(
        (pedido) => `
            <tr>
                <td>${pedido.id}</td>
                <td>${pedido.numeroPedido || "-"}</td>
                <td>${pedido.clienteNombre || "-"}</td>
                <td>${pedido.fechaPedido ? new Date(pedido.fechaPedido).toLocaleDateString("es-CO") : "-"}</td>
                <td>${formatoMoneda(pedido.subtotal)}</td>
                <td>${formatoMoneda(pedido.costoEnvio)}</td>
                <td><strong>${formatoMoneda(pedido.total)}</strong></td>
                <td>
                    <span class="estado-pedido">
                        ${pedido.estado || "-"}
                    </span>
                </td>
                <td>
                    <button
                        class="btn-secondary"
                        data-ver-pedido="${pedido.id}">
                        Ver
                    </button>
                </td>
            </tr>
        `,
      )
      .join("");

    mostrarMensaje(
      "mensajePedidos",
      `Se encontraron ${pedidos.length} pedidos registrados.`,
    );
  } catch (error) {
    tabla.innerHTML = `
            <tr>
                <td colspan="9">No fue posible consultar los pedidos.</td>
            </tr>
        `;

    mostrarError("mensajePedidos", error);
  }
}

// =====================================================
// ABRIR FORMULARIO
// =====================================================

async function abrirFormularioPedido() {
  const formulario = elemento("formularioPedido");

  formulario.style.display = "block";

  elemento("formPedido").reset();

  elemento("pedidoDetalles").innerHTML = "";

  actualizarTotalesPedido();

  try {
    await cargarDatosFormularioPedido();

    agregarProductoPedido();

    formulario.scrollIntoView({
      behavior: "smooth",
    });
  } catch (error) {
    mostrarError("mensajePedidos", error);
  }
}

// =====================================================
// CARGAR CLIENTES Y PRODUCTOS
// =====================================================

async function cargarDatosFormularioPedido() {
  const [clientes, productos] = await Promise.all([
    consumirAPI("/clientes"),
    consumirAPI("/productos"),
  ]);

  clientesDisponiblesPedido = obtenerLista(clientes);

  productosDisponiblesPedido = obtenerLista(productos).filter(
    (producto) => producto.estado !== false,
  );

  const selectorCliente = elemento("pedidoCliente");

  selectorCliente.innerHTML = `
        <option value="">Selecciona un cliente</option>
    `;

  clientesDisponiblesPedido.forEach((cliente) => {
    selectorCliente.innerHTML += `
            <option value="${cliente.id}">
                ${escaparHTML(cliente.nombre)}
            </option>
        `;
  });

  if (productosDisponiblesPedido.length === 0) {
    throw new Error("No hay productos activos disponibles.");
  }
}

// =====================================================
// AGREGAR PRODUCTO AL PEDIDO
// =====================================================

function agregarProductoPedido() {
  const contenedor = elemento("pedidoDetalles");

  const fila = document.createElement("div");

  fila.className = "pedido-producto-fila";

  fila.style.display = "grid";
  fila.style.gridTemplateColumns = "2fr 1fr 1fr auto";
  fila.style.gap = "10px";
  fila.style.marginBottom = "12px";
  fila.style.alignItems = "center";

  const opciones = productosDisponiblesPedido
    .map(
      (producto) => `
        <option value="${producto.id}">
            ${escaparHTML(producto.nombre)}
            - ${formatoMoneda(producto.precioVenta)}
        </option>
    `,
    )
    .join("");

  fila.innerHTML = `
        <select class="pedido-producto" required>
            <option value="">Selecciona producto</option>
            ${opciones}
        </select>

        <input
            type="number"
            class="pedido-cantidad"
            min="1"
            value="1"
            required
            placeholder="Cantidad"
        >

        <span class="pedido-subtotal">
            ${formatoMoneda(0)}
        </span>

        <button
            type="button"
            class="btn-danger btn-quitar-producto">
            Quitar
        </button>
    `;

  contenedor.appendChild(fila);

  fila
    .querySelector(".pedido-producto")
    .addEventListener("change", actualizarTotalesPedido);

  fila
    .querySelector(".pedido-cantidad")
    .addEventListener("input", actualizarTotalesPedido);

  fila.querySelector(".btn-quitar-producto").addEventListener("click", () => {
    fila.remove();
    actualizarTotalesPedido();
  });

  actualizarTotalesPedido();
}

// =====================================================
// CALCULAR SUBTOTAL Y TOTAL
// =====================================================

function actualizarTotalesPedido() {
  let subtotal = 0;

  document.querySelectorAll(".pedido-producto-fila").forEach((fila) => {
    const productoId = Number(fila.querySelector(".pedido-producto").value);

    const cantidad = Number(fila.querySelector(".pedido-cantidad").value);

    const producto = productosDisponiblesPedido.find(
      (p) => p.id === productoId,
    );

    const precio = producto ? Number(producto.precioVenta) : 0;

    const totalFila = precio * cantidad;

    subtotal += totalFila;

    fila.querySelector(".pedido-subtotal").textContent =
      formatoMoneda(totalFila);
  });

  const envio = Number(elemento("pedidoEnvio").value || 0);

  elemento("pedidoSubtotal").textContent = formatoMoneda(subtotal);

  elemento("pedidoTotal").textContent = formatoMoneda(subtotal + envio);
}

// =====================================================
// REGISTRAR PEDIDO
// =====================================================

async function guardarPedido(evento) {
  evento.preventDefault();

  const boton = elemento("btnGuardarPedido");

  const clienteId = Number(elemento("pedidoCliente").value);

  const direccion = elemento("pedidoDireccion").value.trim();

  const ciudad = elemento("pedidoCiudad").value.trim();

  const costoEnvio = Number(elemento("pedidoEnvio").value);

  const filas = document.querySelectorAll(".pedido-producto-fila");

  if (!clienteId) {
    alert("Selecciona un cliente.");
    return;
  }

  if (!direccion || !ciudad) {
    alert("Completa la dirección y ciudad de entrega.");
    return;
  }

  if (filas.length === 0) {
    alert("Agrega al menos un producto.");
    return;
  }

  const detalles = [];

  for (const fila of filas) {
    const productoId = Number(fila.querySelector(".pedido-producto").value);

    const cantidad = Number(fila.querySelector(".pedido-cantidad").value);

    if (!productoId || cantidad <= 0) {
      alert("Verifica los productos y sus cantidades.");
      return;
    }

    detalles.push({
      productoId,
      cantidad,
    });
  }

  const pedido = {
    clienteId,
    direccionEntrega: direccion,
    ciudadEntrega: ciudad,
    costoEnvio,
    detalles,
  };

  try {
    boton.disabled = true;
    boton.textContent = "Registrando...";

    const respuesta = await consumirAPI("/pedidos", {
      method: "POST",
      body: JSON.stringify(pedido),
    });

    alert(
      "Pedido registrado correctamente.\nNúmero: " +
        (respuesta.numeroPedido || "Registrado"),
    );

    cerrarFormularioPedido();

    await cargarPedidos();

    if (typeof consultarDashboard === "function") {
      await consultarDashboard();
    }
  } catch (error) {
    alert("No fue posible registrar el pedido:\n" + error.message);

    console.error(error);
  } finally {
    boton.disabled = false;
    boton.textContent = "Registrar pedido";
  }
}

// =====================================================
// CERRAR FORMULARIO
// =====================================================

function cerrarFormularioPedido() {
  elemento("formularioPedido").style.display = "none";

  elemento("formPedido").reset();

  elemento("pedidoDetalles").innerHTML = "";

  actualizarTotalesPedido();
}

// =====================================================
// VER DETALLE DEL PEDIDO
// =====================================================

async function verPedido(id) {
  try {
    const pedido = await consumirAPI(`/pedidos/${id}`);

    const productos = (pedido.detalles || [])
      .map(
        (detalle) => `
            ${detalle.productoNombre || "Producto"}:
            ${detalle.cantidad} unidades
        `,
      )
      .join("\n");

    alert(
      `PEDIDO: ${pedido.numeroPedido}\n\n` +
        `Cliente: ${pedido.clienteNombre}\n\n` +
        `Estado: ${pedido.estado}\n\n` +
        `Subtotal: ${formatoMoneda(pedido.subtotal)}\n` +
        `Envío: ${formatoMoneda(pedido.costoEnvio)}\n` +
        `Total: ${formatoMoneda(pedido.total)}\n\n` +
        `PRODUCTOS:\n${productos}`,
    );
  } catch (error) {
    alert("No fue posible consultar el pedido: " + error.message);
  }
}

// =====================================================
// EVENTOS DEL MÓDULO
// =====================================================

document.addEventListener("DOMContentLoaded", () => {
  elemento("btnCargarPedidos")?.addEventListener("click", cargarPedidos);

  elemento("btnNuevoPedido")?.addEventListener("click", abrirFormularioPedido);

  elemento("btnAgregarProducto")?.addEventListener(
    "click",
    agregarProductoPedido,
  );

  elemento("btnCancelarFormulario")?.addEventListener(
    "click",
    cerrarFormularioPedido,
  );

  elemento("formPedido")?.addEventListener("submit", guardarPedido);

  elemento("pedidoEnvio")?.addEventListener("input", actualizarTotalesPedido);

  elemento("tablaPedidos")?.addEventListener("click", (evento) => {
    const boton = evento.target.closest("[data-ver-pedido]");

    if (boton) {
      verPedido(boton.dataset.verPedido);
    }
  });

  document.querySelectorAll(".menu-item").forEach((boton) => {
    boton.addEventListener("click", () => {
      if (boton.dataset.section === "pedidos") {
        cargarPedidos();
      }
    });
  });
});
