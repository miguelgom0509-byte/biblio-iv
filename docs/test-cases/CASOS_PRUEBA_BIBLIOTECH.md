# Casos de Prueba - Proyecto BiblioTech

## Matriz de Trazabilidad: Requerimientos → Casos de Prueba

| Req ID | Descripción | Tipo Test | Clase Test | Método Test | Estado |
|--------|-------------|-----------|------------|-------------|--------|

---

## 1. REQUERIMIENTOS FUNCIONALES (PDF TAPF-PC03)

### RF-01: Validar Préstamo - Reglas de Negocio
**Reglas:**
1. Estudiante debe existir
2. Estudiante debe estar ACTIVO
3. No debe tener 3+ préstamos activos
4. Debe haber stock > 0
5. Si todas OK → AUTORIZADO

| Caso | ID | Entrada | Esperado | Camino V(G) | Test |
|------|-----|---------|----------|-------------|------|
| **CP01** | Sin stock | stock=0, activo=true, prest=0 | false (DENEGADO) | 1: stock≤0 | `PrestamoServiceComprehensiveTest.cp01_sinStock_debeDenegar` |
| **CP02** | Lector inactivo | stock=1, activo=false, prest=0 | false (DENEGADO) | 2: !activo | `PrestamoServiceComprehensiveTest.cp02_lectorInactivo_debeDenegar` |
| **CP03** | 3+ préstamos | stock=1, activo=true, prest=3 | false (DENEGADO) | 3: prest≥3 | `PrestamoServiceComprehensiveTest.cp03_tresPrestamos_debeDenegar` |
| **CP04** | Todo OK | stock=1, activo=true, prest=0 | true (AUTORIZADO) | 4: todos pasan | `PrestamoServiceComprehensiveTest.cp04_todoCorrecto_debeAutorizar` |
| **CP05** | 2 préstamos (límite) | stock=1, activo=true, prest=2 | true (AUTORIZADO) | 4: todos pasan | `PrestamoServiceComprehensiveTest.cp05_dosPrestamos_debeAutorizar` |

**Complejidad Ciclomática: V(G) = 4**
- Decisiones: 3 (3 ifs)
- Caminos independientes: 4
- Casos de prueba mínimos: 4 (tenemos 5 con CP05 límite)

---

### RF-02: Evaluar Préstamo por ID (Integración BD)
| Caso | ID | Entrada | Esperado | Test |
|------|-----|---------|----------|------|
| Estudiante existe, activo, stock OK | E1 | id=1, stock=1, prest=0 | true | `PrestamoServiceComprehensiveTest.estudianteExisteActivo_debeDelegarACanPrestar` |
| Estudiante existe, inactivo | E2 | id=2, stock=1, prest=0 | false | `PrestamoServiceComprehensiveTest.estudianteExisteInactivo_debeDenegar` |
| Estudiante NO existe | E3 | id=999, stock=1, prest=0 | false | `PrestamoServiceComprehensiveTest.estudianteNoExiste_debeDenegar` |
| Estudiante existe, stock=0 | E4 | id=1, stock=0, prest=0 | false | `PrestamoServiceComprehensiveTest.estudianteExisteStockCero_debeDenegar` |
| Estudiante existe, 3+ préstamos | E5 | id=1, stock=5, prest=3 | false | `PrestamoServiceComprehensiveTest.estudianteExisteTresPrestamos_debeDenegar` |

---

## 2. API REST - LIBROS (PDF 04-Practica)

### RF-03: CRUD Libros `/api/libros`

| Operación | Endpoint | Código HTTP | Test |
|-----------|----------|-------------|------|
| **Listar** | GET /api/libros | 200 OK | `LibroControllerIntegrationTest.listarLibros_debeRetornarListaInicial` |
| **Obtener** | GET /api/libros/{id} | 200 OK | `LibroControllerIntegrationTest.obtenerLibro_existente_debeRetornar200` |
| **Obtener** | GET /api/libros/999 | 404 Not Found | `LibroControllerIntegrationTest.obtenerLibro_inexistente_debeRetornar404` |
| **Crear** | POST /api/libros | 201 Created | `LibroControllerIntegrationTest.crearLibro_valido_debeRetornar201` |
| **Crear inválido** | POST /api/libros | 400 Bad Request | `LibroControllerIntegrationTest.crearLibro_camposFaltantes_debeRetornar400` |
| **Actualizar** | PUT /api/libros/{id} | 200 OK | `LibroControllerIntegrationTest.actualizarLibro_existente_debeRetornar200` |
| **Actualizar** | PUT /api/libros/999 | 404 Not Found | `LibroControllerIntegrationTest.actualizarLibro_inexistente_debeRetornar404` |
| **Eliminar** | DELETE /api/libros/{id} | 204 No Content | `LibroControllerIntegrationTest.eliminarLibro_existente_debeRetornar204` |
| **Eliminar** | DELETE /api/libros/999 | 404 Not Found | `LibroControllerIntegrationTest.eliminarLibro_inexistente_debeRetornar404` |

