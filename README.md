# DSSShop — Práctica 3

**Desarrollo de Sistemas Software (DSS)**  
**Universidad de Granada (UGR)**  
**Curso académico 2026–2027**

## 1. Descripción del proyecto

DSSShop es una aplicación Android desarrollada en Java que permite consultar un catálogo de productos, gestionar un carrito de compra, registrar pedidos, administrar productos y visualizar puntos de venta mediante Google Maps.

La aplicación actúa como cliente de una API REST implementada con Spring Boot, desarrollada inicialmente en la Práctica 1 de la asignatura y ampliada para permitir la comunicación con Android.

El proyecto aplica conceptos de arquitectura cliente-servidor, programación asíncrona, reutilización de componentes, persistencia, autenticación, autorización y geolocalización.

## 2. Funcionalidades implementadas

### 2.1. Catálogo de productos

- Consulta del catálogo mediante `GET /api/products`.
- Presentación de productos utilizando `RecyclerView`.
- Visualización del nombre, precio e imagen de cada producto.
- Descarga y almacenamiento en caché de imágenes mediante Glide.
- Posibilidad de añadir productos al carrito.
- Actualización automática del catálogo al regresar a la pantalla principal.
- Gestión de errores de comunicación con el servidor.

Los productos que no disponen de una URL de imagen se presentan sin ella.

### 2.2. Carrito de compra

- Almacenamiento temporal de los productos seleccionados.
- Visualización de los artículos añadidos.
- Eliminación individual de productos.
- Cálculo automático del importe total.
- Navegación entre el catálogo y el carrito.

El carrito se implementa mediante `CartManager`, utilizando una colección en memoria.

### 2.3. Registro de pedidos y checkout

- Introducción de credenciales para confirmar una compra.
- Autenticación HTTP Basic.
- Envío de pedidos mediante `POST /api/orders`.
- Comunicación asíncrona con Retrofit.
- Validación de productos en el backend.
- Persistencia de pedidos en H2.
- Confirmación con identificador de pedido, número de artículos e importe total.
- Vaciado del carrito únicamente después de recibir una respuesta satisfactoria.
- Gestión de errores HTTP y de conexión.

### 2.4. Administración de productos

La aplicación incorpora una pantalla específica, `AdminActivity`, para gestionar el catálogo.

Permite:

- Introducir las credenciales del administrador.
- Consultar el listado de productos.
- Crear productos indicando nombre, precio y URL opcional de imagen.
- Eliminar productos previa confirmación.
- Actualizar el listado después de cada operación.
- Mostrar mensajes de error cuando el usuario no tiene permisos suficientes.

La autorización se realiza en Spring Security, por lo que acceder a la pantalla Android no concede automáticamente permisos administrativos.

### 2.5. Google Maps y geolocalización

- Integración de Google Maps SDK for Android.
- Visualización de un mapa interactivo centrado inicialmente en Granada.
- Solicitud de permisos de ubicación durante la ejecución.
- Visualización de la ubicación del dispositivo cuando está disponible.
- Consulta de tiendas mediante `GET /api/stores`.
- Representación de las tiendas mediante marcadores.
- Consulta del nombre de cada tienda.
- Apertura de indicaciones de navegación al seleccionar la ventana informativa de un marcador.

Las ubicaciones utilizadas son ficticias y tienen fines académicos.

La navegación se delega en Google Maps o en una aplicación compatible mediante un `Intent.ACTION_VIEW`.

## 3. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java | Desarrollo de la aplicación |
| Android SDK | Componentes Android y ciclo de vida |
| Android Studio | Entorno de desarrollo |
| RecyclerView | Presentación del catálogo y carrito |
| Retrofit | Consumo de servicios REST |
| Gson | Serialización y deserialización JSON |
| Glide | Descarga y caché de imágenes |
| Google Maps SDK | Mapas y marcadores |
| Android Location API | Permisos y localización |
| Gradle | Compilación y dependencias Android |
| Spring Boot | Backend y API REST |
| Spring Security | Autenticación y autorización |
| BCrypt | Codificación de contraseñas en el backend |
| Spring Data JPA | Acceso a datos |
| H2 | Persistencia de productos y pedidos |
| JUnit | Pruebas automatizadas |
| Mockito | Simulación de dependencias del backend |
| Git y GitHub | Control de versiones |

