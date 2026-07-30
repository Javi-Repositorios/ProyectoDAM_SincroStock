-- 1. Tabla: ROLES  

CREATE TABLE ROLES ( rol_id SERIAL PRIMARY KEY, rol VARCHAR(30) NOT NULL UNIQUE );  

-- 2. Tabla: TRABAJADORES 

CREATE TABLE TRABAJADORES ( username VARCHAR(20) PRIMARY KEY, password VARCHAR(255) NOT NULL,  nombre VARCHAR(50) NOT NULL, apellidos VARCHAR(50) NOT NULL );  

-- 3. Tabla: ROLES_DE_TRABAJADORES  

CREATE TABLE ROLES_DE_TRABAJADORES ( ref_rol INT, ref_user VARCHAR(20), PRIMARY KEY (ref_rol, ref_user), FOREIGN KEY (ref_rol) REFERENCES ROLES(rol_id) ON DELETE CASCADE, FOREIGN KEY (ref_user) REFERENCES TRABAJADORES(username) ON DELETE CASCADE ); 

-- 4. Tabla: CLIENTES 

CREATE TABLE CLIENTES ( nif CHAR(9) PRIMARY KEY, nombre VARCHAR(100) NOT NULL, email VARCHAR(100) NOT NULL UNIQUE, telefono VARCHAR(15) NOT NULL, CONSTRAINT check_nif_format CHECK (nif ~ '^[0-9]{8}[A-Z]$') );  

-- 5. Tabla: ARTICULOS 

CREATE TABLE ARTICULOS ( articulo_id SERIAL PRIMARY KEY, nombre VARCHAR(100) NOT NULL, precio DECIMAL(10,2) NOT NULL CHECK (precio > 0), stock_disponible INT DEFAULT 0 CHECK (stock_disponible >= 0) );  

--- 6. Tabla: PEDIDOS  

CREATE TABLE PEDIDOS ( pedido_id SERIAL PRIMARY KEY, importe_total DECIMAL(10,2) NOT NULL DEFAULT 0, fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP, ref_usuario VARCHAR(20) NOT NULL, ref_cliente CHAR(9) NOT NULL, FOREIGN KEY (ref_usuario) REFERENCES TRABAJADORES(username), FOREIGN KEY (ref_cliente) REFERENCES CLIENTES(nif) );  

--- 7. Tabla: LINEAS_DE_PEDIDO (PK Compuesta) 

 CREATE TABLE LINEAS_DE_PEDIDO ( ref_pedido INT, linea_id SERIAL, cantidad INT NOT NULL CHECK (cantidad > 0), precio_venta DECIMAL(10,2) NOT NULL, ref_articulo INT NOT NULL, PRIMARY KEY (ref_pedido, linea_id), FOREIGN KEY (ref_pedido) REFERENCES PEDIDOS(pedido_id) ON DELETE CASCADE, FOREIGN KEY (ref_articulo) REFERENCES ARTICULOS(articulo_id) );

-- INSERTS

INSERT INTO ROLES (rol) VALUES ('DIRECTOR'), ('VENDEDOR');  

INSERT INTO TRABAJADORES (username, password, nombre, apellidos) VALUES ('javierms', '$2a$12$wG57dupW86RuWINzj8rz/OjMnTNBMGptqX.3Y6ZuIQ1FNC5t/jfcO', 'Javier', 'Martinez'); 

INSERT INTO TRABAJADORES (username, password, nombre, apellidos) VALUES ('ignacioms', '$$2a$12$wG57dupW86RuWINzj8rz/OjMnTNBMGptqX.3Y6ZuIQ1FNC5t/jfcO', 'Ignacio', 'Martinez'); 

INSERT INTO ROLES_DE_TRABAJADORES (ref_rol, ref_user) VALUES (1, 'javierms'); 

INSERT INTO ROLES_DE_TRABAJADORES (ref_rol, ref_user) VALUES (2, 'ignacioms');

 
INSERT INTO CLIENTES (nif, nombre, email, telefono) VALUES ('12345678Z', 'Cliente de Prueba', 'prueba@sincrostock.com', '666111222'); 

INSERT INTO ARTICULOS (nombre, precio, stock_disponible) VALUES ('Teclado', 25.50, 50), ('Raton', 15.00, 100);
 

-- PEDIDO
INSERT INTO PEDIDOS (pedido_id, fecha_pedido, importe_total, ref_cliente, ref_usuario) 
VALUES (3, CURRENT_TIMESTAMP, 25.00, '12345678Z', 'javierms');

INSERT INTO lineas_de_pedido (ref_pedido, cantidad, precio_venta, ref_articulo) 
VALUES (3, 2, 12.50, 1);
 
 
 
 
 