# 📋 Tabla Visual de Casos de Prueba - BiblioTech

> **Proyecto:** BiblioTech  
> **Módulo:** PrestamoService - `puedePrestar(stock, lectorActivo, prestamosActivos)`  
> **Complejidad Ciclomática:** V(G) = 4  
> **Fecha:** 2026-12-22

---

## 🎯 Resumen Ejecutivo

| Métrica | Valor |
|---------|-------|
| **Decisiones (ifs)** | 3 |
| **Complejidad Ciclomática V(G)** | 4 |
| **Caminos Independientes** | 4 |
| **Casos de Prueba Diseñados** | 5 (CP01-CP05) |
| **Cobertura de Caminos** | 100% (4/4) |
| **Cobertura de Decisiones** | 100% (3/3) |

---

## 📊 Tabla de Casos de Prueba (Formato Visual)

```
┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                           CASOS DE PRUEBA - PRESTAMOSERVICE                                         │
├──────┬───────────┬────────┬────────────┬─────────────┬──────────────┬────────────┬────────────────┤
│  ID  │  Nombre   │ Stock  │  Activo    │ Préstamos   │  Esperado    │  Camino    │  Regla/Nota    │
├──────┼───────────┼────────┼────────────┼─────────────┼──────────────┼────────────┼────────────────┤
│ CP01 │ Sin stock │   0    │   true     │      0      │   DENEGADO   │     1      │ stock <= 0     │
│ CP02 │ Inactivo  │   1    │   false    │      0      │   DENEGADO   │     2      │ !lectorActivo  │
│ CP03 │ 3+ prest. │   1    │   true     │      3      │   DENEGADO   │     3      │ prestamos >= 3 │
│ CP04 │ Éxito     │   1    │   true     │      0      │  AUTORIZADO  │     4      │ Todos OK       │
│ CP05 │ Límite 2  │   1    │   true     │      2      │  AUTORIZADO  │     4      │ Límite inferior│
└──────┴───────────┴────────┴────────────┴─────────────┴──────────────┴────────────┴────────────────┘
```

---

