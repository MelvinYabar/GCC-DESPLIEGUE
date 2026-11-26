function doGet() {
  return HtmlService.createHtmlOutputFromFile('Index').setTitle('Registro NBA');
}

function listarJugadores() {
  return llamarApi_('get', '');
}

function guardarJugador(id, datos) {
  return id
    ? llamarApi_('put', '/' + encodeURIComponent(id), datos)
    : llamarApi_('post', '', datos);
}

function eliminarJugador(id) {
  return llamarApi_('delete', '/' + encodeURIComponent(id));
}

function llamarApi_(metodo, ruta, datos) {
  const base = PropertiesService.getScriptProperties().getProperty('API_BASE_URL');
  if (!base || !/^https:\/\//i.test(base.trim())) {
    throw new Error('Configura API_BASE_URL con la dirección HTTPS de Spring Boot.');
  }

  const opciones = {
    method: metodo,
    muteHttpExceptions: true,
    followRedirects: false
  };

  if (datos) {
    opciones.contentType = 'application/json';
    opciones.payload = JSON.stringify(datos);
  }

  const respuesta = UrlFetchApp.fetch(base.trim().replace(/\/+$/, '') + '/api/jugadores' + ruta, opciones);
  const estado = respuesta.getResponseCode();
  if (estado === 204) return null;
  if (estado === 400) throw new Error('Revisa los datos del jugador.');
  if (estado === 404) throw new Error('No se encontró el jugador o la ruta de la API.');
  if (estado < 200 || estado >= 300) {
    throw new Error('La API devolvió HTTP ' + estado + '. Revisa la URL y el puerto de Codespaces.');
  }
  try {
    return JSON.parse(respuesta.getContentText());
  } catch (error) {
    throw new Error('La API devolvió una respuesta distinta de JSON. Revisa la URL y el acceso al puerto.');
  }
}
