(function () {
    "use strict";

    const CLAVE_SESION = "agendaya.panel.sesion";
    const ROLES = {ADMIN: "Administrador", MESERO: "Mesero"};
    const fechaHora = new Intl.DateTimeFormat("es-CO", {dateStyle: "medium", timeStyle: "short"});
    const INTERVALO_PEDIDOS = 5000;
    const moneda = new Intl.NumberFormat("es-CO", {style: "currency", currency: "COP", maximumFractionDigits: 0});
    const hora = new Intl.DateTimeFormat("es-CO", {hour: "numeric", minute: "2-digit"});

    const estado = {
        clave: null,
        empresa: null,
        perfil: null,
        usuarios: [],
        usuarioEditando: null,
        productos: [],
        mesas: [],
        pedidos: [],
        filtro: "pendientes",
        conocidos: new Set(),
        primeraCarga: true,
        nuevos: new Set(),
        temporizador: null,
        qrs: new Map(),
        productoEditando: null,
        mesaEditando: null,
        audio: null
    };

    const $ = (id) => document.getElementById(id);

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

    function boton(texto, clase, accion) {
        const b = elemento("button", "boton " + clase, texto);
        b.type = "button";
        b.addEventListener("click", accion);
        return b;
    }

    function formatear(valor) {
        return moneda.format(Number(valor));
    }

    class ErrorApi extends Error {
        constructor(mensaje, codigo) {
            super(mensaje);
            this.codigo = codigo;
        }
    }

    async function api(ruta, opciones) {
        const config = opciones || {};
        const cabeceras = {};
        if (estado.clave) {
            cabeceras["Authorization"] = "Bearer " + estado.clave;
        }
        if (config.cuerpo !== undefined) {
            cabeceras["Content-Type"] = "application/json; charset=utf-8";
        }
        const respuesta = await fetch(ruta, {
            method: config.metodo || "GET",
            headers: cabeceras,
            body: config.cuerpo === undefined ? undefined : JSON.stringify(config.cuerpo)
        });
        if (!respuesta.ok) {
            let mensaje = "No se pudo completar la operación (" + respuesta.status + ").";
            try {
                const cuerpo = await respuesta.json();
                if (cuerpo && cuerpo.mensaje) {
                    mensaje = cuerpo.mensaje;
                }
            } catch (e) {
                void e;
            }
            if (respuesta.status === 401 && estado.empresa) {
                cerrarSesion(mensaje);
            }
            throw new ErrorApi(mensaje, respuesta.status);
        }
        if (config.binario) {
            return respuesta.blob();
        }
        if (respuesta.status === 204) {
            return null;
        }
        return respuesta.json();
    }

    function mostrarAviso(texto) {
        const aviso = $("aviso");
        aviso.textContent = texto;
        aviso.hidden = false;
        clearTimeout(mostrarAviso.temporizador);
        mostrarAviso.temporizador = setTimeout(() => {
            aviso.hidden = true;
        }, 3500);
    }

    function mostrarError(id, texto) {
        const caja = $(id);
        caja.textContent = texto;
        caja.hidden = !texto;
    }

    function prepararAudio() {
        if (estado.audio) {
            return;
        }
        const Contexto = window.AudioContext || window.webkitAudioContext;
        if (Contexto) {
            estado.audio = new Contexto();
        }
    }

    function sonar() {
        if (!estado.audio || !$("sonidoActivo").checked) {
            return;
        }
        const inicio = estado.audio.currentTime;
        [880, 1175].forEach((frecuencia, i) => {
            const oscilador = estado.audio.createOscillator();
            const volumen = estado.audio.createGain();
            oscilador.frequency.value = frecuencia;
            volumen.gain.setValueAtTime(0.0001, inicio + i * 0.18);
            volumen.gain.exponentialRampToValueAtTime(0.25, inicio + i * 0.18 + 0.02);
            volumen.gain.exponentialRampToValueAtTime(0.0001, inicio + i * 0.18 + 0.16);
            oscilador.connect(volumen).connect(estado.audio.destination);
            oscilador.start(inicio + i * 0.18);
            oscilador.stop(inicio + i * 0.18 + 0.17);
        });
    }

    async function ingresar(evento) {
        evento.preventDefault();
        prepararAudio();
        const usuario = $("usuarioIngreso").value.trim();
        const clave = $("claveIngreso").value;
        if (!usuario || !clave) {
            mostrarError("errorIngreso", "Escribe tu usuario y tu contraseña.");
            return;
        }
        const recordar = $("recordarIngreso").checked;
        const botonIngresar = $("botonIngresar");
        botonIngresar.disabled = true;
        try {
            estado.clave = null;
            const sesion = await api("/api/sesion", {metodo: "POST", cuerpo: {usuario: usuario, clave: clave, recordar: recordar}});
            (recordar ? localStorage : sessionStorage).setItem(CLAVE_SESION, sesion.token);
            $("claveIngreso").value = "";
            await iniciar(sesion.token, sesion.perfil);
        } catch (error) {
            mostrarError("errorIngreso", error.codigo === 401 || error.codigo === 403
                ? error.message
                : "No pudimos conectar con el servidor. " + error.message);
        } finally {
            botonIngresar.disabled = false;
        }
    }

    function esAdmin() {
        return Boolean(estado.perfil && estado.perfil.rol === "ADMIN");
    }

    async function iniciar(token, perfilConocido) {
        estado.clave = token;
        const perfil = perfilConocido || await api("/api/sesion");
        estado.perfil = perfil;
        estado.empresa = perfil.empresa;
        mostrarError("errorIngreso", "");
        $("nombreEmpresa").textContent = perfil.empresa.nombre;
        $("usuarioActual").textContent = perfil.nombre + " · " + (ROLES[perfil.rol] || perfil.rol);
        document.title = perfil.empresa.nombre + " · Panel";
        $("enlacePublico").href = perfil.empresa.urlPedidos;
        $("avisoHasNet").hidden = !perfil.empresa.usaHasNet || !esAdmin();
        document.querySelectorAll("[data-solo-admin]").forEach((nodo) => {
            nodo.hidden = !esAdmin();
        });
        $("vistaIngreso").hidden = true;
        $("vistaPanel").hidden = false;
        cambiarPestana("pedidos");
        estado.primeraCarga = true;
        estado.conocidos.clear();
        await cargarPedidos();
        programarPedidos();
    }

    async function salir() {
        try {
            await api("/api/sesion", {metodo: "DELETE"});
        } catch (error) {
            void error;
        }
        cerrarSesion("");
    }

    function cerrarSesion(mensaje) {
        clearTimeout(estado.temporizador);
        sessionStorage.removeItem(CLAVE_SESION);
        localStorage.removeItem(CLAVE_SESION);
        estado.clave = null;
        estado.empresa = null;
        estado.perfil = null;
        document.querySelectorAll("dialog[open]").forEach((d) => d.close());
        estado.qrs.forEach((url) => URL.revokeObjectURL(url));
        estado.qrs.clear();
        $("vistaPanel").hidden = true;
        $("vistaIngreso").hidden = false;
        document.title = "Panel · Agenda Ya";
        mostrarError("errorIngreso", mensaje || "");
    }

    function cambiarPestana(nombre) {
        document.querySelectorAll(".pestana").forEach((p) => {
            p.classList.toggle("pestana--activa", p.dataset.pestana === nombre);
        });
        $("pestanaPedidos").hidden = nombre !== "pedidos";
        $("pestanaMenu").hidden = nombre !== "menu";
        $("pestanaMesas").hidden = nombre !== "mesas";
        $("pestanaUsuarios").hidden = nombre !== "usuarios";
        if (nombre === "menu") {
            cargarProductos();
        } else if (nombre === "mesas") {
            cargarMesas();
        } else if (nombre === "usuarios") {
            cargarUsuarios();
        }
    }

    function programarPedidos() {
        clearTimeout(estado.temporizador);
        estado.temporizador = setTimeout(async () => {
            if (estado.empresa) {
                await cargarPedidos();
                programarPedidos();
            }
        }, INTERVALO_PEDIDOS);
    }

    async function cargarPedidos() {
        try {
            const pedidos = await api("/api/empresa/pedidos?horas=12");
            const llegaron = pedidos.filter((p) => p.estado === "POR_CONFIRMAR" && !estado.conocidos.has(p.idPedido));
            pedidos.forEach((p) => estado.conocidos.add(p.idPedido));
            if (!estado.primeraCarga && llegaron.length) {
                llegaron.forEach((p) => estado.nuevos.add(p.idPedido));
                sonar();
                mostrarAviso(llegaron.length === 1 ? "Llegó un pedido nuevo" : "Llegaron " + llegaron.length + " pedidos nuevos");
            }
            estado.primeraCarga = false;
            estado.pedidos = pedidos;
            pintarPedidos();
            $("estadoActualizacion").textContent = "Actualizado a las " + hora.format(new Date()) + ". Se actualiza solo cada 5 segundos.";
        } catch (error) {
            $("estadoActualizacion").textContent = "Sin conexión con el servidor: " + error.message + " Reintentando…";
        }
    }

    function pintarPedidos() {
        const pendientes = estado.pedidos.filter((p) => p.estado === "POR_CONFIRMAR");
        const insignia = $("contadorPendientes");
        insignia.textContent = String(pendientes.length);
        insignia.hidden = pendientes.length === 0;
        if (estado.empresa) {
            document.title = (pendientes.length ? "(" + pendientes.length + ") " : "") + estado.empresa.nombre + " · Panel";
        }
        const visibles = estado.filtro === "pendientes" ? pendientes : estado.pedidos;
        const lista = $("listaPedidos");
        lista.replaceChildren();
        if (!visibles.length) {
            lista.appendChild(elemento("p", "vacio", estado.filtro === "pendientes"
                ? "No hay pedidos por confirmar. Cuando un cliente pida desde el QR aparecerá aquí."
                : "No hay pedidos en las últimas 12 horas."));
            return;
        }
        visibles.forEach((pedido) => lista.appendChild(tarjetaPedido(pedido)));
    }

    function tarjetaPedido(pedido) {
        const tarjeta = $("plantillaPedido").content.firstElementChild.cloneNode(true);
        if (estado.nuevos.has(pedido.idPedido) && pedido.estado === "POR_CONFIRMAR") {
            tarjeta.classList.add("pedido--nuevo");
        }
        tarjeta.querySelector(".pedido__titulo").textContent = pedido.tipo === "MESA"
            ? (pedido.nombreMesa || "Mesa") : "Pedido general";
        const cliente = tarjeta.querySelector(".pedido__cliente");
        if (pedido.nombreCliente || pedido.telefonoCliente) {
            cliente.textContent = [pedido.nombreCliente, pedido.telefonoCliente].filter(Boolean).join(" · ");
        } else {
            cliente.hidden = true;
        }
        const etiqueta = tarjeta.querySelector(".estado");
        etiqueta.classList.add("estado--" + pedido.estado);
        etiqueta.textContent = {POR_CONFIRMAR: "Por confirmar", CONFIRMADO: "Confirmado", RECHAZADO: "Rechazado"}[pedido.estado];
        const fecha = new Date(pedido.fecha);
        const minutos = Math.max(0, Math.round((Date.now() - fecha.getTime()) / 60000));
        tarjeta.querySelector(".pedido__hora").textContent = "Pedido #" + pedido.idPedido + " · " + hora.format(fecha)
            + " · " + (minutos < 1 ? "hace un momento" : "hace " + minutos + " min");
        const lineas = tarjeta.querySelector(".pedido__lineas");
        pedido.lineas.forEach((linea) => {
            const item = elemento("li");
            item.append(elemento("span", "cantidad", linea.cantidad + "×"), document.createTextNode(linea.nombre));
            if (linea.observacion) {
                item.appendChild(elemento("span", "nota", "↳ " + linea.observacion));
            }
            lineas.appendChild(item);
        });
        const observaciones = tarjeta.querySelector(".pedido__observaciones");
        observaciones.textContent = pedido.observaciones ? "Nota: " + pedido.observaciones : "";
        observaciones.hidden = !pedido.observaciones;
        tarjeta.querySelector(".pedido__total").textContent = formatear(pedido.total);
        if (pedido.estado === "POR_CONFIRMAR") {
            tarjeta.querySelector(".pedido__acciones").append(
                boton("Rechazar", "boton--peligro boton--pequeno", () => cambiarEstadoPedido(pedido, "rechazar")),
                boton("Confirmar", "boton--primario boton--pequeno", () => cambiarEstadoPedido(pedido, "confirmar")));
        }
        return tarjeta;
    }

    async function cambiarEstadoPedido(pedido, accion) {
        if (accion === "rechazar" && !window.confirm("¿Rechazar el pedido #" + pedido.idPedido + "? El cliente verá que no fue aceptado.")) {
            return;
        }
        try {
            await api("/api/empresa/pedidos/" + pedido.idPedido + "/" + accion, {metodo: "POST"});
            estado.nuevos.delete(pedido.idPedido);
            mostrarAviso(accion === "confirmar" ? "Pedido confirmado" : "Pedido rechazado");
            await cargarPedidos();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    async function cargarProductos() {
        try {
            estado.productos = await api("/api/empresa/menu");
            pintarProductos();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    function pintarProductos() {
        const filtro = $("buscarProducto").value.trim().toLowerCase();
        const visibles = estado.productos.filter((p) => !filtro
            || p.nombre.toLowerCase().includes(filtro)
            || p.categoria.toLowerCase().includes(filtro)
            || p.codigo.toLowerCase().includes(filtro));
        const cuerpo = $("cuerpoProductos");
        cuerpo.replaceChildren();
        visibles.forEach((producto) => {
            const fila = elemento("tr", producto.disponible ? "" : "inactivo");
            const celdaNombre = elemento("td", "producto-celda");
            celdaNombre.append(elemento("strong", null, producto.nombre),
                elemento("small", null, producto.codigo + (producto.descripcion ? " · " + producto.descripcion : "")));
            const celdaDisponible = elemento("td");
            const interruptor = elemento("label", "interruptor");
            const casilla = document.createElement("input");
            casilla.type = "checkbox";
            casilla.checked = producto.disponible;
            casilla.setAttribute("aria-label", "Disponible");
            casilla.addEventListener("change", () => cambiarDisponible(producto, casilla));
            interruptor.appendChild(casilla);
            celdaDisponible.appendChild(interruptor);
            const celdaAcciones = elemento("td", "numero");
            if (esAdmin()) {
                celdaAcciones.appendChild(boton("Editar", "boton--secundario boton--pequeno", () => abrirProducto(producto)));
            }
            fila.append(celdaNombre, elemento("td", null, producto.categoria),
                elemento("td", "numero", formatear(producto.precio)), celdaDisponible, celdaAcciones);
            cuerpo.appendChild(fila);
        });
        $("menuVacio").hidden = estado.productos.length > 0;
        const categorias = $("listaCategorias");
        categorias.replaceChildren();
        [...new Set(estado.productos.map((p) => p.categoria))].sort().forEach((c) => {
            const opcion = document.createElement("option");
            opcion.value = c;
            categorias.appendChild(opcion);
        });
    }

    function datosProducto(producto, cambios) {
        return Object.assign({
            codigo: producto.codigo,
            nombre: producto.nombre,
            descripcion: producto.descripcion,
            categoria: producto.categoria,
            precio: producto.precio,
            imagenUrl: producto.imagenUrl,
            disponible: producto.disponible,
            orden: producto.orden
        }, cambios);
    }

    async function cambiarDisponible(producto, casilla) {
        casilla.disabled = true;
        try {
            await api("/api/empresa/menu/productos/" + producto.idProducto + "/disponible", {
                metodo: "PUT",
                cuerpo: {disponible: casilla.checked}
            });
            mostrarAviso(casilla.checked ? producto.nombre + " está disponible" : producto.nombre + " quedó no disponible");
            await cargarProductos();
        } catch (error) {
            casilla.checked = !casilla.checked;
            mostrarAviso(error.message);
        } finally {
            casilla.disabled = false;
        }
    }

    function abrirProducto(producto) {
        estado.productoEditando = producto || null;
        $("tituloProducto").textContent = producto ? "Editar producto" : "Nuevo producto";
        $("campoCodigo").hidden = Boolean(producto);
        $("productoCodigo").value = "";
        $("productoNombre").value = producto ? producto.nombre : "";
        $("productoPrecio").value = producto ? Number(producto.precio) : "";
        $("productoCategoria").value = producto ? producto.categoria : "";
        $("productoDescripcion").value = producto && producto.descripcion ? producto.descripcion : "";
        $("productoImagen").value = producto && producto.imagenUrl ? producto.imagenUrl : "";
        $("productoOrden").value = producto ? producto.orden : 0;
        $("productoDisponible").checked = producto ? producto.disponible : true;
        mostrarError("errorProducto", "");
        $("dialogoProducto").showModal();
        $("productoNombre").focus();
    }

    async function guardarProducto(evento) {
        evento.preventDefault();
        const nombre = $("productoNombre").value.trim();
        const precio = $("productoPrecio").value;
        if (!nombre || precio === "" || Number(precio) < 0) {
            mostrarError("errorProducto", "El nombre y un precio válido son obligatorios.");
            return;
        }
        const datos = {
            codigo: $("productoCodigo").value.trim() || null,
            nombre: nombre,
            descripcion: $("productoDescripcion").value.trim() || null,
            categoria: $("productoCategoria").value.trim() || null,
            precio: Number(precio),
            imagenUrl: $("productoImagen").value.trim() || null,
            disponible: $("productoDisponible").checked,
            orden: Number($("productoOrden").value || 0)
        };
        try {
            if (estado.productoEditando) {
                await api("/api/empresa/menu/productos/" + estado.productoEditando.idProducto, {metodo: "PUT", cuerpo: datos});
            } else {
                await api("/api/empresa/menu/productos", {metodo: "POST", cuerpo: datos});
            }
            $("dialogoProducto").close();
            mostrarAviso("Producto guardado");
            await cargarProductos();
        } catch (error) {
            mostrarError("errorProducto", error.message);
        }
    }

    async function urlQr(rutaApi, llave) {
        if (estado.qrs.has(llave)) {
            return estado.qrs.get(llave);
        }
        const imagen = await api(rutaApi, {binario: true});
        const url = URL.createObjectURL(imagen);
        estado.qrs.set(llave, url);
        return url;
    }

    function liberarQrs(llavesVigentes) {
        estado.qrs.forEach((url, llave) => {
            if (!llavesVigentes.has(llave)) {
                URL.revokeObjectURL(url);
                estado.qrs.delete(llave);
            }
        });
    }

    async function cargarMesas() {
        try {
            estado.mesas = await api("/api/empresa/mesas");
            const llaves = new Set(estado.mesas.map((m) => m.url));
            llaves.add(estado.empresa.urlPedidos);
            liberarQrs(llaves);
            $("enlaceGeneral").textContent = estado.empresa.urlPedidos;
            $("enlaceGeneral").href = estado.empresa.urlPedidos;
            $("qrGeneral").src = await urlQr("/api/empresa/qr", estado.empresa.urlPedidos);
            pintarMesas();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    function pintarMesas() {
        const lista = $("listaMesas");
        lista.replaceChildren();
        $("mesasVacio").hidden = estado.mesas.length > 0;
        estado.mesas.forEach((mesa) => {
            const tarjeta = elemento("article", "tarjeta mesa" + (mesa.activa ? "" : " mesa--inactiva"));
            const imagen = elemento("img", "qr");
            imagen.alt = "Código QR de " + mesa.nombre;
            urlQr("/api/empresa/mesas/" + mesa.idMesa + "/qr", mesa.url).then((url) => {
                imagen.src = url;
            }).catch(() => {
                imagen.alt = "No se pudo cargar el QR";
            });
            const acciones = elemento("div", "mesa__acciones");
            acciones.append(
                boton("Editar", "boton--secundario boton--pequeno", () => abrirMesa(mesa)),
                boton("Descargar", "boton--secundario boton--pequeno", () => descargarQr(mesa.url, mesa.nombre)),
                boton("Nuevo QR", "boton--secundario boton--pequeno", () => regenerarQr(mesa)),
                boton(mesa.activa ? "Desactivar" : "Activar",
                    mesa.activa ? "boton--peligro boton--pequeno" : "boton--primario boton--pequeno",
                    () => cambiarMesaActiva(mesa)));
            tarjeta.append(imagen, elemento("h3", null, mesa.nombre),
                elemento("p", "texto-secundario texto-pequeno",
                    (mesa.ubicacion ? mesa.ubicacion + " · " : "") + (mesa.activa ? "Recibe pedidos" : "Inactiva")),
                acciones);
            lista.appendChild(tarjeta);
        });
    }

    function nombreArchivo(texto) {
        return "qr-" + texto.toLowerCase().normalize("NFD").replace(/[̀-ͯ]/g, "")
            .replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "") + ".png";
    }

    function descargarQr(llave, nombre) {
        const url = estado.qrs.get(llave);
        if (!url) {
            mostrarAviso("El QR todavía se está cargando, intenta de nuevo.");
            return;
        }
        const enlace = document.createElement("a");
        enlace.href = url;
        enlace.download = nombreArchivo(nombre);
        enlace.click();
    }

    async function regenerarQr(mesa) {
        if (!window.confirm("¿Generar un QR nuevo para " + mesa.nombre + "? El QR impreso actual dejará de funcionar y tendrás que imprimir el nuevo.")) {
            return;
        }
        try {
            await api("/api/empresa/mesas/" + mesa.idMesa + "/token", {metodo: "POST"});
            mostrarAviso("QR nuevo generado para " + mesa.nombre);
            await cargarMesas();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    async function cambiarMesaActiva(mesa) {
        try {
            await api("/api/empresa/mesas/" + mesa.idMesa, {
                metodo: "PUT",
                cuerpo: {nombre: mesa.nombre, ubicacion: mesa.ubicacion, activa: !mesa.activa}
            });
            mostrarAviso(mesa.nombre + (mesa.activa ? " ya no recibe pedidos" : " recibe pedidos de nuevo"));
            await cargarMesas();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    function abrirMesa(mesa) {
        estado.mesaEditando = mesa || null;
        $("tituloMesa").textContent = mesa ? "Editar mesa" : "Nueva mesa";
        $("mesaNombre").value = mesa ? mesa.nombre : "";
        $("mesaUbicacion").value = mesa && mesa.ubicacion ? mesa.ubicacion : "";
        $("mesaActiva").checked = mesa ? mesa.activa : true;
        $("campoMesaActiva").hidden = !mesa;
        mostrarError("errorMesa", "");
        $("dialogoMesa").showModal();
        $("mesaNombre").focus();
    }

    async function guardarMesa(evento) {
        evento.preventDefault();
        const nombre = $("mesaNombre").value.trim();
        if (!nombre) {
            mostrarError("errorMesa", "El nombre de la mesa es obligatorio.");
            return;
        }
        const ubicacion = $("mesaUbicacion").value.trim() || null;
        try {
            if (estado.mesaEditando) {
                await api("/api/empresa/mesas/" + estado.mesaEditando.idMesa, {
                    metodo: "PUT",
                    cuerpo: {nombre: nombre, ubicacion: ubicacion, activa: $("mesaActiva").checked}
                });
            } else {
                await api("/api/empresa/mesas", {metodo: "POST", cuerpo: {nombre: nombre, ubicacion: ubicacion}});
            }
            $("dialogoMesa").close();
            mostrarAviso("Mesa guardada");
            await cargarMesas();
        } catch (error) {
            mostrarError("errorMesa", error.message);
        }
    }

    function tarjetaImpresion(urlImagen, titulo, detalle) {
        const tarjeta = elemento("div", "tarjeta-impresion");
        const imagen = document.createElement("img");
        imagen.src = urlImagen;
        imagen.alt = "";
        tarjeta.append(imagen, elemento("h2", null, titulo), elemento("p", null, detalle));
        return tarjeta;
    }

    async function imprimir() {
        try {
            const zona = $("zonaImpresion");
            zona.replaceChildren();
            const activas = estado.mesas.filter((m) => m.activa);
            for (const mesa of activas) {
                const url = await urlQr("/api/empresa/mesas/" + mesa.idMesa + "/qr", mesa.url);
                zona.appendChild(tarjetaImpresion(url, mesa.nombre, "Escanea para ver el menú y pedir desde tu mesa"));
            }
            zona.appendChild(tarjetaImpresion(await urlQr("/api/empresa/qr", estado.empresa.urlPedidos),
                estado.empresa.nombre, "Escanea para hacer tu pedido"));
            await Promise.all([...zona.querySelectorAll("img")].map((img) => img.decode().catch(() => null)));
            window.print();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    async function cargarUsuarios() {
        try {
            estado.usuarios = await api("/api/empresa/usuarios");
            pintarUsuarios();
        } catch (error) {
            mostrarAviso(error.message);
        }
    }

    function pintarUsuarios() {
        const cuerpo = $("cuerpoUsuarios");
        cuerpo.replaceChildren();
        estado.usuarios.forEach((usuario) => {
            const fila = elemento("tr", usuario.activo ? "" : "inactivo");
            const celdaNombre = elemento("td", "producto-celda");
            celdaNombre.appendChild(elemento("strong", null, usuario.nombre));
            if (usuario.idUsuario === estado.perfil.idUsuario) {
                celdaNombre.appendChild(elemento("small", null, "Tú"));
            }
            const celdaRol = elemento("td");
            celdaRol.appendChild(elemento("span", "rol rol--" + usuario.rol, ROLES[usuario.rol] || usuario.rol));
            let textoEstado = usuario.activo ? "Activo" : "Inactivo";
            if (usuario.bloqueadoHasta && new Date(usuario.bloqueadoHasta) > new Date()) {
                textoEstado = "Bloqueado por intentos";
            }
            const celdaAcciones = elemento("td", "numero");
            celdaAcciones.appendChild(boton("Editar", "boton--secundario boton--pequeno", () => abrirUsuario(usuario)));
            fila.append(celdaNombre, elemento("td", null, usuario.usuario), celdaRol, elemento("td", null, textoEstado),
                elemento("td", null, usuario.ultimoIngreso ? fechaHora.format(new Date(usuario.ultimoIngreso)) : "Nunca"),
                celdaAcciones);
            cuerpo.appendChild(fila);
        });
    }

    function abrirUsuario(usuario) {
        estado.usuarioEditando = usuario || null;
        const propio = Boolean(usuario) && usuario.idUsuario === estado.perfil.idUsuario;
        $("tituloUsuario").textContent = usuario ? "Editar usuario" : "Nuevo usuario";
        $("usuarioNombre").value = usuario ? usuario.nombre : "";
        $("usuarioLogin").value = usuario ? usuario.usuario : "";
        $("usuarioLogin").disabled = Boolean(usuario);
        $("usuarioRol").value = usuario ? usuario.rol : "MESERO";
        $("usuarioRol").disabled = propio;
        $("usuarioClave").value = "";
        $("etiquetaUsuarioClave").textContent = usuario
            ? "Nueva contraseña (déjala vacía para no cambiarla)"
            : "Contraseña * (mínimo 8 caracteres)";
        $("usuarioActivo").checked = usuario ? usuario.activo : true;
        $("campoUsuarioActivo").hidden = !usuario || propio;
        mostrarError("errorUsuario", "");
        $("dialogoUsuario").showModal();
        $("usuarioNombre").focus();
    }

    async function guardarUsuario(evento) {
        evento.preventDefault();
        const nombre = $("usuarioNombre").value.trim();
        const clave = $("usuarioClave").value;
        const editando = estado.usuarioEditando;
        if (!nombre) {
            mostrarError("errorUsuario", "Escribe el nombre.");
            return;
        }
        if (!editando && !$("usuarioLogin").value.trim()) {
            mostrarError("errorUsuario", "Escribe el usuario para ingresar.");
            return;
        }
        if ((!editando || clave) && clave.length < 8) {
            mostrarError("errorUsuario", "La contraseña debe tener mínimo 8 caracteres.");
            return;
        }
        try {
            if (editando) {
                await api("/api/empresa/usuarios/" + editando.idUsuario, {
                    metodo: "PUT",
                    cuerpo: {
                        nombre: nombre,
                        rol: $("usuarioRol").value,
                        activo: $("usuarioActivo").checked,
                        nuevaClave: clave || null
                    }
                });
            } else {
                await api("/api/empresa/usuarios", {
                    metodo: "POST",
                    cuerpo: {usuario: $("usuarioLogin").value.trim(), nombre: nombre, rol: $("usuarioRol").value, clave: clave}
                });
            }
            $("dialogoUsuario").close();
            mostrarAviso("Usuario guardado");
            await cargarUsuarios();
        } catch (error) {
            mostrarError("errorUsuario", error.message);
        }
    }

    function abrirMiClave() {
        $("claveActual").value = "";
        $("claveNueva").value = "";
        $("claveRepetida").value = "";
        mostrarError("errorClave", "");
        $("dialogoClave").showModal();
        $("claveActual").focus();
    }

    async function guardarMiClave(evento) {
        evento.preventDefault();
        const nueva = $("claveNueva").value;
        if (nueva.length < 8) {
            mostrarError("errorClave", "La contraseña nueva debe tener mínimo 8 caracteres.");
            return;
        }
        if (nueva !== $("claveRepetida").value) {
            mostrarError("errorClave", "Las contraseñas nuevas no coinciden.");
            return;
        }
        try {
            await api("/api/sesion/clave", {metodo: "PUT", cuerpo: {actual: $("claveActual").value, nueva: nueva}});
            $("dialogoClave").close();
            mostrarAviso("Contraseña cambiada");
        } catch (error) {
            mostrarError("errorClave", error.message);
        }
    }

    $("formularioIngreso").addEventListener("submit", ingresar);
    $("botonSalir").addEventListener("click", salir);
    $("botonMiClave").addEventListener("click", abrirMiClave);
    $("formularioClave").addEventListener("submit", guardarMiClave);
    $("botonNuevoUsuario").addEventListener("click", () => abrirUsuario(null));
    $("formularioUsuario").addEventListener("submit", guardarUsuario);
    document.querySelectorAll(".pestana").forEach((p) => p.addEventListener("click", () => cambiarPestana(p.dataset.pestana)));
    document.querySelectorAll("[data-filtro]").forEach((chip) => chip.addEventListener("click", () => {
        document.querySelectorAll("[data-filtro]").forEach((c) => c.classList.toggle("chip--activo", c === chip));
        estado.filtro = chip.dataset.filtro;
        pintarPedidos();
    }));
    $("sonidoActivo").addEventListener("change", () => {
        prepararAudio();
        if (estado.audio && estado.audio.state === "suspended") {
            estado.audio.resume();
        }
    });
    $("buscarProducto").addEventListener("input", pintarProductos);
    $("botonNuevoProducto").addEventListener("click", () => abrirProducto(null));
    $("formularioProducto").addEventListener("submit", guardarProducto);
    $("botonNuevaMesa").addEventListener("click", () => abrirMesa(null));
    $("formularioMesa").addEventListener("submit", guardarMesa);
    $("botonImprimir").addEventListener("click", imprimir);
    $("descargarQrGeneral").addEventListener("click", () => descargarQr(estado.empresa.urlPedidos, estado.empresa.nombre));
    document.querySelectorAll("[data-cerrar]").forEach((b) => b.addEventListener("click", () => b.closest("dialog").close()));
    document.addEventListener("click", prepararAudio, {once: true});

    const guardada = sessionStorage.getItem(CLAVE_SESION) || localStorage.getItem(CLAVE_SESION);
    if (guardada) {
        iniciar(guardada).catch((error) => cerrarSesion(error.codigo === 401 || error.codigo === 403 ? error.message : ""));
    }
})();
