// ========================================
// DROP MARKET COL - MÓDULO DE INVENTARIO
// ========================================

let inventarioDatos = [];

// ========================================
// CONSULTAR INVENTARIO
// ========================================

async function cargarInventario() {
  const contenedor = document.getElementById("contenidoInventario");

  if (!contenedor) return;

  contenedor.innerHTML = "<p>Cargando inventario...</p>";

  try {
    const respuesta = await consumirAPI("/inventario");

    inventarioDatos = Array.isArray(respuesta) ? respuesta : [];

    renderizarInventario();
  } catch (error) {
    console.error("Error al consultar inventario:", error);

    contenedor.innerHTML = `
            <div class="mensaje-error">
                No fue posible consultar el inventario.
                ${escaparHTML(error.message)}
            </div>
            <button class="btn-primary" id="btnReintentarInventario">
                Reintentar
            </button>
        `;

    document
      .getElementById("btnReintentarInventario")
      ?.addEventListener("click", cargarInventario);
  }
}

// ========================================
// MOSTRAR INVENTARIO
// ========================================

function renderizarInventario() {
  const contenedor = document.getElementById("contenidoInventario");

  if (!contenedor) return;

  const productos = [...new Set(inventarioDatos.map((item) => item.producto))];

  const bodegas = [...new Set(inventarioDatos.map((item) => item.bodega))];

  contenedor.innerHTML = `
        <div class="module-header">
            <div>
                <h3>Control de inventario</h3>
                <p>Consulta las existencias disponibles en las bodegas.</p>
            </div>

            <button class="btn-primary" id="btnActualizarInventario">
                Actualizar inventario
            </button>
        </div>

        <div class="form-grid" style="margin: 20px 0;">

            <div class="form-group">
                <label>Filtrar por producto</label>

                <select id="filtroProductoInventario">
                    <option value="">Todos los productos</option>

                    ${productos
                      .map(
                        (producto) => `
                        <option value="${escaparHTML(producto)}">
                            ${escaparHTML(producto)}
                        </option>
                    `,
                      )
                      .join("")}
                </select>
            </div>

            <div class="form-group">
                <label>Filtrar por bodega</label>

                <select id="filtroBodegaInventario">
                    <option value="">Todas las bodegas</option>

                    ${bodegas
                      .map(
                        (bodega) => `
                        <option value="${escaparHTML(bodega)}">
                            ${escaparHTML(bodega)}
                        </option>
                    `,
                      )
                      .join("")}
                </select>
            </div>

        </div>

        <div id="mensajeInventario"></div>

        <div class="table-container">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Producto</th>
                        <th>SKU</th>
                        <th>Bodega</th>
                        <th>Stock actual</th>
                        <th>Reservado</th>
                        <th>Disponible</th>
                        <th>Stock mínimo</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                </thead>

                <tbody id="tablaInventario"></tbody>
            </table>
        </div>

        <p id="totalRegistrosInventario"></p>
    `;

  document
    .getElementById("btnActualizarInventario")
    .addEventListener("click", cargarInventario);

  document
    .getElementById("filtroProductoInventario")
    .addEventListener("change", filtrarInventario);

  document
    .getElementById("filtroBodegaInventario")
    .addEventListener("change", filtrarInventario);

  mostrarFilasInventario(inventarioDatos);
}

// ========================================
// MOSTRAR FILAS
// ========================================

function mostrarFilasInventario(datos) {
  const tabla = document.getElementById("tablaInventario");

  if (!tabla) return;

  tabla.innerHTML = "";

  if (datos.length === 0) {
    tabla.innerHTML = `
            <tr>
                <td colspan="10">
                    No se encontraron registros de inventario.
                </td>
            </tr>
        `;

    document.getElementById("totalRegistrosInventario").textContent =
      "No hay registros para mostrar.";

    return;
  }

  datos.forEach((item) => {
    const stockBajo = Number(item.stockDisponible) <= Number(item.stockMinimo);

    const fila = document.createElement("tr");

    fila.innerHTML = `
            <td>${item.id}</td>

            <td>${escaparHTML(item.producto)}</td>

            <td>${escaparHTML(item.sku)}</td>

            <td>${escaparHTML(item.bodega)}</td>

            <td>${item.stockActual}</td>

            <td>${item.stockReservado}</td>

            <td>
                <strong>${item.stockDisponible}</strong>
            </td>

            <td>${item.stockMinimo}</td>

            <td>
                <span class="badge ${
                  stockBajo ? "badge-inactive" : "badge-active"
                }">
                    ${stockBajo ? "Stock bajo" : "Disponible"}
                </span>
            </td>

            <td>
                <button
                    class="btn-secondary"
                    data-stock-minimo="${item.id}">
                    Actualizar mínimo
                </button>
            </td>
        `;

    tabla.appendChild(fila);
  });

  document.getElementById("totalRegistrosInventario").textContent =
    `Se encontraron ${datos.length} registros de inventario.`;
}

// ========================================
// FILTRAR INVENTARIO
// ========================================

function filtrarInventario() {
  const producto = document.getElementById("filtroProductoInventario").value;

  const bodega = document.getElementById("filtroBodegaInventario").value;

  const filtrados = inventarioDatos.filter((item) => {
    const coincideProducto = !producto || item.producto === producto;

    const coincideBodega = !bodega || item.bodega === bodega;

    return coincideProducto && coincideBodega;
  });

  mostrarFilasInventario(filtrados);
}

// ========================================
// ACTUALIZAR STOCK MÍNIMO
// ========================================

async function actualizarStockMinimo(id) {
  const registro = inventarioDatos.find(
    (item) => Number(item.id) === Number(id),
  );

  if (!registro) return;

  const nuevoStock = prompt(
    `Producto: ${registro.producto}\n` +
      `Bodega: ${registro.bodega}\n\n` +
      "Ingresa el nuevo stock mínimo:",
    registro.stockMinimo,
  );

  if (nuevoStock === null) return;

  const valor = Number(nuevoStock);

  if (!Number.isInteger(valor) || valor < 0) {
    alert("El stock mínimo debe ser un número entero igual o mayor que cero.");
    return;
  }

  try {
    await consumirAPI(`/inventario/${id}/stock-minimo`, {
      method: "PUT",

      body: JSON.stringify({
        stockMinimo: valor,
      }),
    });

    alert("Stock mínimo actualizado correctamente.");

    await cargarInventario();
  } catch (error) {
    console.error(error);

    alert("No fue posible actualizar el stock mínimo: " + error.message);
  }
}

// ========================================
// EVENTOS DEL MÓDULO
// ========================================

document.addEventListener("click", (evento) => {
  const boton = evento.target.closest("[data-stock-minimo]");

  if (boton) {
    actualizarStockMinimo(boton.dataset.stockMinimo);
  }
});

// ========================================
// NAVEGACIÓN
// ========================================

document
  .querySelectorAll('.menu-item[data-section="inventario"]')
  .forEach((boton) => {
    boton.addEventListener("click", () => {
      cargarInventario();
    });
  });