---

### RF-04: Códigos HTTP (Punto 4 - PDF 04)
| Situación | Código HTTP | Test |
|-----------|-------------|------|
| Consulta correcta | 200 OK | `verificarCodigosHTTP()` |
| Libro registrado | 201 Created | `crearLibro_valido_debeRetornar201` |
| Datos incorrectos | 400 Bad Request | `crearLibro_camposFaltantes_debeRetornar400` |
| Libro no existe | 404 Not Found | `obtenerLibro_inexistente_debeRetornar404` |
| Error interno | 500 | (ControllerAdvice - pendiente) |

---

### RF-05: Métodos HTTP (Punto 3 - PDF 04)
| Método | Endpoint | Uso | Test |
|--------|----------|-----|------|
| GET | /api/libros | Listar | `listarLibros_debeRetornarListaInicial` |
| GET | /api/libros/1 | Obtener | `obtenerLibro_existente_debeRetornar200` |
| POST | /api/libros | Crear | `crearLibro_valido_debeRetornar201` |
| PUT | /api/libros/1 | Actualizar | `actualizarLibro_existente_debeRetornar200` |
| DELETE | /api/libros/1 | Eliminar | `eliminarLibro_existente_debeRetornar204` |

---

## 3. API REST - PRÉSTAMOS

### RF-06: Evaluar Préstamo `/api/prestamos/evaluar`

| Caso | Parámetros | HTTP | Respuesta | Test |
|------|------------|------|-----------|------|
| Autorizado | id=1, stock=1, prest=0 | 200 | "✅ Préstamo AUTORIZADO" | `evaluar_estudianteActivoStockDisponible_debeRetornar200Autorizado` |
| Denegado - Inactivo | id=2, stock=1, prest=0 | 400 | "❌ Préstamo DENEGADO" | `evaluar_estudianteInactivo_debeRetornar400Denegado` |
| Denegado - 3 prest | id=3, stock=1, prest=3 | 400 | "❌ Préstamo DENEGADO" | `evaluar_estudianteConTresPrestamos_debeRetornar400Denegado` |
| Denegado - No existe | id=999, stock=1, prest=0 | 400 | "❌ Préstamo DENEGADO" | `evaluar_estudianteInexistente_debeRetornar400Denegado` |
| Denegado - Sin stock | id=1, stock=0, prest=0 | 400 | "❌ Préstamo DENEGADO" | `evaluar_sinStock_debeRetornar400Denegado` |
| Parámetros faltantes | id=1 | 400 | - | `evaluar_parametrosFaltantes_debeRetornar400` |

---

## 4. CASOS BORDE (Boundary Value Analysis)

### Stock
| Valor | Esperado | Test |
|-------|----------|------|
| -5, -1, 0 | DENEGADO | `stockCeroONegativo_debeDenegar` |
| 1, 2, 10, MAX | PERMITIDO (si resto OK) | `stockPositivo_debePermitir` |

### Préstamos Activos
| Valor | Esperado | Test |
|-------|----------|------|
| -1, 0, 1, 2 | PERMITIDO | `prestamosMenorTres_debePermitir` |
| 3, 4, MAX | DENEGADO | `prestamosTresOMas_debeDenegar` |

---

## 5. TABLA DE DECISIONES (Decision Table)

| Regla | Stock | Activo | Préstamos | Resultado | Camino |
|-------|-------|--------|-----------|-----------|--------|
| R1 | ≤0 | T/F | Cualquiera | DENEGADO | C1 |
| R2 | >0 | F | Cualquiera | DENEGADO | C2 |
| R3 | >0 | T | ≥3 | DENEGADO | C3 |
| R4 | >0 | T | <3 | AUTORIZADO | C4 |

