# Productos Service

![CI](https://github.com/[usuario]/apellido-post2-u9/actions/workflows/ci.yml/badge.svg)

Microservicio de gestión de productos con **Spring Boot 3.3**, suite de pruebas unitarias y de integración con **JUnit 5 + Mockito**, y pipeline de CI con **GitHub Actions + JaCoCo**.

## Tecnologías

- Java 21 · Spring Boot 3.3 · Spring Data JPA · H2 (en memoria) · Lombok
- JUnit 5 · Mockito · @DataJpaTest · @WebMvcTest · JaCoCo · GitHub Actions

## Estructura del Proyecto

```
src/
├── main/java/com/universidad/productosservice/
│   ├── ProductosServiceApplication.java
│   ├── domain/Producto.java                 ← Entidad JPA
│   ├── repository/ProductoRepository.java   ← JpaRepository
│   ├── service/ProductoService.java         ← Interfaz
│   ├── service/ProductoServiceImpl.java     ← Lógica de negocio
│   └── controller/ProductoController.java  ← REST Controller
└── test/java/com/universidad/productosservice/
    ├── service/ProductoServiceImplTest.java  ← Unitarias (Mockito)
    ├── repository/ProductoRepositoryTest.java← @DataJpaTest
    └── controller/ProductoControllerTest.java← @WebMvcTest

.github/workflows/ci.yml                     ← Pipeline CI
```

## Ejecutar las pruebas

```bash
mvn test      # Solo pruebas unitarias
mvn verify    # Pruebas + reporte JaCoCo
```

Reporte de cobertura: `target/site/jacoco/index.html`

## Cobertura JaCoCo

> Reemplazar con captura del reporte tras ejecutar `mvn verify`

![Captura JaCoCo](docs/jacoco-report.png)

Objetivo: **≥ 70% de cobertura de líneas** en `ProductoServiceImpl`.

## Endpoints REST

| Método | URL | HTTP |
|--------|-----|------|
| GET | `/api/productos` | 200 |
| GET | `/api/productos/{id}` | 200 / 404 |
| POST | `/api/productos` | 201 / 400 |
| PATCH | `/api/productos/{id}/stock` | 200 / 404 |
| DELETE | `/api/productos/{id}` | 204 / 404 |

## Evidencia de pruebas en verde

> Adjuntar captura de `mvn test` con BUILD SUCCESS aquí.
