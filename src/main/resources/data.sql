INSERT INTO paises(codigo, nombre) VALUES ('CRI', 'Costa Rica');
INSERT INTO paises(codigo, nombre) VALUES ('PAN', 'Panamá');

INSERT INTO provincias(nombre, pais_id) SELECT 'San José',   id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Alajuela',   id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Cartago',    id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Heredia',    id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Guanacaste', id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Puntarenas', id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Limón',      id FROM paises WHERE codigo = 'CRI';
INSERT INTO provincias(nombre, pais_id) SELECT 'Panamá',     id FROM paises WHERE codigo = 'PAN';

INSERT INTO cantones(nombre, provincia_id) SELECT 'San José', id FROM provincias WHERE nombre = 'San José';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Escazú',   id FROM provincias WHERE nombre = 'San José';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Alajuela', id FROM provincias WHERE nombre = 'Alajuela';
INSERT INTO cantones(nombre, provincia_id) SELECT 'San Ramón', id FROM provincias WHERE nombre = 'Alajuela';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Cartago',  id FROM provincias WHERE nombre = 'Cartago';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Heredia',  id FROM provincias WHERE nombre = 'Heredia';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Liberia',  id FROM provincias WHERE nombre = 'Guanacaste';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Puntarenas', id FROM provincias WHERE nombre = 'Puntarenas';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Limón',    id FROM provincias WHERE nombre = 'Limón';
INSERT INTO cantones(nombre, provincia_id) SELECT 'Panamá',   id FROM provincias WHERE nombre = 'Panamá';

INSERT INTO distritos(nombre, canton_id) SELECT 'Carmen',  c.id FROM cantones c JOIN provincias p ON c.provincia_id = p.id WHERE c.nombre = 'San José' AND p.nombre = 'San José';
INSERT INTO distritos(nombre, canton_id) SELECT 'Merced',  c.id FROM cantones c JOIN provincias p ON c.provincia_id = p.id WHERE c.nombre = 'San José' AND p.nombre = 'San José';
INSERT INTO distritos(nombre, canton_id) SELECT 'Hospital', c.id FROM cantones c JOIN provincias p ON c.provincia_id = p.id WHERE c.nombre = 'San José' AND p.nombre = 'San José';
INSERT INTO distritos(nombre, canton_id) SELECT 'Escazú',  c.id FROM cantones c WHERE c.nombre = 'Escazú';
INSERT INTO distritos(nombre, canton_id) SELECT 'San Antonio', c.id FROM cantones c WHERE c.nombre = 'Escazú';
INSERT INTO distritos(nombre, canton_id) SELECT 'San Rafael', c.id FROM cantones c WHERE c.nombre = 'Escazú';
INSERT INTO distritos(nombre, canton_id) SELECT 'Alajuela', c.id FROM cantones c JOIN provincias p ON c.provincia_id = p.id WHERE c.nombre = 'Alajuela' AND p.nombre = 'Alajuela';
INSERT INTO distritos(nombre, canton_id) SELECT 'Carrizal', c.id FROM cantones c JOIN provincias p ON c.provincia_id = p.id WHERE c.nombre = 'Alajuela' AND p.nombre = 'Alajuela';
INSERT INTO distritos(nombre, canton_id) SELECT 'San Felipe', c.id FROM cantones c JOIN provincias p ON c.provincia_id = p.id WHERE c.nombre = 'Panamá' AND p.nombre = 'Panamá';
