# DSSShop — Práctica 3

**Desarrollo de Sistemas Software (DSS)**  
**Universidad de Granada (UGR)**

## 1. Descripción del proyecto

DSSShop es una aplicación Android desarrollada en Java que permite consultar un catálogo de productos, gestionar un carrito de compra, registrar pedidos y visualizar ubicaciones comerciales mediante Google Maps.

La aplicación actúa como cliente de una API REST implementada con Spring Boot, desarrollada previamente en la Práctica 1 de la asignatura.

El objetivo principal es integrar diferentes componentes y tecnologías de desarrollo móvil, comunicación cliente-servidor, autenticación y geolocalización.

## 2. Funcionalidades implementadas

### Catálogo de productos

- Consulta de productos mediante una petición HTTP GET a la API REST.
- Visualización del nombre y precio de cada producto.
- Presentación mediante `RecyclerView` y un adaptador personalizado.
- Posibilidad de añadir productos al carrito.
- Gestión de errores de conexión con el servidor.

### Carrito de compra

- Almacenamiento temporal de los productos seleccionados.
- Visualización de los productos añadidos.
- Eliminación individual de productos.
- Cálculo automático del importe total.
- Navegación entre el catálogo y el carrito.

### Registro de pedidos

- Formulario de autenticación con usuario y contraseña.
- Envío de pedidos mediante peticiones HTTP POST.
- Autenticación HTTP Basic.
- Comunicación asíncrona con el backend mediante Retrofit.
- Confirmación del pedido con su identificador, número de artículos e importe total.
- Vaciado del carrito tras la confirmación del servidor.

### Google Maps y geolocalización

- Integración de Google Maps SDK for Android.
- Visualización de un mapa centrado inicialmente en Granada.
- Solicitud de permisos de ubicación durante la ejecución.
- Visualización de la ubicación del dispositivo.
- Consulta de tiendas mediante una API REST.
- Representación de las tiendas mediante marcadores con sus nombres.
- Navegación entre el mapa y el catálogo.

## 3. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java | Desarrollo de la aplicación Android |
| Android SDK | Componentes y funcionalidades del sistema |
| Android Studio | Entorno de desarrollo |
| RecyclerView | Presentación de productos y carrito |
| Retrofit | Comunicación HTTP con la API REST |
| Gson | Conversión entre JSON y objetos Java |
| Google Maps SDK | Visualización de mapas y marcadores |
| Android Location API | Permisos y visualización de la ubicación |
| Gradle | Gestión de compilación y dependencias |
| Spring Boot | Backend y API REST |
| H2 Database | Persistencia de datos en el backend |
| Git y GitHub | Control de versiones |

## 4. Estructura del proyecto

El proyecto organiza sus componentes principales de la siguiente manera:

```text
DSSShop/
├── app/
│   └── src/main/
│       ├── java/es/ugr/dss/dssshop/
│       │   ├── MainActivity.java
│       │   ├── CartActivity.java
│       │   ├── MapsActivity.java
│       │   ├── adapter/
│       │   │   ├── ProductAdapter.java
│       │   │   └── CartAdapter.java
│       │   ├── api/
│       │   │   ├── ApiClient.java
│       │   │   ├── ProductApi.java
│       │   │   ├── OrderApi.java
│       │   │   └── StoreApi.java
│       │   ├── cart/
│       │   │   └── CartManager.java
│       │   └── model/
│       │       ├── Product.java
│       │       ├── Store.java
│       │       ├── OrderRequest.java
│       │       └── OrderResponse.java
│       ├── res/
│       │   └── layout/
│       │       ├── activity_main.xml
│       │       ├── activity_cart.xml
│       │       ├── activity_maps.xml
│       │       └── item_product.xml
│       └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── local.properties
└── README.md
```

El archivo `local.properties` es local y no se incluye en el repositorio Git.

## 5. Comunicación con el backend

DSSShop utiliza Retrofit para acceder a la API REST del proyecto Spring Boot.

Los principales endpoints utilizados son:

| Método | Endpoint | Funcionalidad |
|---|---|---|
| GET | `/api/products` | Obtener el catálogo de productos |
| POST | `/api/orders` | Registrar un pedido autenticado |
| GET | `/api/stores` | Obtener las ubicaciones de las tiendas |

Las respuestas JSON se convierten en objetos Java mediante Gson.

Las peticiones se realizan de forma asíncrona utilizando `enqueue()` y sus correspondientes callbacks `onResponse()` y `onFailure()`.