## 🔄 Tabla de Decisiones (Decision Table)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         TABLA DE DECISIONES                                 │
├─────┬──────────┬─────────┬─────────────┬────────────┬─────────┬────────────┤
│ Reg │ Condición:           │ Condición:  │ Condición:  │ Acción  │  Camino  │
│     │ stock <= 0           │ !lectorAct  │ prest >= 3  │         │          │
├─────┼──────────┼─────────┼─────────────┼────────────┼─────────┼────────────┤
│ R1  │    V     │   -     │      -      │  DENEGADO  │    C1   │ (Short-circuit)│
│ R2  │    F     │    V    │      -      │  DENEGADO  │    C2   │              │
│ R3  │    F     │    F    │      V      │  DENEGADO  │    C3   │              │
│ R4  │    F     │    F    │      F      │ AUTORIZADO │    C4   │ (Camino feliz) │
└─────┴──────────┴─────────┴─────────────┴────────────┴─────────┴────────────┘
Leyenda: V=Verdadero, F=Falso, -=No evaluado (short-circuit)
```

---

## 🧪 Casos de Prueba Detallados (Formato IEEE 829)

### CP01 - Préstamo Sin Stock
| Campo | Valor |
|-------|-------|
| **ID** | CP01 |
| **Nombre** | `noDebePrestarSinStock` |
| **Descripción** | Verificar que se deniega préstamo cuando stock = 0 |
| **Precondiciones** | Sistema inicializado |
| **Datos Entrada** | `stock=0, lectorActivo=true, prestamosActivos=0` |
| **Resultado Esperado** | `false` (DENEGADO) |
| **Camino Cubierto** | C1: `stock <= 0` → return false |
| **Prioridad** | Crítica |
| **Automatizado** | ✅ JUnit 5 |

### CP02 - Préstamo con Lector Inactivo
| Campo | Valor |
|-------|-------|
| **ID** | CP02 |
| **Nombre** | `noDebePrestarSiLectorInactivo` |
| **Descripción** | Verificar denegación cuando lector no está activo |
| **Precondiciones** | Stock disponible |
| **Datos Entrada** | `stock=1, lectorActivo=false, prestamosActivos=0` |
| **Resultado Esperado** | `false` (DENEGADO) |
| **Camino Cubierto** | C2: `stock > 0` ∧ `!lectorActivo` → return false |
| **Prioridad** | Crítica |
| **Automatizado** | ✅ JUnit 5 |

### CP03 - Préstamo con 3+ Préstamos Activos
| Campo | Valor |
|-------|-------|
| **ID** | CP03 |
| **Nombre** | `noDebePrestarSiTieneTresPrestamosActivos` |
| **Descripción** | Verificar denegación al alcanzar límite de 3 préstamos |
| **Precondiciones** | Stock disponible, lector activo |
| **Datos Entrada** | `stock=1, lectorActivo=true, prestamosActivos=3` |
| **Resultado Esperado** | `false` (DENEGADO) |
| **Camino Cubierto** | C3: `stock > 0` ∧ `lectorActivo` ∧ `prestamos >= 3` |
| **Prioridad** | Crítica |
| **Automatizado** | ✅ JUnit 5 + Parameterized (3,4,5,10,100) |

### CP04 - Préstamo Exitoso (Happy Path)
| Campo | Valor |
|-------|-------|
| **ID** | CP04 |
| **Nombre** | `debePrestarSiCumpleTodasLasCondiciones` |
| **Descripción** | Verificar autorización cuando todas condiciones se cumplen |
| **Precondiciones** | Stock > 0, lector activo, < 3 préstamos |
| **Datos Entrada** | `stock=1, lectorActivo=true, prestamosActivos=0` |
| **Resultado Esperado** | `true` (AUTORIZADO) |
| **Camino Cubierto** | C4: Todas condiciones false → return true |
| **Prioridad** | Crítica |
| **Automatizado** | ✅ JUnit 5 + 4 combinaciones válidas |

### CP05 - Límite Inferior (2 Préstamos)
| Campo | Valor |
|-------|-------|
| **ID** | CP05 |
| **Nombre** | `debePrestarSiTieneDosPrestamosActivos` |
| **Descripción** | Verificar autorización en límite inferior válido (2 préstamos) |
| **Precondiciones** | Stock > 0, lector activo |
| **Datos Entrada** | `stock=1, lectorActivo=true, prestamosActivos=2` |
| **Resultado Esperado** | `true` (AUTORIZADO) |
| **Camino Cubierto** | C4: Límite borde (boundary value) |
| **Prioridad** | Alta |
| **Automatizado** | ✅ JUnit 5 |

---

## 📈 Análisis de Complejidad Ciclomática

```
Método: puedePrestar(int stock, boolean lectorActivo, int prestamosActivos)

┌─────────────────────────────────────────────────────────────┐
│                    GRAFO DE FLUJO (CFG)                     │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│     [INICIO]                                                │
│        │                                                    │
│        ▼                                                    │
│  ┌─────────┐                                               │
  │ stock   │──Sí──► [RETURN FALSE]  ←─── Camino C1          │
  │ <= 0?   │                                               │
  └────┬────┘                                               │
       │ No                                                 │
       ▼                                                    │
  ┌─────────────┐                                          │
  │!lectorActivo│──Sí──► [RETURN FALSE]  ←─── Camino C2    │
  └──────┬──────┘                                          │
       │ No                                                 │
       ▼                                                    │
  ┌─────────────────┐                                      │
  │prestamosActivos │──Sí──► [RETURN FALSE]  ←─── Camino C3│
  │    >= 3?        │                                      │
  └────────┬────────┘                                      │
       │ No                                                 │
       ▼                                                    │
  ┌─────────────┐                                          │
  │RETURN TRUE  │  ←────────────── Camino C4 (Happy Path) │
  └─────────────┘                                          │
       │                                                    │
       ▼                                                    │
     [FIN]                                                  │
                                                             │
