# 04-Practica Investigativa - Pruebas de Integración y API REST

## Objetivo
Investigar fundamentos de pruebas de integración y APIs, relacionándolos con desarrollo web y proyecto BiblioTech.

**Relación a explicar**: `Aplicación → API REST → HTTP → Pruebas de integración → Postman`

---

## Punto 1 - Pruebas Unitarias vs Pruebas de Integración

### ¿Qué es una Prueba Unitaria?
- Verifica una **unidad aislada** (método, clase)
- **Sin dependencias externas** (DB, red, FS) → usa mocks/stubs
- Rápida, determinista, fácil de depurar
- **Ejemplo en BiblioTech**: `PrestamoService.puedePrestar()` con `Mockito.mock(EstudianteRepository.class)`

### ¿Qué es una Prueba de Integración?
- Verifica **interacción entre componentes reales**
- Usa dependencias reales (BD en memoria, contenedores)
- Más lenta, pero detecta problemas de wiring/configuración
- **Ejemplo en BiblioTech**: `PrestamoController → PrestamoService → EstudianteRepository` (Spring context real)

### Diferencia Principal
| Aspecto | Unitarias | Integración |
|---------|-----------|-------------|
| **Alcance** | 1 unidad | Múltiples componentes |
| **Dependencias** | Mocks | Reales (H2, TestContainers) |
| **Velocidad** | ms | segundos |
| **Qué detecta** | Lógica de negocio | Wiring, config, BD, red |

### Componentes en Prueba de Integración
- Controladores (Controllers)
- Servicios (Services)
- Repositorios (Repositories)
- Base de datos (H2, PostgreSQL)
- Configuración Spring (@SpringBootTest)

### Ventajas y Limitaciones
| Tipo | Ventajas | Limitaciones |
|------|----------|--------------|
| **Unitarias** | Rápidas, aisladas, fácil debug | No detectan problemas de integración |
| **Integración** | Realistas, detectan wiring/DB | Lentas, frágiles, setup complejo |

### Aplicar a BiblioTech
```java
// JUnit - Prueba Unitaria (PrestamoServiceTest.java)
@Test
void noDebePrestarSinStock() {
    PrestamoService servicio = new PrestamoService(mockRepo);
    assertFalse(servicio.puedePrestar(0, true, 0));
}

// Integración - Cliente → Controller → Service
@SpringBootTest
@AutoConfigureMockMvc
class PrestamoControllerIntegrationTest {
    @Autowired MockMvc mockMvc;
    
    @Test
    void evaluarPrestamo_integracionCompleta() throws Exception {
        mockMvc.perform(get("/api/prestamos/evaluar")
                .param("idEstudiante", "1")
                .param("stock", "1")
                .param("prestamosActivos", "0"))
            .andExpect(status().isOk())
            .andExpect(content().string("✅ Préstamo AUTORIZADO"));
    }
}
```

**¿Por qué probar PrestamoService no garantiza Controller+Service?**
- Serialización JSON (request/response binding)
- Validación @Valid, @RequestParam
- Manejo de excepciones (@ControllerAdvice)
- Seguridad, CORS, filtros
- Configuración Spring (transactional, cache)

---

## Punto 2 - API y API REST

### ¿Qué significa API?
**Application Programming Interface** - Interfaz de programación de aplicaciones
Conjunto de reglas que permite comunicación entre componentes software.

### ¿Qué es una API REST?
**Representational State Transfer** - Estilo arquitectónico para APIs web
Principios:
1. **Cliente-Servidor** - Separación de responsabilidades
2. **Sin estado (Stateless)** - Cada request tiene toda la info
3. **Cacheable** - Responses indican si cacheables
4. **Interfaz uniforme** - Recursos, verbos HTTP, códigos estado
5. **Sistema en capas** - Proxies, gateways transparentes
6. **Código bajo demanda (opcional)** - JS, applets

