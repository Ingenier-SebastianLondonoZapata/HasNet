(function () {
    "use strict";

    const partes = window.location.pathname.split("/").filter(Boolean);
    const esMesa = partes[0] === "m";
    const token = partes[1] || "";
    const claveSeguimiento = "agendaya.pedido." + token;
    const moneda = new Intl.NumberFormat("es-CO", {style: "currency", currency: "COP", maximumFractionDigits: 0});

    const carrito = new Map();
    const productos = new Map();
    let temporizadorSeguimiento = null;

    const $ = (id) => document.getElementById(id);

    function formatear(valor) {
        return moneda.format(Number(valor));
    }

    function elemento(etiqueta, clase, texto) {
        const nodo = document.createElement(etiqueta);
        if (clase) {
            nodo.className = clase;
        }
        if (texto !== undefined && texto !== null) {
            nodo.textContent = texto;
        }
        return nodo;
    }

    async function pedirJson(url, opciones) {
        const respuesta = await fetch(url, Object.assign({headers: {"Accept": "application/json"}}, opciones));
        let cuerpo = null;
        try {
            cuerpo = await respuesta.json();
        } catch (e) {
            cuerpo = null;
        }
        if (!respuesta.ok) {
            const mensaje = cuerpo && cuerpo.mensaje ? cuerpo.mensaje : "No pudimos completar la operación, intenta de nuevo.";
            throw new Error(mensaje);
        }
        return cuerpo;
    }

    function mostrarMensaje(texto) {
        const contenido = $("contenido");
        contenido.replaceChildren(elemento("p", "mensaje", texto));
    }

    async function cargarMenu() {
        if (!/^[0-9a-f]{32}$/.test(token)) {
            $("nombreEmpresa").textContent = "Código no válido";
            mostrarMensaje("Este código QR no es válido. Pide ayuda al personal del restaurante.");
            return;
        }
        const url = esMesa ? "/api/publico/mesas/" + token + "/menu" : "/api/publico/restaurantes/" + token + "/menu";
        try {
            const menu = await pedirJson(url);
            pintarMenu(menu);
        } catch (error) {
            $("nombreEmpresa").textContent = "Menú no disponible";
            mostrarMensaje(error.message);
        }
    }

    function pintarMenu(menu) {
        document.title = menu.nombreEmpresa + " · Menú";
        $("nombreEmpresa").textContent = menu.nombreEmpresa;
        $("subtitulo").textContent = menu.nombreMesa ? "Pedido para " + menu.nombreMesa : "Haz tu pedido";
        $("datosCliente").hidden = esMesa;

        const contenido = $("contenido");
        const navegacion = $("categorias");
        contenido.replaceChildren();
        navegacion.replaceChildren();

        if (!menu.categorias.length) {
            mostrarMensaje("Por ahora no hay productos disponibles.");
            return;
        }

        menu.categorias.forEach((categoria, indice) => {
            const idSeccion = "categoria-" + indice;
            const chip = elemento("button", "chip", categoria.nombre);
            chip.type = "button";
            chip.addEventListener("click", () => {
                document.querySelectorAll(".chip").forEach((c) => c.classList.remove("chip--activo"));
                chip.classList.add("chip--activo");
                $(idSeccion).scrollIntoView({behavior: "smooth", block: "start"});
            });
            navegacion.appendChild(chip);

            const seccion = elemento("section", "seccion");
            seccion.id = idSeccion;
            seccion.appendChild(elemento("h2", null, categoria.nombre));
            categoria.productos.forEach((producto) => {
                productos.set(producto.id, producto);
                seccion.appendChild(tarjetaProducto(producto));
            });
            contenido.appendChild(seccion);
        });
        navegacion.hidden = menu.categorias.length < 2;
        actualizarCarrito();
    }

    function tarjetaProducto(producto) {
        const tarjeta = $("plantillaProducto").content.firstElementChild.cloneNode(true);
        tarjeta.dataset.id = producto.id;
        tarjeta.querySelector(".producto__nombre").textContent = producto.nombre;
        const descripcion = tarjeta.querySelector(".producto__descripcion");
        descripcion.textContent = producto.descripcion || "";
        descripcion.hidden = !producto.descripcion;
        tarjeta.querySelector(".producto__precio").textContent = formatear(producto.precio);
        if (producto.imagenUrl && /^https:\/\//.test(producto.imagenUrl)) {
            const imagen = tarjeta.querySelector(".producto__imagen");
            imagen.src = producto.imagenUrl;
            imagen.hidden = false;
        }
        pintarAcciones(tarjeta, producto.id);
        return tarjeta;
    }

    function pintarAcciones(tarjeta, id) {
        const acciones = tarjeta.querySelector(".producto__acciones");
        const linea = carrito.get(id);
        if (!linea) {
            const agregar = elemento("button", "boton boton--agregar", "Agregar");
            agregar.type = "button";
            agregar.addEventListener("click", () => cambiarCantidad(id, 1));
            acciones.replaceChildren(agregar);
        } else {
            acciones.replaceChildren(contador(id, linea.cantidad));
        }
    }

    function contador(id, cantidad) {
        const caja = elemento("div", "contador");
        const menos = elemento("button", "contador__boton", "−");
        menos.type = "button";
        menos.setAttribute("aria-label", "Quitar uno");
        menos.addEventListener("click", () => cambiarCantidad(id, -1));
        const mas = elemento("button", "contador__boton", "+");
        mas.type = "button";
        mas.setAttribute("aria-label", "Agregar uno");
        mas.disabled = cantidad >= 50;
        mas.addEventListener("click", () => cambiarCantidad(id, 1));
        caja.append(menos, elemento("span", "contador__valor", String(cantidad)), mas);
        return caja;
    }

    function cambiarCantidad(id, delta) {
        const actual = carrito.get(id) || {cantidad: 0, observacion: ""};
        const cantidad = Math.min(50, actual.cantidad + delta);
        if (cantidad <= 0) {
            carrito.delete(id);
        } else {
            if (!carrito.has(id) && carrito.size >= 30) {
                return;
            }
            carrito.set(id, {cantidad: cantidad, observacion: actual.observacion});
        }
        const tarjeta = document.querySelector('.producto[data-id="' + id + '"]');
        if (tarjeta) {
            pintarAcciones(tarjeta, id);
        }
        actualizarCarrito();
        if (!$("hojaCarrito").hidden) {
            pintarHoja();
        }
    }

    function totalCarrito() {
        let total = 0;
        carrito.forEach((linea, id) => {
            total += Number(productos.get(id).precio) * linea.cantidad;
        });
        return total;
    }

    function actualizarCarrito() {
        let unidades = 0;
        carrito.forEach((linea) => {
            unidades += linea.cantidad;
        });
        $("barraCarrito").hidden = unidades === 0 || !$("seguimiento").hidden;
        $("cantidadCarrito").textContent = String(unidades);
        $("totalCarrito").textContent = formatear(totalCarrito());
        $("totalHoja").textContent = formatear(totalCarrito());
        if (unidades === 0 && !$("hojaCarrito").hidden) {
            cerrarHoja();
        }
    }

    function pintarHoja() {
        const lista = $("lineasCarrito");
        lista.replaceChildren();
        carrito.forEach((linea, id) => {
            const producto = productos.get(id);
            const item = elemento("li", "linea");
            const fila = elemento("div", "linea__fila");
            const textos = elemento("div");
            textos.append(elemento("div", "linea__nombre", producto.nombre),
                elemento("div", "linea__subtotal", formatear(Number(producto.precio) * linea.cantidad)));
            fila.append(textos, contador(id, linea.cantidad));
            const nota = document.createElement("input");
            nota.placeholder = "Nota para este producto (opcional)";
            nota.maxLength = 250;
            nota.value = linea.observacion;
            nota.addEventListener("input", () => {
                const actual = carrito.get(id);
                if (actual) {
                    actual.observacion = nota.value;
                }
            });
            item.append(fila, nota);
            lista.appendChild(item);
        });
        $("totalHoja").textContent = formatear(totalCarrito());
    }

    function abrirHoja() {
        $("errorPedido").hidden = true;
        pintarHoja();
        $("fondoHoja").hidden = false;
        $("hojaCarrito").hidden = false;
    }

    function cerrarHoja() {
        $("fondoHoja").hidden = true;
        $("hojaCarrito").hidden = true;
    }

    function mostrarError(texto) {
        const caja = $("errorPedido");
        caja.textContent = texto;
        caja.hidden = false;
    }

    async function enviarPedido(evento) {
        evento.preventDefault();
        if (!carrito.size) {
            return;
        }
        const nombre = $("nombreCliente").value.trim();
        const telefono = $("telefonoCliente").value.trim();
        if (!esMesa && (!nombre || !telefono)) {
            mostrarError("Escribe tu nombre y teléfono para que podamos contactarte.");
            return;
        }
        const items = [];
        carrito.forEach((linea, id) => {
            items.push({idProductoMenu: id, cantidad: linea.cantidad, observacion: linea.observacion.trim() || null});
        });
        const cuerpo = {
            tokenMesa: esMesa ? token : null,
            tokenEmpresa: esMesa ? null : token,
            items: items,
            nombreCliente: nombre || null,
            telefonoCliente: telefono || null,
            observaciones: $("observaciones").value.trim() || null
        };
        const boton = $("botonEnviar");
        boton.disabled = true;
        boton.textContent = "Enviando…";
        try {
            const registrado = await pedirJson("/api/publico/pedidos", {
                method: "POST",
                headers: {"Content-Type": "application/json", "Accept": "application/json"},
                body: JSON.stringify(cuerpo)
            });
            carrito.clear();
            $("observaciones").value = "";
            cerrarHoja();
            try {
                localStorage.setItem(claveSeguimiento, registrado.tokenSeguimiento);
            } catch (e) {
                void e;
            }
            iniciarSeguimiento(registrado.tokenSeguimiento);
        } catch (error) {
            mostrarError(error.message);
        } finally {
            boton.disabled = false;
            boton.textContent = "Enviar pedido";
        }
    }

    const ESTADOS = {
        POR_CONFIRMAR: {icono: "⏳", titulo: "Pedido enviado", texto: "El restaurante recibió tu pedido y lo confirmará en un momento."},
        CONFIRMADO: {icono: "✅", titulo: "Pedido confirmado", texto: "Tu pedido ya está en preparación."},
        RECHAZADO: {icono: "⚠️", titulo: "Pedido no aceptado", texto: "El restaurante no pudo aceptar tu pedido. Pregunta al personal."}
    };

    function iniciarSeguimiento(tokenSeguimiento) {
        $("contenido").hidden = true;
        $("categorias").hidden = true;
        $("seguimiento").hidden = false;
        actualizarCarrito();
        consultarSeguimiento(tokenSeguimiento);
    }

    async function consultarSeguimiento(tokenSeguimiento) {
        clearTimeout(temporizadorSeguimiento);
        try {
            const pedido = await pedirJson("/api/publico/pedidos/" + tokenSeguimiento);
            const estado = ESTADOS[pedido.estado] || ESTADOS.POR_CONFIRMAR;
            $("seguimientoIcono").textContent = estado.icono;
            $("seguimientoTitulo").textContent = estado.titulo;
            $("seguimientoTexto").textContent = estado.texto;
            $("seguimientoTotal").textContent = formatear(pedido.total);
            const lista = $("seguimientoLineas");
            lista.replaceChildren();
            pedido.lineas.forEach((linea) => {
                const item = elemento("li");
                item.append(elemento("span", null, linea.cantidad + " × " + linea.nombre),
                    elemento("span", null, formatear(Number(linea.precioUnitario) * linea.cantidad)));
                lista.appendChild(item);
            });
            if (pedido.estado === "POR_CONFIRMAR") {
                temporizadorSeguimiento = setTimeout(() => consultarSeguimiento(tokenSeguimiento), 8000);
            }
        } catch (error) {
            volverAlMenu();
        }
    }

    function volverAlMenu() {
        clearTimeout(temporizadorSeguimiento);
        try {
            localStorage.removeItem(claveSeguimiento);
        } catch (e) {
            void e;
        }
        $("seguimiento").hidden = true;
        $("contenido").hidden = false;
        $("categorias").hidden = document.querySelectorAll(".chip").length < 2;
        document.querySelectorAll(".producto").forEach((tarjeta) => pintarAcciones(tarjeta, Number(tarjeta.dataset.id)));
        actualizarCarrito();
    }

    $("botonVerCarrito").addEventListener("click", abrirHoja);
    $("botonCerrarHoja").addEventListener("click", cerrarHoja);
    $("fondoHoja").addEventListener("click", cerrarHoja);
    $("formularioPedido").addEventListener("submit", enviarPedido);
    $("botonNuevoPedido").addEventListener("click", volverAlMenu);
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") {
            cerrarHoja();
        }
    });

    cargarMenu().then(() => {
        let guardado = null;
        try {
            guardado = localStorage.getItem(claveSeguimiento);
        } catch (e) {
            guardado = null;
        }
        if (guardado && /^[0-9a-f]{32}$/.test(guardado)) {
            iniciarSeguimiento(guardado);
        }
    });
})();