### Configuración del servidor

Durante el desarrollo se utiliza la siguiente dirección:

```java
private static final String BASE_URL =
        "http://10.0.2.2:8080/";
```

La dirección `10.0.2.2` permite que el emulador Android acceda al servidor Spring Boot que se ejecuta en el ordenador anfitrión.

Para utilizar la aplicación es necesario iniciar previamente el backend en el puerto `8080`.

## 6. Configuración de Google Maps

La aplicación utiliza Google Maps Platform para mostrar los mapas y las ubicaciones.

Para ejecutarla es necesario:

1. Disponer de un proyecto en Google Cloud.
2. Habilitar Maps SDK for Android.
3. Configurar la facturación de Google Maps Platform según los requisitos del servicio.
4. Generar una clave API.
5. Restringirla a la aplicación Android con el identificador `es.ugr.dss.dssshop` y la huella SHA-1 del certificado correspondiente.
6. Restringir su utilización a Maps SDK for Android.

La clave debe incorporarse al archivo `local.properties` del proyecto:

```properties
MAPS_API_KEY=TU_CLAVE_API
```

El archivo `AndroidManifest.xml` utiliza la referencia:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

La clave real no se incluye en el repositorio por motivos de seguridad.

## 7. Instalación y ejecución

### Requisitos

- Android Studio con el SDK correspondiente instalado.
- Emulador Android compatible con Google Play Services.
- Java y Gradle configurados mediante el proyecto.
- Backend Spring Boot en ejecución.
- Clave API válida de Google Maps.

### Procedimiento

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/AndresCstro/DSSShop-P3.git
   ```

2. Abrir la carpeta descargada desde Android Studio.

3. Esperar a que Gradle sincronice las dependencias.

4. Configurar `MAPS_API_KEY` en el archivo `local.properties`, conservando la configuración del SDK de Android.

5. Ejecutar el backend Spring Boot en el puerto `8080`.

6. Iniciar un emulador Android con Google Play Services.

7. Compilar y ejecutar la aplicación mediante **Run**.

8. Comprobar el catálogo, el carrito, el registro de pedidos y el mapa.

## 8. Funcionamiento de Google Maps

Al abrir la pantalla de tiendas, `MapsActivity` inicializa Google Maps mediante `SupportMapFragment`.

La aplicación solicita los permisos de ubicación necesarios y permite mostrar la posición del dispositivo.

Una vez inicializado el mapa, se ejecuta `loadStores()`, que realiza una petición a:

```http
GET /api/stores
```

El servidor devuelve las ubicaciones de las tiendas en formato JSON. Retrofit convierte la respuesta en una lista de objetos `Store`.

Posteriormente, la aplicación recorre esa lista y utiliza `GoogleMap.addMarker()` para representar cada tienda.

Actualmente se utilizan tres ubicaciones de prueba en Granada, definidas en el backend.

## 9. Consideraciones y limitaciones

- El carrito se almacena temporalmente en memoria mediante `CartManager`, por lo que su contenido puede perderse si el proceso de la aplicación termina.
- El backend debe permanecer en ejecución para consultar productos, tiendas y registrar pedidos.
- La dirección `10.0.2.2` está destinada al emulador Android.
- Las ubicaciones de las tiendas son datos de prueba.
- La autenticación HTTP Basic y la comunicación HTTP sin cifrar se utilizan únicamente en el entorno local de desarrollo. Para un entorno de producción sería necesario utilizar HTTPS y revisar el sistema de autenticación.
- La ubicación del usuario requiere autorización y que el dispositivo disponga de un proveedor de localización operativo.

## 10. Repositorios

**Aplicación Android — Práctica 3**

https://github.com/AndresCstro/DSSShop-P3

**Backend Spring Boot — Práctica 1**

https://github.com/AndresCstro/Shopping-Cart

Ambos proyectos constituyen una solución cliente-servidor en la que Android proporciona la interfaz móvil y Spring Boot gestiona los servicios REST y la persistencia de los pedidos.

## 11. Conclusión

El desarrollo de DSSShop ha permitido aplicar conceptos de arquitectura cliente-servidor, consumo de APIs REST, programación asíncrona, reutilización de componentes Android, autenticación y geolocalización.

La integración de Retrofit con Spring Boot y Google Maps permite mantener separadas las responsabilidades del cliente móvil y del servidor, facilitando la evolución de la aplicación y la incorporación de nuevas funcionalidades.