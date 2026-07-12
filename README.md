# MS Catalogo

Microservicio responsable de administrar productos ecologicos, categorias, busquedas, atributos ecologicos y resenas de productos dentro de EcoMarket SPA.

## Responsable

| Campo                 | Detalle               |
| --------------------- | --------------------- |
| Responsable principal | Benjamin Espinoza     |
| Rama de trabajo       | `feature/ms-catalogo` |
| Base de datos         | `bd_catalogo`         |
| Puerto local          | `8084`                |
| URL base local        | `http://localhost:8084` |

## Que hace

- Crea, lista, consulta, actualiza y elimina productos del catalogo.
- Administra categorias de productos.
- Permite buscar productos por palabra clave, categoria y rango de precio.
- Permite consultar productos por atributo ecologico.
- Registra resenas de productos comprados.
- Expone respuestas REST con validaciones y manejo global de errores.

## Tecnologias

- Java 25
- Spring Boot 4.0.6
- Spring Web MVC
- Spring Data JPA / Hibernate
- MySQL
- Lombok
- Swagger UI
- Spring Actuator
- Maven
- JUnit + JaCoCo

## Estructura CSR

- `controller`: expone endpoints REST.
- `service`: concentra reglas de negocio y validaciones del dominio.
- `repository`: encapsula el acceso a datos con Spring Data JPA.
- `model`: contiene las clases persistentes JPA (`@Entity`, `@Table`, `@Id`).
- `dto`: define contratos de entrada y salida de la API.

## Configuracion

```text
src/main/resources/application.properties
```

```properties
spring.application.name=ms-catalogo
server.port=8084
spring.datasource.url=${CATALOGO_DB_URL:jdbc:mysql://localhost:3306/bd_catalogo}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
```

Crear la base de datos antes de ejecutar:

```sql
CREATE DATABASE IF NOT EXISTS bd_catalogo
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

## Como ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

## Como probar

```powershell
.\mvnw.cmd clean test
```

## Reporte de cobertura JaCoCo

Ejecutar el siguiente comando para generar el reporte:

```powershell
.\mvnw.cmd clean test jacoco:report
```

El reporte HTML se genera en:

```text
target/site/jacoco/index.html
```

Abrir ese archivo en el navegador para ver la cobertura de codigo por clase, metodo y linea.

> **Nota:** Los puertos 8080 y 8082 estan reservados y no deben usarse. Este microservicio corre en el puerto `8084`.

## Swagger UI

```
http://localhost:8084/doc/swagger-ui.html
```

## Endpoints

### Productos — `/api/productos`

| Metodo | Ruta                        | Descripcion                                              |
| ------ | --------------------------- | -------------------------------------------------------- |
| POST   | `/api/productos`            | Crear producto (SKU unico)                               |
| GET    | `/api/productos`            | Listar todos los productos                               |
| GET    | `/api/productos/{id}`       | Obtener producto por ID                                  |
| PUT    | `/api/productos/{id}`       | Actualizar producto                                      |
| DELETE | `/api/productos/{id}`       | Eliminar producto                                        |
| GET    | `/api/productos/buscar`     | Buscar por `?palabraClave=`, `?idCategoria=`, `?precioMinimo=&precioMaximo=` |
| GET    | `/api/productos/ecologicos` | Buscar ecologicos `?atributoEcologico=biodegradable`     |

### Categorias — `/api/categorias`

| Metodo | Ruta                   | Descripcion              |
| ------ | ---------------------- | ------------------------ |
| POST   | `/api/categorias`      | Crear categoria          |
| GET    | `/api/categorias`      | Listar categorias        |
| GET    | `/api/categorias/{id}` | Obtener categoria por ID |
| PUT    | `/api/categorias/{id}` | Actualizar categoria     |
| DELETE | `/api/categorias/{id}` | Eliminar categoria       |

### Resenas — `/api/resenas`

| Metodo | Ruta              | Descripcion             |
| ------ | ----------------- | ----------------------- |
| POST   | `/api/resenas`    | Crear resena (1-5 estrellas) |
| GET    | `/api/resenas`    | Listar resenas          |
| GET    | `/api/resenas/{id}` | Obtener resena por ID |
| DELETE | `/api/resenas/{id}` | Eliminar resena       |

## Ejemplo de uso

```http
GET http://localhost:8084/api/productos
```

```http
GET http://localhost:8084/api/productos/ecologicos?atributoEcologico=biodegradable
```

## Diagramas

### Casos de uso

![Casos de uso MS Catalogo](https://raw.githubusercontent.com/Nachovn12/ecomarket-spa-docs/main/docs/diagramas/casos-uso/diagrama-casos-uso-ms-catalogo.png)

### Diagrama de clases

![Diagrama de clases MS Catalogo](https://raw.githubusercontent.com/Nachovn12/ecomarket-spa-docs/main/docs/diagramas/clases/diagrama-clases-ms-catalogo.png)

## Documentacion relacionada

- [Evidencia Postman](https://github.com/Nachovn12/ecomarket-spa-docs/blob/main/docs/postman/evidencia-postman.md)
- [Evidencias tecnicas](https://github.com/Nachovn12/ecomarket-spa-docs/tree/main/docs/evidencias-tecnicas)
- [Arquitectura de microservicios](https://github.com/Nachovn12/ecomarket-spa-docs/blob/main/docs/arquitectura/arquitectura-microservicios.md)
- [Bases de datos MySQL](https://github.com/Nachovn12/ecomarket-spa-docs/blob/main/docs/arquitectura/bases-datos-mysql.md)
- [Repositorio de documentacion](https://github.com/Nachovn12/ecomarket-spa-docs)