### Conceptos Clave
| Concepto | Definición | Ejemplo BiblioTech |
|----------|------------|---------------------|
| **Recurso** | Entidad de negocio identificable | Libro, Estudiante, Préstamo |
| **Endpoint** | URI único para acceder a recurso | `/api/libros`, `/api/libros/{id}` |
| **Petición (Request)** | Mensaje cliente→servidor | `GET /api/libros/1` |
| **Respuesta (Response)** | Mensaje servidor→cliente | `200 OK + JSON libro` |
| **JSON** | Formato intercambio datos ligero | `{"id":1,"titulo":"Java"}` |

### Ejemplo API BiblioTech - Libros
| Recurso | Endpoint | Descripción |
|---------|----------|-------------|
| Colección libros | `GET /api/libros` | Lista todos |
| Libro específico | `GET /api/libros/10` | Libro ID=10 |
| Crear libro | `POST /api/libros` | Body: JSON libro |
| Actualizar | `PUT /api/libros/5` | Body: JSON actualizado |
| Eliminar | `DELETE /api/libros/5` | Elimina ID=5 |

### Diferencia API vs Endpoint
- **API** = Conjunto completo de endpoints + reglas + contratos
- **Endpoint** = Una URL específica dentro de la API

---

## Punto 3 - Protocolo HTTP

### ¿Qué es HTTP?
**HyperText Transfer Protocol** - Protocolo aplicación para web (capa 7 OSI)
Cliente (browser, Postman, curl) ↔ Servidor (Spring Boot, Nginx)

### Petición HTTP
```
GET /api/libros/1 HTTP/1.1
Host: localhost:8080
Accept: application/json
Authorization: Bearer token123
```

### Respuesta HTTP
```
HTTP/1.1 200 OK
Content-Type: application/json
Cache-Control: no-cache

{"id":1,"titulo":"Java desde cero","autor":"Carlos Pérez"}
```

### Métodos HTTP

| Método | Finalidad | Cuándo usar | Ejemplo BiblioTech |
|--------|-----------|-------------|-------------------|
| **GET** | Leer recurso | Consultas, listados, detalles | `GET /api/libros` |
| **POST** | Crear recurso | Alta nueva entidad | `POST /api/libros` |
| **PUT** | Actualizar completo | Reemplazar recurso entero | `PUT /api/libros/5` |
| **PATCH** | Actualizar parcial | Modificar campos específicos | `PATCH /api/libros/5` |
| **DELETE** | Eliminar recurso | Baja lógica/física | `DELETE /api/libros/5` |

### Aplicación BiblioTech
| Operación | Método + Endpoint | Qué hace |
|-----------|-------------------|----------|
| Listar libros | `GET /api/libros` | Retorna 200 + array JSON |
| Ver libro | `GET /api/libros/5` | 200 + JSON libro o 404 |
| Registrar libro | `POST /api/libros` | 201 Created + Location header |
| Actualizar libro | `PUT /api/libros/5` | 200 + JSON actualizado |
| Eliminar libro | `DELETE /api/libros/5` | 204 No Content |

**Pregunta**: ¿Registrar nuevo libro → GET o POST?
**Respuesta**: **POST** - No es idempotente, crea recurso nuevo, body con datos.

---

## Punto 4 - Códigos de Estado HTTP

### Familias
| Familia | Significado | Ejemplos |
|---------|-------------|----------|
| **1xx** | Informacional | 100 Continue |
| **2xx** | Éxito | 200, 201, 204 |
| **3xx** | Redirección | 301, 302, 304 |
| **4xx** | Error cliente | 400, 401, 403, 404 |
| **5xx** | Error servidor | 500, 502, 503 |

### Códigos Clave

| Código | Nombre | Uso en BiblioTech |
|--------|--------|-------------------|
| **200 OK** | Éxito lectura/actualización | GET /api/libros, PUT /api/libros/5 |
| **201 Created** | Recurso creado | POST /api/libros (+ Location header) |
| **204 No Content** | Éxito sin body | DELETE /api/libros/5 |
| **400 Bad Request** | Datos inválidos | JSON malformado, validación falla |
| **401 Unauthorized** | No autenticado | Token JWT inválido/expirado |
| **403 Forbidden** | No autorizado | Usuario sin rol ADMIN |
| **404 Not Found** | Recurso no existe | GET /api/libros/999 |
| **500 Internal Server Error** | Error inesperado | Excepción no controlada |

