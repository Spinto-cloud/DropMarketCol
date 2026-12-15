<img width="1672" height="941" alt="DropMarketCol_ Conectando oportunidades en Colombia" src="https://github.com/user-attachments/assets/32cf61e0-f2dd-48fa-9eb5-25783d99634a" />

<div align="center">

# 🟢 DropMarketCol

### Sistema empresarial de gestión de dropshipping

**Administración comercial, control de inventario y gestión de pedidos en una sola plataforma.**

<br>

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql)
![JWT](https://img.shields.io/badge/Security-JWT-black?logo=jsonwebtokens)
![Status](https://img.shields.io/badge/Estado-Desarrollo%20académico-blue)

</div>

---

## 📸 Vista principal del sistema

<div align="center">

<img width="959" height="487" alt="image" src="https://github.com/user-attachments/assets/0919805e-a959-4606-b020-f10262b58e60" />


*Panel principal de administración de DropMarketCol.*

</div>

---

## 📋 Descripción del proyecto

**DropMarketCol** es un sistema web empresarial desarrollado para gestionar las operaciones de una compañía de dropshipping en Colombia.

La plataforma implementa un modelo híbrido de operación que permite administrar productos, proveedores, clientes, pedidos, ventas, pagos e inventarios, integrando los procesos comerciales y logísticos en un mismo sistema.

El proyecto cuenta con una arquitectura cliente-servidor, un backend desarrollado con Spring Boot, una base de datos MySQL y una interfaz web que consume los servicios mediante una API REST.

### 🎯 Objetivo general

Desarrollar una solución tecnológica que facilite la administración de las operaciones de una empresa de dropshipping, optimizando el control de la información comercial, los inventarios y la gestión de pedidos.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.2.0 | Desarrollo del backend |
| Spring Data JPA | Persistencia de datos |
| Spring Security | Seguridad y autorización |
| JWT | Autenticación mediante tokens |
| Maven | Gestión de dependencias y construcción |
| MySQL 8 | Base de datos relacional |
| HTML5 | Estructura del frontend |
| CSS3 | Diseño y estilos |
| JavaScript | Consumo de API REST |
| Swagger / OpenAPI | Documentación y pruebas de endpoints |
| Jackson | Procesamiento de información JSON |
| IntelliJ IDEA | Entorno de desarrollo backend |
| Visual Studio Code | Desarrollo frontend |

---

## 🏗️ Arquitectura del sistema

El proyecto utiliza una arquitectura organizada por capas, separando las responsabilidades del backend y del frontend.

```text
                 DROPMARKETCOL
                       │
                       ▼
              ┌─────────────────┐
              │    FRONTEND     │
              │                 │
              │    HTML         │
              │    CSS          │
              │  JavaScript     │
              └────────┬────────┘
                       │
                       │ HTTP / JSON
                       │ API REST
                       ▼
              ┌─────────────────┐
              │     BACKEND     │
              │   Spring Boot   │
              │                 │
              │   Controllers   │
              │   Services      │
              │   Repositories  │
              │   Entities      │
              │   DTOs          │
              │   Security      │
              └────────┬────────┘
                       │
                       ▼
              ┌─────────────────┐
              │     MySQL       │
              │                 │
              │ dropmarketcol_db│
              └─────────────────┘
```

### Organización del backend

El backend se encuentra organizado mediante paquetes funcionales y capas:

- **Controller:** recibe y gestiona las solicitudes HTTP.
- **Service:** contiene la lógica de negocio.
- **Repository:** administra el acceso a la base de datos.
- **Entity:** representa las entidades del modelo de datos.
- **DTO:** estructura la información de entrada y salida.
- **Config:** contiene configuraciones generales y de seguridad.
- **Auth:** administra los procesos de autenticación.
- **Filter:** implementa el filtro de autenticación JWT.

---

## 📦 Módulos del sistema

La plataforma está organizada en diferentes módulos funcionales:

| Módulo | Descripción |
|---|---|
| Dashboard | Indicadores generales del sistema. |
| Productos | Administración de productos comerciales. |
| Categorías | Organización y clasificación de productos. |
| Clientes | Gestión de información de clientes. |
| Pedidos y ventas | Administración de pedidos y sus detalles. |
| Pagos | Registro y consulta de pagos. |
| Proveedores | Gestión de proveedores comerciales. |
| Inventario | Control de existencias por bodega. |
| Movimientos | Registro de movimientos de inventario. |
| Bodegas | Administración de bodegas. |
| Sedes | Gestión de las sedes empresariales. |
| Usuarios | Administración de usuarios y estados de acceso. |
| Auditoría | Registro de operaciones realizadas en el sistema. |
| Reportes | Consulta de información para seguimiento administrativo. |

---

## 🔐 Seguridad y autenticación

DropMarketCol implementa autenticación mediante **JSON Web Token (JWT)** utilizando Spring Security.

El sistema contempla los siguientes aspectos:

- Inicio de sesión mediante correo electrónico y contraseña.
- Validación de credenciales.
- Contraseñas almacenadas mediante BCrypt.
- Generación de tokens JWT.
- Protección de endpoints mediante autenticación.
- Control de acceso según roles.
- Administración de estados de usuario.
- Cierre de sesión desde el frontend.

### Estados de usuario

| Estado | Descripción |
|---|---|
| PENDIENTE | Usuario registrado pendiente de aprobación. |
| ACTIVO | Usuario habilitado para ingresar. |
| INACTIVO | Usuario sin autorización de acceso. |
| RECHAZADO | Solicitud de registro no aprobada. |

### Flujo de autenticación

```text
       Usuario
          │
          ▼
     Inicio de sesión
          │
          ▼
   Validación de credenciales
          │
          ▼
    Validación del estado
          │
     ┌────┴─────┐
     │          │
   ACTIVO    No activo
     │          │
     ▼          ▼
 Generación   Acceso
   del JWT   denegado
     │
     ▼
 Acceso a endpoints
   autorizados
```

### Ejemplo de inicio de sesión

**Endpoint:**

`POST /api/auth/login`

**Solicitud JSON:**

```json
{
  "correo": "admin@dropmarketcol.com",
  "password": "tu_contraseña"
}
```

**Respuesta ilustrativa:**

```json
{
  "token": "JWT_GENERADO_POR_EL_SISTEMA",
  "tipo": "Bearer",
  "mensaje": "Inicio de sesión exitoso",
  "usuarioId": 1,
  "nombre": "Administrador",
  "correo": "admin@dropmarketcol.com",
  "rol": "ADMIN",
  "estado": "ACTIVO"
}
```

El token generado se utiliza en las solicitudes protegidas mediante el encabezado:

```http
Authorization: Bearer <token>
```

---

<img width="908" height="216" alt="image" src="https://github.com/user-attachments/assets/3606e5df-c306-4917-8083-146cec354880" />

<img width="494" height="220" alt="image" src="https://github.com/user-attachments/assets/9b2f7d92-0f77-4748-8637-129d40a4f71d" />



## 🚀 Instalación y ejecución

### 1. Requisitos previos

Antes de ejecutar el proyecto se requiere:

- Java JDK 21.
- Apache Maven.
- MySQL Server 8.
- IntelliJ IDEA.
- Visual Studio Code.

### 2. Clonar el repositorio

```bash
git clone [https://github.com/Spinto-cloud/DropMarketCol.git]
```

Ingresar a la carpeta del proyecto:

```bash
cd DropMarketCol
```

### 3. Configurar la base de datos

Crear la base de datos en MySQL:

```sql
CREATE DATABASE dropmarketcol_db;
```

Configurar las credenciales de conexión en:

`src/main/resources/application.properties`

Ejemplo:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/dropmarketcol_db
spring.datasource.username=root
spring.datasource.password=TU_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### 4. Ejecutar el backend

Desde IntelliJ IDEA:

1. Abrir el proyecto Maven.
2. Esperar la carga de dependencias.
3. Ejecutar la clase principal `DropMarketColApplication`.
4. Verificar que Spring Boot inicie correctamente.

El backend estará disponible en:

`http://localhost:8080`

<img width="959" height="503" alt="image" src="https://github.com/user-attachments/assets/f1ccf2c1-58fa-4800-9cc9-9c25abf7a018" />

### 5. Ejecutar el frontend

1. Abrir la carpeta `frontend` en Visual Studio Code.
2. Abrir el archivo `index.html`.
3. Ejecutarlo mediante la extensión Live Server.
4. Iniciar sesión con un usuario activo.

El frontend consume los servicios REST proporcionados por el backend.

---

<img width="959" height="502" alt="image" src="https://github.com/user-attachments/assets/99d17efa-546d-4d73-a6aa-3bbd9e68e9c8" />

<img width="332" height="149" alt="image" src="https://github.com/user-attachments/assets/b48c6bed-f0c7-4708-9f49-f40df1d2919a" />

<img width="338" height="150" alt="image" src="https://github.com/user-attachments/assets/6fb6ed31-4b8f-4056-984c-4f950fc165b2" />

<img width="338" height="112" alt="image" src="https://github.com/user-attachments/assets/47b1fbdd-682e-42de-90f6-22d0a6dd2f27" />

<img width="959" height="484" alt="image" src="https://github.com/user-attachments/assets/22ec64df-252c-496d-91e7-e9673287a14f" />

## 📖 Documentación de la API REST

El proyecto integra Swagger / OpenAPI para consultar y probar los endpoints del backend.

**Swagger UI:**

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

Desde esta interfaz es posible:

- Consultar los endpoints disponibles.
- Revisar los parámetros de las solicitudes.
- Visualizar estructuras JSON.
- Ejecutar operaciones HTTP.
- Probar endpoints protegidos utilizando autenticación JWT.

<img width="945" height="253" alt="image" src="https://github.com/user-attachments/assets/fc894d4d-d6ac-4b63-9285-96816da073a3" />

<img width="934" height="242" alt="image" src="https://github.com/user-attachments/assets/431e9813-7aac-4534-a20d-a7070c50bf7d" />

<img width="938" height="236" alt="image" src="https://github.com/user-attachments/assets/13c72b9d-d961-4518-aa34-745afe0f95f6" />

<img width="936" height="401" alt="image" src="https://github.com/user-attachments/assets/151f7856-5d9a-4746-bcba-3122803145f9" />

<img width="932" height="248" alt="image" src="https://github.com/user-attachments/assets/4df0c3df-e97e-40c6-9d35-ed89d064eed4" />

<img width="941" height="247" alt="image" src="https://github.com/user-attachments/assets/c0ef8f26-ccd9-4a0e-8f75-103cba66b6a0" />

<img width="934" height="241" alt="image" src="https://github.com/user-attachments/assets/b48084b7-0559-4b67-9925-316cbe9dd100" />

<img width="937" height="281" alt="image" src="https://github.com/user-attachments/assets/eed08916-7ea0-457e-a66c-0500e5ccba3b" />

<img width="938" height="245" alt="image" src="https://github.com/user-attachments/assets/35330339-ac70-4550-9279-c17a792ba340" />

<img width="935" height="368" alt="image" src="https://github.com/user-attachments/assets/6eb644e7-2ec4-406a-8306-238accc413dd" />

<img width="935" height="285" alt="image" src="https://github.com/user-attachments/assets/3f0b49a1-5fa6-49b1-8ccd-25e267918215" />

<img width="935" height="285" alt="image" src="https://github.com/user-attachments/assets/a58db3da-6529-4c69-a914-29e5963a2add" />

<img width="929" height="242" alt="image" src="https://github.com/user-attachments/assets/f024f1c5-1fc5-48cc-9970-87a621ab322b" />

<img width="935" height="77" alt="image" src="https://github.com/user-attachments/assets/e612b458-ece5-4aa6-a9a2-3840a4735c41" />

<img width="930" height="78" alt="image" src="https://github.com/user-attachments/assets/052807aa-77df-496e-9f24-f4ae8f1c0321" />

<img width="934" height="197" alt="image" src="https://github.com/user-attachments/assets/e69f9af4-3f66-46f2-9210-8ec549cbc6db" />

---

## 📊 Dashboard administrativo

El panel principal permite visualizar indicadores generales de la operación.

<img width="777" height="264" alt="image" src="https://github.com/user-attachments/assets/0351c122-6c1f-49b0-a3d9-a48d7cf13a48" />

Entre sus indicadores se encuentran:

- Total de pedidos.
- Ventas totales.
- Productos activos.
- Proveedores activos.

Los indicadores se consultan mediante los servicios del backend y la información almacenada en MySQL.

---

## 🔄 Comunicación entre frontend y backend

La comunicación entre los componentes se realiza mediante solicitudes HTTP a través de la API REST.

<img width="959" height="505" alt="image" src="https://github.com/user-attachments/assets/49e58163-0956-4d86-954d-1a1331d24fac" />


El intercambio de información utiliza el formato JSON.

El frontend implementa JavaScript para:

- Consultar información.
- Registrar nuevos datos.
- Actualizar registros.
- Eliminar información.
- Enviar credenciales de autenticación.
- Incorporar el token JWT en las solicitudes protegidas.

---

## 📁 Estructura general del proyecto

```text
DropMarketCol/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/dropmarketcol/
│       │       ├── auth/
│       │       ├── auditoria/
│       │       ├── bodegas/
│       │       ├── categorias/
│       │       ├── clientes/
│       │       ├── config/
│       │       ├── inventario/
│       │       ├── movimientos/
│       │       ├── pedidos/
│       │       ├── pagos/
│       │       ├── productos/
│       │       ├── proveedores/
│       │       ├── reportes/
│       │       ├── sedes/
│       │       ├── usuarios/
│       │       └── DropMarketColApplication.java
│       │
│       └── resources/
│           └── application.properties
│
├── frontend/
│   ├── index.html
│   ├── styles.css
│   └── app.js
│
├── imagenes/
│   └── dashboard.png
│
├── pom.xml
└── README.md
```
<img width="149" height="359" alt="image" src="https://github.com/user-attachments/assets/b5264309-3251-45d0-a464-4ecfd67e98a7" />

---

<div align="center">

## 👨‍💻 Sergio Pinto

**Software Developer | Java & Spring Boot**

*Desarrollador de software en formación, enfocado en crear soluciones tecnológicas y aplicaciones empresariales.*

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven)

</div>

### 🛠️ Competencias

- Desarrollo backend con Java y Spring Boot.
- Construcción y consumo de API REST.
- Bases de datos relacionales con MySQL.
- Desarrollo frontend con HTML, CSS y JavaScript.
- Seguridad con Spring Security y JWT.
- Arquitectura por capas y gestión de proyectos Maven.

### 🚀 Proyecto académico

**DropMarketCol** representa la aplicación práctica de estos conocimientos en el desarrollo de un sistema empresarial de dropshipping, integrando gestión comercial, inventarios, seguridad y administración de datos.

<div align="center">

**Aprendizaje continuo · Desarrollo de software · Innovación tecnológica**

</div>
