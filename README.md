# Mali Zangu

**GIS-enabled Property and Real Estate Asset Management SaaS** for Tanzania.

PropTech platform for individual property owners, management agencies, and institutional owners.
Ownership and management are modeled as **separate** relationships.

| | |
|---|---|
| **Stack** | Java 21 · Spring Boot 3.4 · Spring Security (JWT) · Spring Data JPA · PostgreSQL · Flyway · Leaflet-ready GeoJSON APIs |
| **Hosting** | Render + PostgreSQL · Cloudinary · GitHub Actions |
| **Repo** | https://github.com/kengodhil/MaliZangu |

## Quick start

```bash
cp .env.example .env
export $(grep -v '^#' .env | xargs)
mvn spring-boot:run
```

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Map demo: http://localhost:8080/map-demo.html

Register: `POST /api/v1/auth/register`  
Login: `POST /api/v1/auth/login`  
Properties: `POST/GET /api/v1/properties`  
GeoJSON: `GET /api/v1/properties/geojson`

## Brand

Navy `#16324F` · Green `#2F6B4F` · Sand `#D8C3A5` · Off-white `#F5F3EE`
