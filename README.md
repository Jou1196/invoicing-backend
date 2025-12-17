# Invoicing Backend (Spring Boot)

Este es el backend del sistema de facturación (**Invoicing**), construido con **Spring Boot 3.2.5**. La aplicación implementa una arquitectura robusta para la gestión de clientes, productos y facturación, integrando procesos asíncronos para la generación de reportes y notificaciones.

---

## 🛠️ Tecnologías y Librerías

- **Lenguaje**: Java 17  
- **Framework**: Spring Boot 3.2.5  
- **Persistencia**: Spring Data JPA & PostgreSQL  
- **Mensajería**: Spring Cloud Stream con RabbitMQ  
- **Reportes**: JasperReports 6.21.3 (Generación de PDF)  
- **Seguridad**: Spring Security & JSON Web Token (JWT)  
- **Documentación**: SpringDoc OpenAPI (Swagger UI)  
- **Productividad**: Project Lombok  

---

## 📋 Prerrequisitos

Antes de comenzar, asegúrate de tener instalado:

- **Java JDK 17** o superior.
- **Maven 3.x**.
- **Docker** y **Docker Compose** (para levantar la base de datos y el broker de mensajes).
- Un cliente **Git**.

---

## ⚙️ Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/Jou1196/invoicing-backend.git
cd invoicing-backend
```

### 2. Levantar Infraestructura con Docker

El proyecto requiere PostgreSQL y RabbitMQ. Puedes levantarlos rápidamente con el siguiente archivo `docker-compose.yml` en la raíz del proyecto:

```yaml
version: '3.8'
services:
  db:
    image: postgres:15-alpine
    container_name: postgres_invoicing
    environment:
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
      POSTGRES_DB: invoicing_db
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  rabbitmq:
    image: rabbitmq:3-management-alpine
    container_name: rabbitmq_invoicing
    ports:
      - "5672:5672"   # Puerto AMQP
      - "15672:15672" # Interfaz de Administración
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest

volumes:
  postgres_data:
```

#### Ejecuta el comando:

```bash
docker compose up -d
```

### 3. Configuración del Entorno (`application.yml`)

Verifica que tu archivo `src/main/resources/application.yml` tenga las credenciales correctas para conectar con los servicios de Docker.

---

## 🚀 Ejecución de la Aplicación

### Compilar el proyecto

Usa Maven para descargar las dependencias y compilar el código fuente:

```bash
mvn clean install
```

### Iniciar el servidor

```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

---

## 📖 Documentación de la API (Swagger)

Una vez iniciada la aplicación, puedes explorar y probar todos los **endpoints** (Clientes, Facturas, Productos) desde la interfaz interactiva:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

**Nota de Seguridad**: Las rutas de Swagger y Autenticación están habilitadas para acceso público. El resto de la API requiere un Token JWT en el encabezado `Authorization`.

---

## 🔄 Flujo de Eventos (RabbitMQ)

- **Factura Creada**:  
  Cuando se crea una factura a través de **`POST /api/invoices`**, el sistema publica un evento **`InvoiceCreatedEvent`**.

- **Generación de PDF**:  
  El consumidor `pdfGeneratorConsumer` detecta el evento y genera el reporte Jasper de forma asíncrona.

- **Notificaciones**:  
  El consumidor `notificationConsumer` procesa el evento para tareas de mensajería externa.

---

## 🐳 Monitoreo de Colas

Puedes supervisar el estado de los mensajes y exchanges en el panel de **RabbitMQ**:

- **URL**: [http://localhost:15672](http://localhost:15672)  
- **Usuario**: `guest`  
- **Contraseña**: `guest`

---