## 4. Arquitectura del sistema

DSSShop utiliza una arquitectura cliente-servidor.

**Cliente Android**

Responsable de las interfaces gráficas, la gestión temporal del carrito, la validación básica de formularios y las peticiones HTTP.

**Backend Spring Boot**

Responsable de la autenticación, autorización, validación de operaciones, lógica de negocio y persistencia de datos.

**Base de datos H2**

Almacena los productos y los pedidos registrados.

**Google Maps Platform**

Proporciona la visualización del mapa y el acceso a indicaciones de navegación.

La comunicación entre Android y Spring Boot se realiza mediante HTTP, utilizando JSON como formato de intercambio.

## 5. Estructura del proyecto Android

```text
DSSShop-P3/
│
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/es/ugr/dss/dssshop/
│       │   │   ├── MainActivity.java
│       │   │   ├── CartActivity.java
│       │   │   ├── AdminActivity.java
│       │   │   ├── MapsActivity.java
│       │   │   │
│       │   │   ├── adapter/
│       │   │   │   ├── ProductAdapter.java
│       │   │   │   └── CartAdapter.java
│       │   │   │
│       │   │   ├── api/
│       │   │   │   ├── ApiClient.java
│       │   │   │   ├── ProductApi.java
│       │   │   │   ├── OrderApi.java
│       │   │   │   └── StoreApi.java
│       │   │   │
│       │   │   ├── cart/
│       │   │   │   └── CartManager.java
│       │   │   │
│       │   │   └── model/
│       │   │       ├── Product.java
│       │   │       ├── Store.java
│       │   │       ├── OrderRequest.java
│       │   │       └── OrderResponse.java
│       │   │
│       │   ├── res/layout/
│       │   │   ├── activity_main.xml
│       │   │   ├── activity_cart.xml
│       │   │   ├── activity_admin.xml
│       │   │   ├── activity_maps.xml
│       │   │   └── item_product.xml
│       │   │
│       │   └── AndroidManifest.xml
│       │
│       ├── test/
│       │   └── java/.../ExampleUnitTest.java
│       │
│       └── androidTest/
│           └── java/.../ExampleInstrumentedTest.java
│
├── docs/
│   ├── DSS-P3.pdf
│   └── MANUAL_USUARIO.md
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── .gitignore
└── README.md
```

## 6. API REST utilizada

El cliente Android se comunica con los siguientes endpoints del backend:

| Método | Endpoint | Funcionalidad | Permisos |
|---|---|---|---|
| GET | `/api/products` | Consultar productos | Público |
| POST | `/api/products` | Crear producto | ADMIN |
| DELETE | `/api/products/{id}` | Eliminar producto | ADMIN |
| POST | `/api/orders` | Registrar pedido | USER / ADMIN |
| GET | `/api/stores` | Consultar tiendas | Público |

### 6.1. Ejemplo de creación de producto

Petición:

```http
POST /api/products
Content-Type: application/json
Authorization: Basic <credenciales>
```

Cuerpo JSON:

```json
{
  "name": "Aceite de oliva 1 L",
  "price": 9.95,
  "imageUrl": "https://placehold.co/300x300/png"
}
```

Si la operación se realiza correctamente, el servidor devuelve `201 Created` junto con los datos del producto generado.

### 6.2. Ejemplo de registro de pedido

Petición:

```http
POST /api/orders
Content-Type: application/json
Authorization: Basic <credenciales>
```

Cuerpo JSON:

```json
{
  "productIds": [1, 2]
}
```

El backend comprueba la existencia de los productos, calcula el total y registra el pedido.

## 7. Configuración y ejecución

### 7.1. Requisitos

Para ejecutar la aplicación se necesita:

- Android Studio.
- Android SDK y Gradle configurados.
- Emulador Android compatible con Google Play Services.
- Java 17 para el backend.
- Servidor Spring Boot disponible en el puerto `8080`.
- Clave de Google Maps configurada.

### 7.2. Descargar el backend

Repositorio:

https://github.com/AndresCstro/Shopping-Cart

Desde una terminal:

```bash
git clone https://github.com/AndresCstro/Shopping-Cart.git
```

### 7.3. Configurar Spring Boot

El backend requiere las variables de entorno:

