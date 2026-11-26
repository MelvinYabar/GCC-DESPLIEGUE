# NBA Jugadores API - Spring Boot

Página de Google Apps Script para administrar jugadores de la NBA. Spring Boot guarda los registros en la tabla `jugadores` de H2. La tabla tiene seis columnas: ID, nombre, equipo, posición, puntos por partido y número de triples. La base empieza vacía y conserva los registros en `data/nba.mv.db` al reiniciar la aplicación en el mismo entorno.

| Acción | Método y ruta | Respuesta |
| --- | --- | --- |
| Listar | `GET /api/jugadores` | `200 OK` |
| Crear | `POST /api/jugadores` | `201 Created` |
| Editar | `PUT /api/jugadores/{id}` | `200 OK` |
| Eliminar | `DELETE /api/jugadores/{id}` | `204 No Content` |

## Ejecutar en Codespaces

1. Abre la rama del CRUD en GitHub Codespaces y ejecuta `mvn spring-boot:run`.
2. En **Ports**, comprueba que `8080` esté reenviado. Para que Google Apps Script pueda acceder, usa la dirección HTTPS del reenvío público de demostración. Mantén el protocolo del servicio interno como HTTP.
3. Abre `/api/jugadores` con la dirección reenviada. Debe devolver JSON, inicialmente `[]`. El reenvío local `127.0.0.1` -> Codespaces sirve en tu PC. Las llamadas de Apps Script se realizan desde Google y usan la URL HTTPS externa.
4. Usa datos de prueba y vuelve a poner el puerto en privado después de la demostración. La API de demostración permite escribir a quien pueda alcanzar el puerto.

## Configurar Google Apps Script

1. Copia `apps-script/Code.gs` en el archivo de secuencia de comandos del proyecto y `apps-script/Index.html` en un archivo HTML llamado `Index`.
2. En **Configuración del proyecto → Propiedades de la secuencia de comandos**, agrega `API_BASE_URL` con la dirección HTTPS de Codespaces, sin `/api/jugadores`.
3. Ve a **Implementar → Nueva implementación → Aplicación web**. Elige ejecutar como tú y, para presentar desde tu cuenta, restringe el acceso a **Solo yo**. Autoriza la conexión externa cuando Google la solicite y abre el enlace de la implementación.
4. Registra un jugador, comprueba que aparece en la tabla, cambia sus triples y elimínalo. Usa otro registro de prueba si quieres mostrar que sigue presente tras reiniciar Spring Boot.

## Explicación para clase

- `Index.html` contiene el formulario y la tabla. Usa `google.script.run` para llamar a las funciones de `Code.gs`.
- `Code.gs` llama a Spring Boot mediante `UrlFetchApp`. Si hay un ID de edición, envía `PUT`. En otro caso, envía `POST`.
- `JugadorController` recibe las peticiones y usa `JugadorRepository` para leer o cambiar la tabla. `Jugador` define sus campos y validaciones. H2 genera el ID al crear una fila.
- Si piden un cambio rápido, ajusta el máximo de puntos en `Jugador.java` y el atributo `max` del formulario en `Index.html`. Si piden mostrar de más a menos triples, cambia el orden de `findAll` en `JugadorController`.

Ejecuta `mvn test` para comprobar los cuatro métodos contra una base H2 de pruebas.
