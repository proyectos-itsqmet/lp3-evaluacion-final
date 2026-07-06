const API_BASE = "http://localhost:8080/api";

let auth = { user: null, pass: null };

const STORAGE_KEY = "medicare_auth";

const loginView = document.getElementById("loginView");
const mainView = document.getElementById("mainView");
const loginMensaje = document.getElementById("loginMensaje");
const respuesta = document.getElementById("respuesta");
const tablaMedicos = document.getElementById("tablaMedicos");
const tablaPacientes = document.getElementById("tablaPacientes");

function authHeader(user = auth.user, pass = auth.pass) {
  return { Authorization: "Basic " + btoa(user + ":" + pass) };
}

async function apiRequest(path, options = {}) {
  const headers = { ...(options.headers || {}), ...authHeader() };

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });

  const texto = await res.text();
  let body;
  try {
    body = texto ? JSON.parse(texto) : null;
  } catch {
    body = texto;
  }
  return { ok: res.ok, status: res.status, body };
}

function mostrarRespuesta(status, contenido, ok) {
  const clase = ok ? "respuesta-ok" : "respuesta-error";
  const detalle =
    typeof contenido === "string"
      ? contenido
      : JSON.stringify(contenido, null, 2);
  respuesta.innerHTML = `
    <div class="${clase}">
      <strong>HTTP ${status}</strong>
      <pre>${detalle}</pre>
    </div>`;
}

function mostrarErrorConexion() {
  respuesta.innerHTML = `
    <div class="respuesta-error">
      No se pudo conectar con la API. Verifica que el backend esté corriendo en
      <code>http://localhost:8080</code>.
    </div>`;
}

function renderTabla(contenedor, datos, columnas, vacioMsg) {
  if (!Array.isArray(datos) || datos.length === 0) {
    contenedor.innerHTML = `<p class="info">${vacioMsg}</p>`;
    return;
  }

  const encabezado = columnas.map((c) => `<th>${c.label}</th>`).join("");
  const filas = datos
    .map((item) => {
      const celdas = columnas
        .map((c) => `<td>${leerCampo(item, c.key) ?? ""}</td>`)
        .join("");
      return `<tr>${celdas}</tr>`;
    })
    .join("");

  contenedor.innerHTML = `
    <p class="info">${datos.length} registro(s)</p>
    <table>
      <thead><tr>${encabezado}</tr></thead>
      <tbody>${filas}</tbody>
    </table>`;
}

function leerCampo(obj, ruta) {
  return ruta.split(".").reduce((valor, clave) => valor?.[clave], obj);
}

function mostrarLogin() {
  loginView.hidden = false;
  mainView.hidden = true;
}

function mostrarPrincipal() {
  loginView.hidden = true;
  mainView.hidden = false;
  document.getElementById("usuarioActual").textContent = auth.user;
}

async function iniciarSesion() {
  const user = document.getElementById("usuario").value.trim();
  const pass = document.getElementById("contrasena").value;
  loginMensaje.innerHTML = "";

  if (!user || !pass) {
    loginMensaje.innerHTML = `<p class="respuesta-error">Ingresa usuario y contraseña.</p>`;
    return;
  }

  try {
    const res = await fetch(`${API_BASE}/medicos`, {
      headers: authHeader(user, pass),
    });

    if (res.status === 200) {
      guardarSesion(user, pass);
      mostrarPrincipal();
      mostrarRespuesta(200, `Bienvenido, ${user}.`, true);
    } else if (res.status === 401) {
      loginMensaje.innerHTML = `<p class="respuesta-error">Usuario o contraseña incorrectos.</p>`;
    } else {
      loginMensaje.innerHTML = `<p class="respuesta-error">No se pudo iniciar sesión (HTTP ${res.status}).</p>`;
    }
  } catch {
    loginMensaje.innerHTML = `<p class="respuesta-error">No se pudo conectar con la API. ¿El backend está corriendo en http://localhost:8080?</p>`;
  }
}

function guardarSesion(user, pass) {
  auth = { user, pass };
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(auth));
}

function cerrarSesion() {
  auth = { user: null, pass: null };
  sessionStorage.removeItem(STORAGE_KEY);
  document.getElementById("contrasena").value = "";
  mostrarLogin();
}