### Aplicación BiblioTech - Situaciones
| Situación | Código HTTP |
|-----------|-------------|
| Consulta realizada correctamente | **200 OK** |
| Libro registrado correctamente | **201 Created** |
| Datos enviados incorrectamente | **400 Bad Request** |
| Libro solicitado no existe | **404 Not Found** |
| Error interno del servidor | **500 Internal Server Error** |

**Pregunta**: ¿HTTP 200 = app libre de errores?
**No**. 200 solo significa "request procesado correctamente". Puede haber:
- Bugs lógicos (préstamo autorizado incorrectamente)
- Datos corruptos en BD
- Fallos en servicios downstream
- Problemas de rendimiento

---

## Punto 5 - Postman

### ¿Qué es Postman?
Cliente API GUI para:
- Diseñar, probar, documentar APIs
- Automatizar tests (Collection Runner, CLI)
- Mock servers, monitoreo
- Colaboración en equipos

### Elementos de una Petición
| Elemento | Descripción | Ejemplo |
|----------|-------------|---------|
| **Method** | Verbo HTTP | GET, POST, PUT, DELETE |
| **URL** | Endpoint completo | `http://localhost:8080/api/libros/1` |
| **Params** | Query parameters | `?page=0&size=10` |
| **Headers** | Metadatos | `Content-Type: application/json` |
| **Body** | Payload (POST/PUT/PATCH) | JSON, form-data, raw |
| **Response** | Respuesta servidor | Body, headers, cookies |
| **Status** | Código HTTP | 200, 201, 404, 500 |

### Ejemplo: `GET /api/prestamos/validar`
```http
GET http://localhost:8080/api/prestamos/evaluar?idEstudiante=1&stock=5&prestamosActivos=0
Accept: application/json
```

**Respuesta esperada**:
```json
// 200 OK
"✅ Préstamo AUTORIZADO"

// 400 Bad Request
"❌ Préstamo DENEGADO"
```

### Ventajas Postman vs Navegador
| Característica | Navegador | Postman |
|----------------|-----------|---------|
| Métodos HTTP | Solo GET (links) | Todos (POST, PUT, DELETE, PATCH) |
| Headers personalizados | Difícil | Fácil (Auth, Content-Type, etc.) |
| Body JSON | Imposible nativo | Editor con syntax highlighting |
| Automatización | No | Collection Runner, Newman CLI |
| Variables/Entornos | No | Sí ({{base_url}}, {{token}}) |
| Tests automatizados | No | JavaScript (pm.test) |
| Documentación | No | Auto-generada |
| Historial | Limitado | Completo con búsqueda |

---

## Entregables Práctica 04

1. **Carátula** - Datos estudiante, curso, fecha
2. **Mapa mental** - "PRUEBAS DE INTEGRACIÓN Y API REST" (a mano, foto)
   - 5 ramas: Concepto → Características → Elementos → Ejemplo → Aplicación Biblio
3. **Desarrollo resumido** - 5 puntos investigados
4. **Cuadro comparativo** - Prueba unitaria vs Integración
5. **Ejemplos HTTP** - Aplicados a Biblio (tabla métodos + endpoints)
6. **Tabla códigos HTTP** - 200, 201, 300, 400, 404, 500
7. **Ejemplo Postman** - Capturas pantalla petición GET /api/prestamos/validar
8. **Fuentes consultadas** - URLs, libros, docs oficiales

---

## Referencias
- [REST API Tutorial](https://restfulapi.net/)
- [HTTP Status Codes](https://httpstatuses.com/)
- [Postman Learning Center](https://learning.postman.com/)
- [Spring REST Docs](https://spring.io/projects/spring-restdocs)
- [TestContainers](https://testcontainers.com/)