# 📮 JSONPlaceholder - API Tests (Postman Collection)

Colección completa de pruebas para **JSONPlaceholder** (https://jsonplaceholder.typicode.com) - API pública REST para testing y desarrollo.

---

## 🚀 Importar en Postman

### Opción 1: Archivo → Import
1. Abre **Postman**
2. Click en **Import** (esquina superior izquierda)
3. Selecciona **File** → **Choose Files**
4. Busca y selecciona: `JSONPlaceholder-API-Tests.postman_collection.json`
5. Click **Import**

### Opción 2: Drag & Drop
Arrastra el archivo `.json` directamente a la ventana de Postman.

### Opción 3: Link directo (si subes a GitHub)
```bash
# En Postman: Import → Link
https://raw.githubusercontent.com/tu-usuario/tu-repo/main/docs/postman/JSONPlaceholder-API-Tests.postman_collection.json
```

---

## 📋 Estructura de la Colección

```
JSONPlaceholder - API Tests
├── 📁 Usuarios (Users)           # 6 requests - CRUD completo
│   ├── GET    - Listar todos
│   ├── GET    - Obtener por ID {{user_id}}
│   ├── POST   - Crear nuevo
│   ├── PUT    - Actualizar completo
│   ├── PATCH  - Actualizar parcial
│   └── DELETE - Eliminar
│
├── 📁 Publicaciones (Posts)      # 7 requests - CRUD + filtros
│   ├── GET    - Listar todas (100)
│   ├── GET    - Por ID {{post_id}}
│   ├── GET    - Por usuario ?userId={{user_id}}
│   ├── POST   - Crear nueva
│   ├── PUT    - Actualizar completa
│   ├── PATCH  - Actualizar título
│   └── DELETE - Eliminar
│
├── 📁 Comentarios (Comments)     # 3 requests
│   ├── GET    - De una publicación
│   ├── GET    - Por ID
│   └── POST   - Crear comentario
│
├── 📁 Álbumes (Albums)           # 3 requests
│   ├── GET    - Listar (100)
│   ├── GET    - Por ID
│   └── GET    - Fotos del álbum
│
├── 📁 Fotos (Photos)             # 2 requests
│   ├── GET    - Listar (5000)
│   └── GET    - Por ID
│
└── 📁 Tareas (Todos)             # 6 requests - CRUD completo
    ├── GET    - Listar (200)
    ├── GET    - Por ID
    ├── POST   - Crear
    ├── PUT    - Actualizar completa
    ├── PATCH  - Marcar completada
    └── DELETE - Eliminar
```

**Total: 27 requests organizados en 6 carpetas lógicas**

---

## ⚙️ Variables de Colección

| Variable | Valor Inicial | Descripción |
|----------|---------------|-------------|
| `{{base_url}}` | `https://jsonplaceholder.typicode.com` | URL base de la API |
| `{{user_id}}` | `1` | ID de usuario para pruebas (1-10) |
| `{{post_id}}` | `1` | ID de publicación (1-100) |
| `{{comment_id}}` | `1` | ID de comentario (1-500) |
| `{{todo_id}}` | `1` | ID de tarea (1-200) |
| `{{album_id}}` | `1` | ID de álbum (1-100) |
| `{{new_user_id}}` | *(vacío)* | Se llena automáticamente tras POST usuario |
| `{{new_post_id}}` | *(vacío)* | Se llena automáticamente tras POST post |

### Cambiar variables para diferentes tests:
1. Click en **Variables** (pestaña lateral derecha en Postman)
2. Modifica `user_id`, `post_id`, etc.
3. O usa **Environments** para crear perfiles (dev, test, prod)

---

## ✅ Tests Automatizados Incluidos

Cada request incluye tests que validan:

### Comunes a todos:
- ✅ Status code correcto (200, 201, 204)
- ✅ Content-Type: application/json
- ✅ Tiempo de respuesta < 5s

### Por tipo de request:
| Request | Tests Específicos |
|---------|-------------------|
| **GET List** | Longitud array correcta (10, 100, 200, 5000) |
| **GET By ID** | ID coincide con variable |
| **POST** | ID asignado (201), datos guardados en variable |
| **PUT** | Todos los campos actualizados |
| **PATCH** | Solo campos enviados cambiaron |
| **DELETE** | Respuesta objeto vacío {} |

### Ejecutar tests:
1. Click en **Runner** (esquina superior izquierda)
2. Selecciona la colección
3. Click **Run JSONPlaceholder - API Tests**
4. Ver resultados en tiempo real

---

## 📝 Documentación por Request

Cada request tiene:
- **Description**: Qué hace, parámetros, códigos esperados
- **Ejemplo de respuesta** (Save Response): Click en "Save Response" tras ejecutar

### Guardar ejemplo de respuesta:
1. Ejecuta el request (Send)
2. En la respuesta, click en **Save Response** (arriba a la derecha)
3. Nombre: `Ejemplo - GET Usuario 1`
4. Se guarda en la pestaña **Examples** del request

---

## 🔧 Buenas Prácticas Aplicadas

| Práctica | Implementación |
|----------|----------------|
| **Variables reutilizables** | `{{base_url}}`, `{{user_id}}`, `{{post_id}}` |
| **Organización lógica** | Carpetas por recurso (RESTful) |
| **Tests automatizados** | `pm.test()` en cada request |
| **Validación de esquemas** | Keys requeridas, tipos de datos |
| **Pre-request scripts** | Logs, validación de variables |
| **Naming consistente** | `MÉTODO - Descripción` |
| **Documentación inline** | Description + Examples |
| **Códigos HTTP correctos** | 200, 201, 204, 404 |

---

## 🎯 Casos de Uso Sugeridos

### 1. Smoke Tests (rápidos)
```javascript
// En Collection Runner: seleccionar solo estos
- GET /users (200)
- GET /posts (200)
- GET /todos (200)
```

### 2. CRUD Completo Usuarios
```
1. POST /users          → guarda {{new_user_id}}
2. GET /users/{{new_user_id}}
3. PUT /users/{{new_user_id}}
4. PATCH /users/{{new_user_id}}
5. DELETE /users/{{new_user_id}}
```

### 3. Relaciones (User → Posts → Comments)
```
1. GET /users/1
2. GET /posts?userId=1
3. GET /posts/1/comments
4. POST /comments (postId=1)
```

### 4. Boundary Testing
- Cambia `user_id` a 0, 11, 999 → verifica 404
- POST con campos faltantes → verifica comportamiento
- PATCH con campo inexistente

---

## 📊 Variables de Entorno (Opcional)

Crea un **Environment** en Postman:

```json
{
  "name": "JSONPlaceholder - Local",
  "values": [
    {"key": "base_url", "value": "https://jsonplaceholder.typicode.com", "enabled": true},
    {"key": "timeout", "value": "5000", "enabled": true}
  ]
}
```

---

## 🐛 Troubleshooting

| Problema | Solución |
|----------|----------|
| **404 Not Found** | Verifica IDs (users: 1-10, posts: 1-100) |
| **CORS Error** | Usa Postman Desktop App (no web) |
| **Tests fallan** | JSONPlaceholder simula, no persiste realmente |
| **Variables no resueltas** | Check pestaña Variables, habilita "Persist" |

---

## 📚 Referencias

- **API Docs**: https://jsonplaceholder.typicode.com/guide/
- **Postman Docs**: https://learning.postman.com/
- **Tests Scripting**: https://learning.postman.com/docs/writing-scripts/script-references/test-examples/

---

## 📄 Licencia

Esta colección es de uso libre para fines educativos y de testing.

---

**Generado para:** Proyecto BiblioTech - Testing y Automatización  
**Fecha:** 2026-12-22  
**Versión:** 1.0