├─────────────────────────────────────────────────────────────┤
│ Métricas:                                                   │
│ • Nodos (N): 6                                              │
│ • Aristas (E): 7                                            │
│ • Componentes conexos (P): 1                                │
│ • V(G) = E - N + 2P = 7 - 6 + 2 = 4                        │
│ • Decisiones: 3 (3 nodos de decisión)                       │
│ • Caminos independientes: 4                                 │
└─────────────────────────────────────────────────────────────┘
```

---

## 📋 Matriz de Trazabilidad

```
┌─────────────┬──────────────────────┬────────────────────────────────────┐
│ Requerimiento │ Caso Prueba        │ Test Automatizado                  │
├─────────────┼──────────────────────┼────────────────────────────────────┤
│ RF-01: Stock  │ CP01               │ PrestamoServiceComprehensiveTest   │
│    > 0        │                    │ .cp01_sinStock_debeDenegar()       │
├─────────────┼──────────────────────┼────────────────────────────────────┤
│ RF-02: Activo │ CP02               │ .cp02_lectorInactivo_debeDenegar() │
├─────────────┼──────────────────────┼────────────────────────────────────┤
│ RF-03: < 3    │ CP03, CP05         │ .cp03_tresPrestamos_debeDenegar()  │
│   préstamos   │                    │ .cp05_dosPrestamos_debeAutorizar() │
├─────────────┼──────────────────────┼────────────────────────────────────┤
│ RF-04: Éxito  │ CP04               │ .cp04_todoCorrecto_debeAutorizar() │
├─────────────┼──────────────────────┼────────────────────────────────────┤
│ V(G) = 4      │ C1,C2,C3,C4        │ .verificarCoberturaCaminos()       │
│ 4 caminos     │                    │ .tablaDecisionCompleta() (8 reglas)│
└─────────────┴──────────────────────┴────────────────────────────────────┘
```

---

## ✅ Checklist de Validación

```
□ CP01: Sin stock → DENEGADO                    ✅ PASS
□ CP02: Lector inactivo → DENEGADO              ✅ PASS
□ CP03: 3+ préstamos → DENEGADO                 ✅ PASS
□ CP04: Todo OK → AUTORIZADO                    ✅ PASS
□ CP05: 2 préstamos (límite) → AUTORIZADO       ✅ PASS
□ Camino C1 cubierto (stock <= 0)               ✅ PASS
□ Camino C2 cubierto (!lectorActivo)            ✅ PASS
□ Camino C3 cubierto (prestamos >= 3)           ✅ PASS
□ Camino C4 cubierto (todos OK)                 ✅ PASS
□ Tabla de decisiones 8/8 reglas                ✅ PASS
□ Boundary Value Analysis (stock, préstamos)    ✅ PASS
□ Integración con Repository (mock)             ✅ PASS
□ Cobertura V(G)=4 verificada                   ✅ PASS
```

---

## 🚀 Ejecución

```bash
# Ejecutar todos los tests de préstamo
./mvnw test -Dtest=PrestamoServiceComprehensiveTest

# Solo casos CP01-CP05
./mvnw test -Dtest=PrestamoServiceComprehensiveTest#cp0*

# Con cobertura
./mvnw test jacoco:report
# Ver: target/site/jacoco/index.html
```

---

## 📁 Archivos Relacionados

| Archivo | Descripción |
|---------|-------------|
| `src/test/.../PrestamoServiceComprehensiveTest.java` | 47 tests comprehensivos |
| `src/test/.../PrestamoServiceTest.java` | 5 tests básicos CP01-CP05 |
| `docs/test-cases/CASOS_PRUEBA_BIBLIOTECH.md` | Matriz trazabilidad completa |
| `docs/tapf-pc03/CASO_BIBLIOTECH_JUNIT.md` | Análisis V(G)=4 + grafo |

---

*Generado automáticamente - Rama: `feature/test-cases-table`*