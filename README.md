# MS Catalogo

Microservicio responsable de administrar productos ecologicos, categorias, busquedas, atributos ecologicos y resenas de productos dentro de EcoMarket SPA.

## Responsable

| Campo                 | Detalle                 |
| --------------------- | ----------------------- |
| Responsable principal | Benjamín Espinoza       |
| Rama de trabajo       | `feature/ms-catalogo`   |
| Base de datos         | `bd_catalogo`           |
| Puerto local          | `8084`                  |
| URL base local        | `http://localhost:8084` |

## Que hace

- Crea, lista, consulta, actualiza y elimina productos del catalogo.
- Administra categorias de productos.
- Permite buscar productos por palabra clave, categoria y rango de precio.
- Permite consultar productos por atributo ecologico.
- Registra resenas de productos comprados.
- Expone respuestas REST con validaciones, manejo de errores.

## Tecnologias

- Java 25
- Spring Boot
- Spring Web
- Spring Data JPA / Hibernate
- MySQL
- Maven
- JUnit

## Estructura CSR

- `controller`: expone endpoints REST.
- `service`: concentra reglas de negocio y validaciones del dominio.
- `repository`: encapsula el acceso a datos con Spring Data JPA.
- `model`: contiene las clases persistentes JPA (`@Entity`, `@Table`, `@Id`).
- `dto`: define contratos de entrada y salida de la API.

## Configuracion

El archivo principal de configuracion esta en:

```text
src/main/resources/application.properties
```

Valores principales:

```properties
spring.application.name=ms-catalogo
server.port=8084
spring.datasource.url=${CATALOGO_DB_URL:jdbc:mysql://localhost:3306/bd_catalogo?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
```

Antes de ejecutar, crear o verificar la base de datos:

```sql
CREATE DATABASE IF NOT EXISTS bd_catalogo
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

## Como ejecutar

Desde la raiz de este repositorio:

```powershell
.\mvnw.cmd spring-boot:run
```

## Como probar

```powershell
.\mvnw.cmd clean test
```

## Endpoints principales

| Metodo | Ruta                        | Uso                                          |
| ------ | --------------------------- | -------------------------------------------- |
| POST   | `/api/productos`            | Crear producto                               |
| GET    | `/api/productos`            | Listar productos                             |
| GET    | `/api/productos/{id}`       | Consultar producto por ID                    |
| PUT    | `/api/productos/{id}`       | Actualizar producto                          |
| DELETE | `/api/productos/{id}`       | Eliminar producto                            |
| GET    | `/api/productos/buscar`     | Buscar por palabra clave, categoria o precio |
| GET    | `/api/productos/ecologicos` | Buscar por atributo ecologico                |
| POST   | `/api/categorias`           | Crear categoria                              |
| GET    | `/api/categorias`           | Listar categorias                            |
| GET    | `/api/categorias/{id}`      | Consultar categoria                          |
| PUT    | `/api/categorias/{id}`      | Actualizar categoria                         |
| DELETE | `/api/categorias/{id}`      | Eliminar categoria                           |
| POST   | `/api/resenas`              | Registrar resena                             |

## Ejemplo de uso

Listar productos:

```http
GET http://localhost:8084/api/productos
```

Buscar productos ecologicos:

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
- [HATEOAS](https://github.com/Nachovn12/ecomarket-spa-docs/blob/main/docs/hateoas/documentacion-hateoas-base.md)
- [Repositorio de documentacion](https://github.com/Nachovn12/ecomarket-spa-docs)
