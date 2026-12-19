# boveda-ms-foro

Microservicio del foro de Bóveda Mítica: categorías por edición, temas, comentarios, búsqueda y las acciones que aplica moderación (ocultar, fijar, cerrar y restringir usuarios). Puerto 8084, esquema Oracle `BOVEDA_FORO`.

Lo generé con `boveda-arquetipo` 1.0.0:

```bash
mvn archetype:generate -DarchetypeGroupId=cl.boveda -DarchetypeArtifactId=boveda-microservicio-archetype \
  -DarchetypeVersion=1.0.0 -DgroupId=cl.boveda -DartifactId=boveda-ms-foro -Dversion=1.0.0 \
  -Dpackage=cl.boveda.foro -DnombreServicio=foro -Dpuerto=8084 -Desquema=BOVEDA_FORO \
  -DinteractiveMode=false
```

## Endpoints públicos (gateway)

Todas las respuestas usan el formato `{exito, mensaje, datos, fecha}`. Las lecturas no requieren sesión.

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| GET | `/api/foro/categorias` | Público | Categorías activas con la cantidad de temas visibles |
| POST / PUT | `/api/foro/categorias[/{id}]` | ADMIN | Crea o actualiza una categoría |
| GET | `/api/foro/temas?categoria=&texto=&autor=&productoId=` | Público | Búsqueda de temas, fijados primero y después por actividad |
| GET | `/api/foro/temas/{id}` | Público | Tema con sus comentarios visibles |
| POST | `/api/foro/temas` | Autenticado | Publica un tema, opcionalmente asociado a un producto |
| PUT / DELETE | `/api/foro/temas/{id}` | Autor (editar), autor o ADMIN (eliminar) | Edita o elimina el tema |
| POST | `/api/foro/temas/{id}/comentarios` | Autenticado | Comenta un tema abierto |
| GET / PUT / DELETE | `/api/foro/comentarios/{id}` | Público / autor / autor o ADMIN | Consulta, edita o elimina un comentario |
| PATCH | `/api/foro/temas/{id}/visibilidad`, `/fijar`, `/cerrar` | MODERADOR o ADMIN | Acciones de moderación sobre el tema |
| PATCH | `/api/foro/comentarios/{id}/visibilidad` | MODERADOR o ADMIN | Oculta o restaura un comentario |

Con `incluirOcultos=true` un moderador también ve los temas ocultos. Con `incluirInactivas=true` un administrador ve las categorías desactivadas.

Swagger UI: `http://localhost:8084/swagger-ui.html`.

## Endpoints internos (ms-moderacion)

El gateway no publica `/interno`. Cada llamada debe traer la cabecera `X-Clave-Interna`.

| Método | Ruta | Uso |
| --- | --- | --- |
| GET | `/interno/foro/contenido/{TEMA\|COMENTARIO}/{id}` | Autor y extracto del contenido reportado |
| PATCH | `/interno/foro/contenido/{TEMA\|COMENTARIO}/{id}/visibilidad` | Oculta o restaura el contenido al resolver un reporte |
| PUT | `/interno/foro/restricciones/{usuarioId}` | Suspende (`hasta`) o banea (`hasta` nulo) y puede ocultar todo su contenido |
| DELETE | `/interno/foro/restricciones/{usuarioId}` | Levanta la restricción |

## Reglas

- El contenido oculto no se borra: sigue disponible para moderación y deja de contar en los totales públicos.
- Un usuario con restricción vigente puede leer, pero no publicar ni editar. El mensaje indica hasta cuándo dura y el motivo.
- En un tema cerrado u oculto no se puede comentar ni editar.
- Solo el autor edita. El autor o un administrador elimina.
- El contador de comentarios del tema solo considera los comentarios visibles.

## Base de datos

Ejecutar conectado como `BOVEDA_FORO`:

1. `db/01_esquema.sql`: crea `categorias`, `temas`, `comentarios` y `restricciones`.
2. `db/02_datos.sql`: carga 5 categorías, 3 temas y 2 comentarios de demostración.

## Variables de entorno

| Variable | Uso |
| --- | --- |
| `PUERTO` | Puerto HTTP (8084) |
| `DB_URL` | URL JDBC con `TNS_ADMIN` apuntando al Wallet |
| `DB_USUARIO` | Usuario del esquema (`BOVEDA_FORO`) |
| `DB_CLAVE` | Clave del esquema |
| `JWT_SECRETO` | Secreto HS256 compartido con ms-usuarios |
| `CLAVE_INTERNA` | Clave compartida con ms-moderacion |

## Pruebas y cobertura

```bash
mvn verify
```

Las pruebas cubren los permisos por rol en los controladores, la visibilidad para visitantes y moderadores, las restricciones de publicación, el ocultamiento masivo de un usuario baneado, los endpoints internos con y sin clave, y la búsqueda con Specification contra H2. JaCoCo falla el build bajo 80% de líneas.

```bash
mvn verify sonar:sonar -Dsonar.token=TU_TOKEN
```
