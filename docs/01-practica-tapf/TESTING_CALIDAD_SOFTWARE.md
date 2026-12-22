# 01-Practica TAPF - Testing y Calidad del Software

## Objetivo
Que el estudiante responda y elabore lo solicitado referente a "CALIDAD DEL SOFTWARE Y DEVOPS"

---

## 1. Testing de Software y Calidad

### ¿Cómo mejora el Testing la Calidad del Software?

| Aspecto | Mejora |
|---------|--------|
| **Detección temprana** | Encuentra defectos en fases tempranas (shift-left) |
| **Prevención de regresiones** | Garantiza que cambios no rompan funcionalidad existente |
| **Documentación viva** | Los tests sirven como especificación ejecutable |
| **Confianza en despliegue** | Permite CI/CD seguro |
| **Reducción de costos** | Corregir bug en producción cuesta 10-100x más |

---

## 2. Pruebas Manuales vs Automatizadas

| Criterio | Manuales | Automatizadas |
|----------|----------|---------------|
| **Velocidad** | Lentas | Rápidas (ejecución paralela) |
| **Repetibilidad** | Propensas a error humano | Consistentes |
| **Costo inicial** | Bajo | Alto (setup + mantenimiento) |
| **Costo a largo plazo** | Alto (repetitivas) | Bajo (ROI tras ~3 ejecuciones) |
| **Cobertura** | Limitada por tiempo | Amplia (miles de casos) |
| **Tipos ideales** | Exploratorias, UX, Usabilidad | Regresión, Unidad, Integración, Performance |
| **Feedback** | Horas/días | Minutos |

---

## 3. Tipos de Pruebas Funcionales

### Pruebas Unitarias (Unit Testing)
- **Definición**: Verifican la unidad más pequeña de código (método/clase) en aislamiento
- **Ejemplo**: `PrestamoService.puedePrestar()` con mocks de repositorio
- **Herramientas**: JUnit, Mockito, TestNG

### Pruebas de Integración (Integration Testing)
- **Definición**: Verifican la interacción entre componentes
- **Ejemplo**: `PrestamoController → PrestamoService → EstudianteRepository`
- **Herramientas**: Spring Boot Test, TestContainers

### Pruebas de Sistema (System Testing)
- **Definición**: Verifican el sistema completo end-to-end
- **Ejemplo**: Flujo completo: Login → Buscar libro → Préstamo → Devolución
- **Herramientas**: Selenium, Cypress, Playwright

### Pruebas de Aceptación (Acceptance Testing)
- **Definición**: Validan que el software cumple requisitos del negocio
- **Ejemplo**: "Como bibliotecario, quiero prestar libros a estudiantes activos"
- **Herramientas**: Cucumber, SpecFlow, Postman

### Pruebas de Regresión (Regression Testing)
- **Definición**: Aseguran que cambios no rompen funcionalidad previa
- **Ejemplo**: Suite completa tras cada commit en CI/CD
- **Estrategia**: Automatizar al máximo, priorizar críticos

### Pruebas de Humo (Smoke Testing)
- **Definición**: Verificación rápida de funcionalidad crítica
- **Ejemplo**: Health check, login, endpoint principal responde 200
- **Cuándo**: Post-despliegue, pre-merge

---

## 4. Tipos de Pruebas No Funcionales

### Pruebas de Desempeño (Performance Testing)
- **Métricas**: Tiempo respuesta, throughput, latencia
- **Tipos**: Carga, estrés, volumen, soak/endurance
- **Herramientas**: JMeter, k6, Gatling

### Pruebas de Seguridad (Security Testing)
- **Enfoque**: OWASP Top 10, pentesting, SAST/DAST
- **Ejemplos**: SQL Injection, XSS, Auth/Autz, datos sensibles

### Pruebas de Usabilidad (Usability Testing)
- **Enfoque**: UX, accesibilidad (WCAG), facilidad de uso
- **Métodos**: Pruebas con usuarios, heurísticas Nielsen

### Pruebas de Compatibilidad (Compatibility Testing)
- **Matriz**: Navegadores × OS × Dispositivos × Resoluciones
- **Herramientas**: BrowserStack, Sauce Labs

### Pruebas de Estrés (Stress/Load Testing)
- **Objetivo**: Encontrar punto de ruptura del sistema
- **Métrica**: Punto donde tiempo respuesta degrada o falla

---

## 5. Ciclo DevOps - Fases

```
┌─────────┐   ┌──────────┐   ┌────────┐   ┌──────────┐   ┌───────────┐
│ PLANEAR │→  │ CONSTRUIR│→  │ PROBAR │→  │DESPLEGAR │→  │ MONITOREAR│
└─────────┘   └──────────┘   └────────┘   └──────────┘   └───────────┘
      ↑                                                          │
      └──────────────────────────────────────────────────────────┘
                         FEEDBACK LOOP
```

| Fase | Actividades | Herramientas |
|------|-------------|--------------|
| **Planear** | Backlog, sprint planning, historias de usuario | Jira, Azure Boards, Trello |
| **Construir** | Commit, build, compile, package | Maven, Gradle, GitHub Actions |
| **Probar** | Unit, integration, contract, e2e, security | JUnit, Postman, SonarQube, OWASP ZAP |
| **Desplegar** | Deploy a staging/prod, blue-green, canary | Docker, K8s, Helm, ArgoCD |
| **Monitorear** | Logs, métricas, alertas, tracing | Prometheus, Grafana, ELK, Jaeger |

---

## 6. Ejemplo DevOps - Problema Tradicional vs Enfoque DevOps

### Problema Tradicional
```
Desarrollador → termina código → "en mi PC funciona" 
→ entrega → alguien despliega manualmente → falla en prod
```

### Enfoque DevOps
```
Planificar → Codificar → Construir → Probar → 
Liberar → Desplegar → Operar → Monitorear → (feedback a Planificar)
```

### Ejemplo Proyecto BiblioTech
```yaml
# .github/workflows/ci.yml
name: CI/CD BiblioTech
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '21', distribution: 'temurin' }
      - run: ./mvnw test
      - run: ./mvnw verify
  deploy-staging:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - run: ./mvnw spring-boot:build-image
      - run: kubectl apply -f k8s/staging/
```

---

## Referencias
- ISTQB Foundation Level Syllabus
- DevOps Handbook (Kim, Humble, Debois, Willis)
- Accelerate (Forsgren, Humble, Kim)
- Testing Pyramid (Mike Cohn)
- Shift-Left Testing