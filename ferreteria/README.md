# Ferretería Antillana — Sistema de Inventario

Aplicación web para gestionar el inventario de la ferretería. Permite registrar, buscar, actualizar y eliminar productos desde una interfaz sencilla en el navegador.

---

## Requisitos previos

Antes de correr el proyecto asegúrate de tener instalado:

- Java 21 o superior
- Maven 3.8+
- Acceso a internet (la base de datos está en Supabase)

> No hace falta instalar PostgreSQL de forma local, la conexión ya apunta al servidor en la nube.

---

## Configuración

Las credenciales de la base de datos van en `src/main/resources/application.properties`. El archivo ya viene configurado para conectarse a Supabase, pero si necesitas cambiar algo ahí están los campos clave:

```properties
spring.datasource.url=jdbc:postgresql://<host>:<puerto>/postgres?sslmode=require
spring.datasource.username=<usuario>
spring.datasource.password=<contraseña>
```
---

## Cómo correr el proyecto

Desde la raíz del proyecto (donde está el `pom.xml`):

```bash
./mvnw spring-boot:run
```

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

La primera vez que corra va a descargar las dependencias, puede tardar un par de minutos.

Una vez iniciado, abre el navegador en:

```
http://localhost:8080
```

---

## Estructura del proyecto

```
src/
├── main/
│   ├── java/com/hibernate/ferreteria/
│   │   ├── FerreteriaApplication.java       ← entrada principal
│   │   ├── Controladores/
│   │   │   └── ArticuloController.java      ← endpoints REST
│   │   ├── entity/
│   │   │   └── Articulos.java               ← modelo de la tabla
│   │   └── Repositorio/
│   │       └── Repo_Articulos.java          ← acceso a datos
│   └── resources/
│       ├── application.properties           ← configuración BD
│       └── static/
│           └── index.html                   ← interfaz web
└── test/
    └── java/com/hibernate/ferreteria/
        └── FerreteriaApplicationTests.java
```

---

## Endpoints disponibles

Todos los endpoints viven bajo `/api/articulos`.

| Método   | Ruta                   | Qué hace                        |
|----------|------------------------|---------------------------------|
| GET      | `/api/articulos`       | Devuelve todos los productos    |
| GET      | `/api/articulos/{id}`  | Busca un producto por su ID     |
| POST     | `/api/articulos`       | Agrega un producto nuevo        |
| PUT      | `/api/articulos/{id}`  | Actualiza un producto existente |
| DELETE   | `/api/articulos/{id}`  | Elimina un producto por su ID   |

### Ejemplo de body para POST y PUT

```json
{
  "nombrearticulo": "Martillo de acero",
  "precio": 125.50,
  "existencia": 30
}
```

---

## Base de datos

La tabla que usa la aplicación se llama `articulos` y tiene esta estructura:

| Columna         | Tipo    | Notas                  |
|-----------------|---------|------------------------|
| id              | BIGINT  | Primary key, autoincrement |
| nombrearticulo  | VARCHAR | Nombre del producto    |
| precio          | DOUBLE  | Precio unitario        |
| existencia      | INTEGER | Cantidad en stock      |

El DDL está en modo `update`, así que Hibernate ajusta la tabla automáticamente si cambias la entidad, sin borrar los datos existentes.

---

## Interfaz web

La pantalla principal tiene un panel con cinco acciones:

- **Listar Productos** — muestra todos los artículos en una tabla
- **Buscar Producto** — pide un ID y muestra ese artículo
- **Insertar Productos** — formulario para agregar uno nuevo
- **Actualizar Productos** — formulario para editar por ID
- **Eliminar Productos** — borra el artículo con el ID indicado

Todas las operaciones muestran una notificación de éxito o error al terminar.