**Cobertura: 100% (8/8 combinaciones probadas en `tablaDecisionCompleta`)**

---

## 6. ESTRUCTURA DE TESTS POR CAPA

```
src/test/java/pe/edu/iesptecnojuliaca/biblio/
├── service/
│   ├── PrestamoServiceTest.java              (Existente: CP01-CP05 básicos)
│   ├── PrestamoServiceComprehensiveTest.java (NUEVO: Comprehensivo + bordes + integración)
│   ├── LibroServiceTest.java                 (Existente: básicos)
│   └── LibroServiceComprehensiveTest.java    (NUEVO: CRUD completo + flujos)
├── controller/
│   ├── PrestamoControllerIntegrationTest.java (NUEVO: REST + HTTP codes)
│   └── LibroControllerIntegrationTest.java   (NUEVO: CRUD REST completo)
├── repository/
│   ├── LibroRepositoryTest.java              (NUEVO: Capa datos)
│   └── EstudianteRepositoryTest.java         (NUEVO: Datos iniciales)
└── BiblioApplicationTests.java               (Existente: Context load)
```

---

## 7. MÉTRICAS DE COBERTURA OBJETIVO

| Métrica | Objetivo | Herramienta |
|---------|----------|-------------|
| **Line Coverage** | > 80% | JaCoCo |
| **Branch Coverage** | > 75% | JaCoCo |
| **Complexity** | V(G) ≤ 10/método | SonarQube |
| **Mutation Score** | > 60% | Pitest |

### Ejecutar con cobertura:
```bash
./mvnw clean test jacoco:report
# Reporte: target/site/jacoco/index.html
```

---

## 8. EJECUCIÓN DE TESTS

```bash
# Todos los tests
./mvnw test

# Solo unitarios (services)
./mvnw test -Dtest=*Service*Test

# Solo integración (controllers)
./mvnw test -Dtest=*Controller*Test

# Solo repositorios
./mvnw test -Dtest=*Repository*Test

# Test específico
./mvnw test -Dtest=PrestamoServiceComprehensiveTest#cp01_sinStock_debeDenegar

# Con cobertura
./mvnw test jacoco:report
```

---

## 9. DATOS DE PRUEBA (Test Data)

### EstudianteRepository (Inicial)
| ID | Nombre | Activo | Uso en Tests |
|----|--------|--------|--------------|
| 1 | Juan Pérez | true | CP01, CP03, CP04, CP05 |
| 2 | María López | false | CP02 |
| 3 | Carlos Ruiz | true | CP03, CP04, CP05 |

### LibroRepository (Inicial)
| ID | Título | Autor | Categoría | Año |
|----|--------|-------|-----------|-----|
| 1 | Java desde cero | Carlos Pérez | Programación | 2026 |
| 2 | Spring Boot básico | Ana Torres | Desarrollo Web | 2025 |
| 3 | Testing de Software | Luis Ramos | Pruebas Software | 2024 |

---

## 10. CHECKLIST DE VALIDACIÓN

- [x] CP01-CP05 implementados y pasando
- [x] Complejidad ciclomática V(G)=4 verificada
- [x] 4 caminos independientes cubiertos
- [x] Casos borde (Boundary Value Analysis)
- [x] Tabla de decisiones completa (8 reglas)
- [x] Integración Service → Repository (Mockito)
- [x] Controller Integration Tests (MockMvc)
- [x] CRUD completo Libros (GET, POST, PUT, DELETE)
- [x] Códigos HTTP: 200, 201, 204, 400, 404
- [x] Métodos HTTP: GET, POST, PUT, DELETE
- [x] Validación JSON structure
- [x] Flujo E2E: Crear → Leer → Actualizar → Eliminar
- [x] Repository tests (datos, IDs, CRUD)
- [x] Documentación de trazabilidad

---

## 11. PRÓXIMOS PASOS (Mejas Futuras)

- [ ] Tests de rendimiento (JMeter/k6)
- [ ] Tests de seguridad (OWASP ZAP)
- [ ] Tests de contrato (Pact/Spring Cloud Contract)
- [ ] Tests de mutación (Pitest)
- [ ] Tests de arquitectura (ArchUnit)
- [ ] ControllerAdvice para 500 errors
- [ ] Validación Bean Validation (@Valid, @NotNull)
- [ ] Tests de paginación (Pageable)
- [ ] Tests de filtros/búsqueda