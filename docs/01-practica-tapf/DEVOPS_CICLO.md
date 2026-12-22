# Ciclo DevOps Aplicado a BiblioTech

## Pipeline CI/CD Propuesto

### 1. Continuous Integration (CI)
```yaml
# .github/workflows/ci.yml
name: CI - BiblioTech
on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  build-and-test:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Setup Java 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven

      - name: Build
        run: ./mvnw clean compile -q

      - name: Unit Tests
        run: ./mvnw test -q

      - name: Integration Tests
        run: ./mvnw verify -q

      - name: Code Quality (SonarCloud)
        uses: SonarSource/sonarcloud-github-action@master
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}

      - name: Security Scan (OWASP Dependency Check)
        uses: dependency-check/Dependency-Check_Action@main
```

### 2. Continuous Delivery (CD)
```yaml
# .github/workflows/cd.yml
name: CD - BiblioTech
needs: build-and-test
if: github.ref == 'refs/heads/main'

jobs:
  build-image:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Build Docker Image
        run: |
          ./mvnw spring-boot:build-image \
            -Dspring-boot.build-image.imageName=bibliotech:${{ github.sha }}

      - name: Push to Registry
        run: |
          docker push bibliotech:${{ github.sha }}
          docker push bibliotech:latest

  deploy-staging:
    needs: build-image
    runs-on: ubuntu-latest
    environment: staging
    steps:
      - name: Deploy to Staging (K8s)
        run: |
          kubectl set image deployment/biblio \
            biblio=bibliotech:${{ github.sha }} -n staging
          kubectl rollout status deployment/biblio -n staging

      - name: Smoke Tests
        run: |
          sleep 30
          curl -f https://staging.biblio.tech/api/libros || exit 1

  deploy-prod:
    needs: deploy-staging
    runs-on: ubuntu-latest
    environment: production
    steps:
      - name: Blue-Green Deploy
        run: |
          # Canary 10% → 50% → 100%
          kubectl apply -f k8s/prod/canary.yaml
          sleep 60
          kubectl apply -f k8s/prod/full.yaml
```

---

## Métricas DevOps (DORA)

| Métrica | Objetivo | Herramienta |
|---------|----------|-------------|
| **Lead Time** | < 1 día | GitHub Actions + Jira |
| **Deployment Frequency** | Múltiples/día | GitHub Actions |
| **MTTR** | < 1 hora | Prometheus + Grafana |
| **Change Failure Rate** | < 15% | SonarQube + Tests |

---

## Implementación en BiblioTech

### Estructura de Ramas (GitFlow Simplificado)
```
main (production-ready)
  ↑
develop (integration)
  ↑
feature/* (PR → develop)
hotfix/* (PR → main + develop)
release/* (PR → main)
```

### Quality Gates
- ✅ Tests unitarios: 100% pasa
- ✅ Coverage: > 80%
- ✅ SonarQube: Quality Gate passed
- ✅ Security: 0 vulnerabilidades críticas/altas
- ✅ Build: Exitoso

---

## Monitoreo y Observabilidad

### Health Checks
```java
@Component
public class BiblioHealthIndicator implements HealthIndicator {
    @Autowired LibroRepository libroRepo;
    
    @Override
    public Health health() {
        try {
            long count = libroRepo.listar().size();
            return Health.up()
                .withDetail("libros", count)
                .withDetail("db", "UP")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withException(e)
                .build();
        }
    }
}
```

### Métricas Prometheus
```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

### Dashboards Grafana
- Request rate / latency / errors (RED method)
- JVM metrics (heap, GC, threads)
- Business metrics (préstamos/día, usuarios activos)

---

## Runbooks (Ejemplos)

### Incidente: Alto tiempo de respuesta en `/api/libros`
1. Verificar dashboard Grafana → JVM / DB
2. Revisar logs: `kubectl logs -l app=biblio -n prod --tail=100`
3. Si DB: `EXPLAIN ANALYZE SELECT * FROM libros`
4. Mitigación: Scale HPA, optimizar query, agregar índice
5. Post-mortem: Documentar en Confluence/Notion

---

## Referencias
- [DORA Metrics](https://dora.dev/)
- [GitHub Actions Docs](https://docs.github.com/en/actions)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Kubernetes Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/)