- `DSS_ADMIN_PASSWORD`
- `DSS_USER_PASSWORD`

Estas variables contienen las contraseñas de demostración de las cuentas `admin` y `user`.

En Windows PowerShell pueden configurarse así:

```powershell
$env:DSS_ADMIN_PASSWORD="tu_contraseña_admin"
$env:DSS_USER_PASSWORD="tu_contraseña_user"
```

Después, desde la raíz de Shopping-Cart:

```powershell
.\mvnw.cmd spring-boot:run
```

El servidor utiliza:

```text
http://localhost:8080
```

Las contraseñas reales no se incluyen en el repositorio.

### 7.4. Inicializar el catálogo

La base de datos H2 se almacena localmente y sus archivos no están incluidos en GitHub.

Por ello, al ejecutar el backend por primera vez, el catálogo puede estar vacío.

Para añadir productos de demostración:

1. Iniciar Spring Boot.
2. Acceder a la interfaz web de administración con `admin`.
3. Crear los productos desde el formulario web.

Alternativamente, se pueden enviar peticiones autenticadas `POST /api/products` mediante Postman o desde la pantalla de administración Android.

Los productos añadidos quedarán disponibles para el catálogo móvil.

### 7.5. Descargar el cliente Android

Repositorio:

https://github.com/AndresCstro/DSSShop-P3

Clonar el proyecto:

```bash
git clone https://github.com/AndresCstro/DSSShop-P3.git
```

Abrir el proyecto desde Android Studio y sincronizar las dependencias de Gradle.

El repositorio debe ser accesible para la cuenta que realiza la descarga.

### 7.6. Configurar Google Maps

Es necesario habilitar **Maps SDK for Android** en Google Cloud y disponer de una clave API válida.

La clave debe restringirse preferentemente:

- A la aplicación Android `es.ugr.dss.dssshop`.
- A la huella SHA-1 del certificado correspondiente.
- Al servicio Maps SDK for Android.

En el archivo local `local.properties`, incorporar:

```properties
MAPS_API_KEY=TU_CLAVE_API
```

Debe conservarse también la configuración local del SDK que utiliza Android Studio.

El manifiesto obtiene la clave mediante:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

El archivo `local.properties` está excluido de Git y no debe subirse al repositorio.

### 7.7. Conexión entre Android y Spring Boot

El archivo `ApiClient.java` utiliza:

```java
private static final String BASE_URL =
        "http://10.0.2.2:8080/";
```

La dirección `10.0.2.2` permite que el emulador Android acceda al servidor ejecutado en el ordenador anfitrión.

Esta dirección es específica del entorno de emulación Android.

### 7.8. Ejecutar DSSShop

1. Iniciar el backend Spring Boot.
2. Comprobar que responde `GET /api/products`.
3. Configurar la clave de Google Maps.
4. Iniciar el emulador Android.
5. Ejecutar DSSShop desde Android Studio.
6. Comprobar el catálogo, carrito, checkout, administración y mapa.

## 8. Seguridad

La autenticación y autorización se implementan en Spring Security.

Existen dos roles principales:

| Rol | Permisos |
|---|---|
| USER | Consultar productos y registrar pedidos |
| ADMIN | Consultar productos, registrar pedidos, crear y eliminar productos |

Las credenciales se obtienen mediante variables de entorno y las contraseñas se codifican con BCrypt en el backend.

Las APIs de pedidos y de administración utilizan HTTP Basic y no requieren una sesión HTTP persistente.

La consola web de H2 está deshabilitada.

La protección CSRF se mantiene para los formularios web y se desactiva en las cadenas REST específicas.

**Nota de seguridad:** HTTP Basic utiliza Base64 para representar las credenciales, pero no las cifra. Por ello, las comunicaciones HTTP sin TLS de este proyecto se limitan al entorno local de prácticas. Un despliegue real requeriría HTTPS.

## 9. Pruebas realizadas

### 9.1. Pruebas unitarias Android

Se han implementado cuatro pruebas de `CartManager`:

| Prueba | Verificación |
|---|---|
| `addProduct_addsItemToCart` | Añadir un producto |
| `removeProduct_removesItemFromCart` | Eliminar un producto |
| `getTotal_calculatesCorrectAmount` | Calcular el importe total |
| `clearCart_removesAllItems` | Vaciar el carrito |

