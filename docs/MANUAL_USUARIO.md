# DSSShop — Manual de Usuario

**Práctica 3 — Desarrollo de Sistemas Software**  
**Universidad de Granada**  
**Curso académico 2026–2027**

## 1. Introducción

DSSShop es una aplicación Android de comercio electrónico que permite consultar un catálogo de productos, gestionar un carrito de compra, registrar pedidos y localizar puntos de venta mediante Google Maps.

La aplicación se comunica con un servidor Spring Boot a través de una API REST.

## 2. Requisitos de funcionamiento

Para utilizar DSSShop en el entorno de prácticas se necesita:

- Un dispositivo Android o emulador compatible.
- Conexión de red.
- El servidor Spring Boot Shopping-Cart en ejecución.
- Una clave de Google Maps configurada para visualizar el mapa.
- Credenciales de usuario para registrar pedidos.
- Credenciales de administrador para gestionar productos.

En el emulador, la aplicación utiliza la dirección `http://10.0.2.2:8080/` para acceder al servidor local.

## 3. Catálogo de productos

Al abrir la aplicación se presenta la pantalla **Product Catalog**.

Los productos se obtienen automáticamente del servidor y se muestran en una lista.

Cada producto puede incluir:

- Nombre.
- Precio en euros.
- Imagen, cuando esté disponible.
- Botón **Add**.

### Añadir un producto al carrito

1. Localizar el producto deseado en el catálogo.
2. Pulsar **Add**.
3. Comprobar que aparece un mensaje confirmando la incorporación al carrito.

Se pueden añadir varios productos, incluso varias unidades del mismo.

## 4. Carrito de compra

Para consultar el carrito:

1. Pulsar **View Cart** desde el catálogo.
2. Revisar la relación de productos añadidos.
3. Consultar el importe total calculado automáticamente.

La pantalla permite eliminar productos individuales y regresar al catálogo mediante **Continue Shopping**.

El carrito se almacena temporalmente en memoria. Su contenido puede perderse si el proceso de la aplicación termina.

## 5. Realización de pedidos

Para registrar una compra:

1. Añadir uno o varios productos al carrito.
2. Acceder a **View Cart**.
3. Pulsar **Checkout**.
4. Introducir el nombre de usuario y contraseña.
5. Pulsar **Continue**.

La aplicación envía el pedido al servidor mediante una petición REST autenticada.

Cuando el servidor confirma la operación, aparece un mensaje con el identificador del pedido, el número de artículos y el importe total.

Tras una compra confirmada, el carrito se vacía automáticamente.

Si las credenciales son incorrectas, el servidor no está disponible o el pedido es inválido, se muestra un mensaje de error y no se vacía el carrito.

## 6. Localización de tiendas

Desde el catálogo, pulsar **View Stores Map**.

La aplicación muestra un mapa interactivo de Granada con los puntos de venta obtenidos del servidor.

Para consultar las indicaciones hacia una tienda:

1. Seleccionar su marcador en el mapa.
2. Pulsar sobre la ventana que muestra el nombre de la tienda.
3. Se abrirá Google Maps o una aplicación compatible con las indicaciones hacia el destino.

La aplicación puede solicitar permiso para acceder a la ubicación del dispositivo.

Las ubicaciones comerciales utilizadas en esta práctica son ficticias y tienen fines de demostración.

## 7. Administración de productos

La sección **Manage Products** permite realizar operaciones de mantenimiento del catálogo.

Aunque la pantalla puede abrirse desde el catálogo, el servidor restringe la creación y eliminación de productos a usuarios con rol `ADMIN`.

### Crear un producto

1. Pulsar **Manage Products**.
2. Introducir las credenciales de administrador.
3. Escribir el nombre del producto.
4. Indicar su precio en euros.
5. Introducir opcionalmente una URL de imagen.
6. Pulsar **Create Product**.

Si el servidor autoriza la operación, aparece el mensaje **Product created** y se actualiza el listado.

### Eliminar un producto

1. Localizar el producto en el listado de administración.
2. Pulsar **Delete**.
3. Confirmar la operación en la ventana emergente.

Cuando el servidor confirma la eliminación, aparece **Product deleted**.

### Actualizar el catálogo

Pulsar **Refresh Products** para consultar de nuevo los productos disponibles.

Al regresar a la pantalla principal, el catálogo se actualiza automáticamente.

## 8. Permisos y seguridad

La aplicación distingue dos roles:

| Rol | Operaciones permitidas |
|---|---|
| USER | Consultar productos y registrar pedidos |
| ADMIN | Consultar productos, registrar pedidos, crear y eliminar productos |

Las operaciones restringidas son verificadas por Spring Security en el backend.

La autenticación utiliza HTTP Basic en el entorno local de prácticas. Para un entorno de producción debe emplearse HTTPS.

## 9. Solución de problemas habituales

| Problema | Posible causa y solución |
|---|---|
| No aparecen productos | Comprobar que Spring Boot está ejecutándose y que existen productos en la base de datos. |
| Error de conexión | Verificar el puerto 8080 y la comunicación entre el emulador y el servidor. |
| HTTP 401 | Comprobar el nombre de usuario y la contraseña. |
| HTTP 403 | La cuenta utilizada no tiene permisos para realizar la operación. |
| No aparece el mapa | Revisar la clave API y la configuración de Google Maps. |
| No se muestra una imagen | Comprobar que la URL es válida y que el recurso está disponible. |
| No se registra el pedido | Revisar las credenciales, el carrito y la conexión con el servidor. |

## 10. Consideraciones finales

DSSShop constituye una aplicación académica cliente-servidor que integra operaciones comerciales básicas, autenticación, comunicación REST y geolocalización.

Para su funcionamiento en un entorno real sería necesario adaptar la configuración de red, reforzar la seguridad de las comunicaciones y sustituir los datos de demostración por información comercial real.