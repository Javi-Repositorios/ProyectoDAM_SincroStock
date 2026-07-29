const urlBase = "/api/articulos"; // Usar ruta relativa para evitar bloqueos por CORS/Nginx

// Función auxiliar para obtener el token en tiempo real
function getToken() {
    const t = localStorage.getItem('token');
    if (!t) {
        location.href = '/index.html';
    }
    return t;
}

// 1. CARGAR ARTÍCULOS
async function cargarArticulos() {
    try {
        const res = await fetch(urlBase, {
            headers: { 'Authorization': 'Bearer ' + getToken() }
        });
        
        if (res.status === 401 || res.status === 403) {
            logout();
            return;
        }
        
        const articulos = await res.json();
        const tabla = document.getElementById('tabla-articulos');
        
        let htmlFinal = "";

        for (const art of articulos) {
            const nombreEscapado = art.nombre.replace(/'/g, "\\'");

            htmlFinal += `
                <tr>
                    <td>${art.id_articulo}</td>
                    <td>${art.nombre}</td>
                    <td>${art.stock_disponible}</td>
                    <td>${art.precio.toFixed(2)}€</td>
                    <td class="celda-acciones">
                        <button class="btn btn-edit" onclick="prepararEdicion(${art.id_articulo}, '${nombreEscapado}', ${art.precio}, ${art.stock_disponible})">Editar</button>
                        <button class="btn btn-delete" onclick="borrarArticulo(${art.id_articulo})">Borrar</button>
                    </td>
                </tr>`;
        }

        tabla.innerHTML = htmlFinal;

    } catch (e) { 
        console.error("Error cargando artículos", e);
        document.getElementById('tabla-articulos').innerHTML = '<tr><td colspan="5">Error al conectar con el servidor</td></tr>';
    }
}

// 2. GUARDAR O ACTUALIZAR
async function guardarArticulo() {
    const id = document.getElementById('articulo-id').value;
    
    const articuloData = {
        nombre: document.getElementById('nombre').value,
        precio: parseFloat(document.getElementById('precio').value),
        stock_disponible: parseInt(document.getElementById('stock').value)
    };

    if (id) {
        articuloData.id_articulo = parseInt(id); 
    }

    const metodo = id ? 'PUT' : 'POST';
    const url = id ? `${urlBase}/${id}` : urlBase;

    try {
        const res = await fetch(url, {
            method: metodo,
            headers: { 
                'Authorization': 'Bearer ' + getToken(),
                'Content-Type': 'application/json' 
            },
            body: JSON.stringify(articuloData)
        });

        if (res.ok) {
            alert(id ? "Artículo actualizado" : "Artículo creado");
            resetForm();
            cargarArticulos();
        } else {
            alert("Error al guardar: HTTP " + res.status);
        }
    } catch (error) {
        console.error(error);
        alert("Error de conexión");
    }
}

// 3. BORRAR
async function borrarArticulo(id) {
    if (!confirm("¿Eliminar artículo?")) return;
    try {
        const res = await fetch(`${urlBase}/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': 'Bearer ' + getToken() }
        });
        if (res.ok) {
            cargarArticulos();
        } else {
            alert("Error al eliminar: HTTP " + res.status);
        }
    } catch (e) { 
        console.error(e); 
    }
}

// 4. UTILIDADES
function prepararEdicion(id, nombre, precio, stock) {
    document.getElementById('articulo-id').value = id;
    document.getElementById('nombre').value = nombre;
    document.getElementById('precio').value = precio;
    document.getElementById('stock').value = stock;
    document.getElementById('btn-submit').innerText = "Actualizar Artículo";
    document.getElementById('btn-cancelar').style.display = "inline-block";
}

function resetForm() {
    if (formulario) formulario.reset();
    document.getElementById('articulo-id').value = "";
    document.getElementById('btn-submit').innerText = "Guardar Artículo";
    document.getElementById('btn-cancelar').style.display = "none";
}

function logout() {
    localStorage.clear();
    location.href = '/index.html';
}

document.addEventListener('DOMContentLoaded', () => {
    getToken();
    cargarArticulos();
});