function sesionInvalida() {
  cerrarSesion();
  loginMensaje.innerHTML = `<p class="respuesta-error">Tu sesión no es válida. Inicia sesión de nuevo.</p>`;
}

async function listarMedicos() {
  try {
    const { ok, status, body } = await apiRequest("/medicos");
    if (status === 401) return sesionInvalida();

    mostrarRespuesta(status, ok ? "Médicos obtenidos." : body, ok);
    if (ok) {
      renderTabla(
        tablaMedicos,
        body,
        [
          { key: "id", label: "ID" },
          { key: "nombre", label: "Nombre" },
          { key: "apellido", label: "Apellido" },
          { key: "cedula", label: "Cédula" },
          { key: "perfil.especialidad", label: "Especialidad" },
        ],
        "No hay médicos registrados.",
      );
    }
  } catch {
    mostrarErrorConexion();
  }
}

async function crearMedico() {
  const body = {
    nombre: document.getElementById("medNombre").value.trim(),
    apellido: document.getElementById("medApellido").value.trim(),
    cedula: document.getElementById("medCedula").value.trim(),
    perfil: {
      telefono: document.getElementById("medTelefono").value.trim(),
      email: document.getElementById("medEmail").value.trim(),
      especialidad: document.getElementById("medEspecialidad").value.trim(),
    },
  };

  try {
    const {
      ok,
      status,
      body: resp,
    } = await apiRequest("/medicos", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });

    if (status === 201) {
      mostrarRespuesta(201, "Médico creado correctamente.", true);
      document.getElementById("formMedico").reset();
      listarMedicos();
    } else if (status === 403) {
      mostrarRespuesta(
        403,
        "No tienes permisos para crear (se requiere rol ADMIN).",
        false,
      );
    } else if (status === 400) {
      mostrarRespuesta(
        400,
        resp ?? "Datos inválidos. Revisa los campos.",
        false,
      );
    } else if (status === 401) {
      sesionInvalida();
    } else {
      mostrarRespuesta(status, resp, ok);
    }
  } catch {
    mostrarErrorConexion();
  }
}

async function listarPacientes() {
  try {
    const { ok, status, body } = await apiRequest("/pacientes");
    if (status === 401) return sesionInvalida();

    mostrarRespuesta(status, ok ? "Pacientes obtenidos." : body, ok);
    if (ok) {
      renderTabla(
        tablaPacientes,
        body,
        [
          { key: "id", label: "ID" },
          { key: "nombre", label: "Nombre" },
          { key: "apellido", label: "Apellido" },
          { key: "cedula", label: "Cédula" },
          { key: "telefono", label: "Teléfono" },
        ],
        "No hay pacientes registrados.",
      );
    }
  } catch {
    mostrarErrorConexion();
  }
}

async function crearPaciente() {
  const body = {
    nombre: document.getElementById("pacNombre").value.trim(),
    apellido: document.getElementById("pacApellido").value.trim(),
    cedula: document.getElementById("pacCedula").value.trim(),
    telefono: document.getElementById("pacTelefono").value.trim(),
  };

  try {
    const {
      ok,
      status,
      body: resp,
    } = await apiRequest("/pacientes", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });

    if (status === 201) {
      mostrarRespuesta(201, "Paciente creado correctamente.", true);
      document.getElementById("formPaciente").reset();
      listarPacientes();
    } else if (status === 403) {
      mostrarRespuesta(
        403,
        "No tienes permisos para crear (se requiere rol ADMIN).",
        false,
      );
    } else if (status === 400) {
      mostrarRespuesta(
        400,
        resp ?? "Datos inválidos. Revisa los campos.",
        false,
      );
    } else if (status === 401) {
      sesionInvalida();
    } else {
      mostrarRespuesta(status, resp, ok);
    }
  } catch {
    mostrarErrorConexion();
  }
}

(function init() {
  const guardado = sessionStorage.getItem(STORAGE_KEY);
  if (guardado) {
    auth = JSON.parse(guardado);
    mostrarPrincipal();
  } else {
    mostrarLogin();
  }
})();