La ejecución se realiza mediante JUnit.

Para ejecutar las pruebas unitarias desde la raíz del proyecto Android, en Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

### 9.2. Prueba instrumental Android

`ExampleInstrumentedTest` verifica que el identificador de la aplicación instalada es:

```text
es.ugr.dss.dssshop
```

Se ejecuta desde Android Studio con un dispositivo o emulador disponible.

### 9.3. Pruebas del backend

Se han implementado tres pruebas unitarias para `OrderService`:

| Prueba | Verificación |
|---|---|
| `emptyOrderIsRejected` | Rechazo de pedidos vacíos |
| `nonexistentProductIsRejected` | Rechazo de productos inexistentes |
| `validOrderCalculatesCorrectTotal` | Cálculo del total de un pedido válido |

Además, `ShoppingCartP1ApplicationTests` verifica la inicialización del contexto Spring Boot utilizando H2 en memoria y credenciales ficticias.

Para ejecutar las pruebas del backend:

```powershell
.\mvnw.cmd test
```

Las cuatro pruebas se ejecutaron correctamente durante el desarrollo.

### 9.4. Pruebas funcionales REST

Se verificaron los siguientes resultados mediante Postman:

| Operación | Resultado HTTP |
|---|---|
| GET público de productos | 200 OK |
| POST de productos con ADMIN | 201 Created |
| POST de productos con USER | 403 Forbidden |
| POST con datos inválidos | 400 Bad Request |
| DELETE de productos con ADMIN | 204 No Content |
| DELETE de productos con USER | 403 Forbidden |

También se comprobó manualmente el funcionamiento de la administración desde Android, la actualización del catálogo y la presentación de imágenes mediante Glide.

Estas pruebas no constituyen una cobertura exhaustiva de todas las integraciones.

## 10. Documentación

La documentación de la práctica se encuentra en la carpeta `docs/`:

**`DSS-P3.pdf` — Memoria técnica**

Contiene:

- Introducción y objetivos.
- Arquitectura cliente-servidor.
- Tecnologías empleadas.
- Descripción de componentes y clases.
- Diagramas de arquitectura, clases y secuencia.
- Comunicación REST y flujo de datos.
- Seguridad y autorización.
- Persistencia de pedidos y productos.
- Integración con Google Maps.
- Pruebas realizadas.
- Limitaciones y conclusiones.

**`MANUAL_USUARIO.md` — Manual de usuario**

Explica cómo consultar productos, utilizar el carrito, registrar pedidos, localizar tiendas y administrar el catálogo.

## 11. Limitaciones y posibles mejoras

La versión desarrollada tiene carácter académico y presenta algunas limitaciones:

- El carrito se almacena temporalmente en memoria.
- Las tiendas mostradas son ficticias.
- El backend debe ejecutarse localmente durante las pruebas.
- La comunicación utiliza HTTP sin TLS.
- Las imágenes dependen de recursos disponibles en URLs externas.
- Las indicaciones se abren mediante una aplicación externa.
- No se dispone de un sistema de sesiones de usuario persistentes.

Entre las posibles mejoras se encuentran la persistencia local del carrito, el despliegue remoto mediante HTTPS, la gestión avanzada de usuarios, una base de datos con datos iniciales reproducibles y pruebas de integración adicionales.

## 12. Repositorios

**Aplicación Android — DSSShop-P3**

https://github.com/AndresCstro/DSSShop-P3

**Backend Spring Boot — Shopping-Cart**

https://github.com/AndresCstro/Shopping-Cart

Ambos repositorios constituyen una solución cliente-servidor. El cliente Android presenta la interfaz móvil y consume los servicios REST, mientras que Spring Boot gestiona las operaciones de negocio, la seguridad y la persistencia.

## 13. Conclusión

El desarrollo de DSSShop permite aplicar conceptos de desarrollo Android y arquitecturas basadas en componentes y servicios.

La utilización de Retrofit y Gson facilita la comunicación entre cliente y servidor; Spring Security proporciona autenticación y autorización; JPA/H2 permite la persistencia; y Google Maps incorpora servicios externos de geolocalización.

La solución implementa las funcionalidades principales del guion de la Práctica 3 y proporciona una base extensible para futuras mejoras.
