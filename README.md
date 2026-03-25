# Academia Enrollment System (Backend)

Este es un sistema de backend reactivo de alto rendimiento construido con **Spring Boot 4.0.4** y **WebFlux**, diseñado para gestionar el control de registros de matrícula de estudiantes en una academia. El sistema utiliza un enfoque no bloqueante para garantizar escalabilidad y eficiencia, integrando **MongoDB** como base de datos NoSQL.

## 🚀 Tecnologías Utilizadas

- **Java 25**: Aprovechando las últimas características del lenguaje.
- **Spring Boot 4.0.4**: Framework base para el desarrollo.
- **Spring WebFlux**: Soporte para programación reactiva (Project Reactor).
- **Spring Data MongoDB Reactive**: Driver reactivo para persistencia en MongoDB.
- **Spring Security (JWT)**: Seguridad basada en tokens para proteger los recursos.
- **ModelMapper 3.2.6**: Para el mapeo eficiente entre Entidades y DTOs.
- **SpringDoc OpenAPI (Swagger)**: Documentación interactiva de la API.
- **Lombok**: Reducción de código boilerplate (Getters, Setters, etc.).
- **JJWT 0.13.0**: Librería para la gestión avanzada de JSON Web Tokens.

## 📋 Requisitos Previos

- **JDK 25** instalado.
- **Instancia de MongoDB**: Puede ser local (`mongodb://localhost:27017/academy`) o en la nube (MongoDB Atlas).

## ⚙️ Variables de Entorno y Configuración

El proyecto utiliza variables de entorno en el archivo `application.yml`. Asegúrate de definirlas o pasar sus valores al arrancar:

| Variable | Descripción | Valor Ejemplo |
|----------|-------------|---------------|
| `APP_PORT` | Puerto en el que corre la aplicación | `8080` |
| `MONGO_URI` | URI de conexión a la base de datos MongoDB | `mongodb://localhost:27017/academy` |
| `JWT_SECRET` | Secreto para la firma de los tokens JWT | `secretKey123secretKey123secretKey123...` |
| `APP_EXP` | Tiempo de expiración del token en ms | `3600000` (1 hora) |

## 🛠️ Cómo Arrancar el Proyecto

1. **Clonar el repositorio**:
   ```bash
   git clone <url-del-repo>
   cd academy
   ```

2. **Configurar variables**:
   Puedes exportarlas en tu terminal o pasarlas directamente al comando de Maven.

3. **Ejecutar la aplicación**:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.arguments="--APP_PORT=8080 --MONGO_URI=mongodb://localhost:27017/academy --JWT_SECRET=tu_secreto_muy_largo_y_seguro --APP_EXP=3600000"
   ```

## 📖 Documentación de la API (Swagger UI)

La API está completamente documentada con OpenAPI 3. Una vez que la aplicación esté en ejecución, puedes acceder a la interfaz interactiva en:

🔗 **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
🔗 **OpenAPI Docs**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

> **Nota**: Los endpoints protegidos requieren el header `Authorization: Bearer <token>`. Utiliza el botón **"Authorize"** en Swagger UI para ingresar el token obtenido del `/login`.

## 🛣️ Endpoints Principales

### 🔐 Seguridad
- `POST /login`: Autenticación. Retorna un JWT.

### 🎓 Estudiantes (`/students`)
- `GET /students`: Listar todos (soporta query param `?sort=asc` o `desc` por edad).
- `GET /students/{id}`: Buscar por ID.
- `POST /students`: Crear nuevo (DNI único).
- `PUT /students/{id}`: Actualizar.
- `DELETE /students/{id}`: Eliminar.

### 📚 Cursos (`/courses`)
- `GET /courses`: Listar todos.
- `GET /courses/{id}`: Buscar por ID.
- `POST /courses`: Crear nuevo (Nombre y Siglas únicos).
- `PUT /courses/{id}`: Actualizar.
- `DELETE /courses/{id}`: Eliminar.

### 📝 Matrículas (`/enrollments`)
- `GET /enrollments`: Listar todas.
- `GET /enrollments/{id}`: Buscar por ID.
- `POST /enrollments`: Registrar una matrícula. Espera un `StudentIdDTO` y una lista de `CourseIdDTO`.
- `PUT /enrollments/{id}`: Actualizar matrícula.
- `DELETE /enrollments/{id}`: Eliminar registro.

## 🏗️ arquitectura
El proyecto sigue una arquitectura límpia y reactiva:
- **Router/Handler**: Para manejar las peticiones HTTP de forma funcional.
- **Service Layer**: Lógica de negocio y validaciones.
- **Repository (Reactive)**: Interacción asíncrona con MongoDB.
- **DTOs**: Para desacoplar el modelo de datos de la API pública.
- **Exception Handling**: Manejador global de errores personalizado.
