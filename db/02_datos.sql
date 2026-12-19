-- Datos iniciales del foro. Ejecutar después de 01_esquema.sql.
-- Los autor_id corresponden a las cuentas de demostración de ms-usuarios (1 admin, 2 moderador, 3 cliente)
-- y los producto_id al orden de carga de ms-catalogo.

INSERT INTO categorias (nombre, slug, descripcion, edicion_codigo, orden)
VALUES ('Anuncios', 'anuncios', 'Novedades de la tienda, preventas y torneos.', NULL, 1);
INSERT INTO categorias (nombre, slug, descripcion, edicion_codigo, orden)
VALUES ('Primera Era', 'primera-era', 'Mazos, combos y dudas de reglas de la Primera Era.', 'PRIMERA_ERA', 2);
INSERT INTO categorias (nombre, slug, descripcion, edicion_codigo, orden)
VALUES ('Primer Bloque', 'primer-bloque', 'Estrategias y cartas de Espada Sagrada, Helénica, Dominios de Ra y más.', 'PRIMER_BLOQUE', 3);
INSERT INTO categorias (nombre, slug, descripcion, edicion_codigo, orden)
VALUES ('Imperio', 'imperio', 'Formato Imperio: mazos competitivos y novedades.', 'IMPERIO', 4);
INSERT INTO categorias (nombre, slug, descripcion, edicion_codigo, orden)
VALUES ('Intercambios', 'intercambios', 'Busca y ofrece cartas entre jugadores. Respeta las normas de la comunidad.', NULL, 5);

INSERT INTO temas (categoria_id, titulo, contenido, autor_id, autor_nombre, producto_id, fijado, cantidad_comentarios)
VALUES (1, 'Normas de la comunidad', 'Antes de publicar, revisa las normas: respeto entre jugadores, nada de spam ni ventas fuera de la tienda y sin datos personales en los temas. Los reportes los revisa el equipo de moderación.', 1, 'admin', NULL, 1, 0);
INSERT INTO temas (categoria_id, titulo, contenido, autor_id, autor_nombre, producto_id, cantidad_comentarios)
VALUES (2, '¿Vale la pena Mundos Perdidos: Locura de Dragón?', 'Estoy pensando en comprar Locura de Dragón para mi mazo de Ragnarök en Primera Era Extendido. ¿Alguien probó las cartas nuevas en torneo? ¿Qué tal rinden contra mazos de aliados rápidos?', 3, 'cliente', 5, 2);
INSERT INTO temas (categoria_id, titulo, contenido, autor_id, autor_nombre, producto_id, cantidad_comentarios)
VALUES (4, 'Primeras impresiones del display de Drácula', 'Abrí un display de Drácula: Rey Vampiro y salieron tres ultra raras. Comparto la lista para quien quiera armar el mazo base.', 3, 'cliente', 11, 0);

INSERT INTO comentarios (tema_id, contenido, autor_id, autor_nombre)
VALUES (2, 'Las cartas rework suben bastante el nivel del mazo. Contra aliados rápidos conviene tener respuestas en mano.', 2, 'moderador');
INSERT INTO comentarios (tema_id, contenido, autor_id, autor_nombre)
VALUES (2, 'Gracias, voy a probarlo este fin de semana.', 3, 'cliente');

COMMIT;
