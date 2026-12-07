# Mali Zangu — Deploy on Render (PostgreSQL + Cloudinary)

This guide gets the API live on **Render**, connected to **Render PostgreSQL**, with **Cloudinary** for images and videos.

Repo: https://github.com/kengodhil/MaliZangu

---

## 1. Prerequisites

1. GitHub account with this repo pushed (`kengodhil/MaliZangu`).
2. [Render](https://render.com) account (free tier is fine to start).
3. [Cloudinary](https://cloudinary.com) account (free tier).

---

## 2. Cloudinary setup (CDN for images & videos)

1. Sign up / log in at https://cloudinary.com  
2. Open **Dashboard** → copy:
   - **Cloud name**
   - **API Key**
   - **API Secret**
3. Keep these for Render environment variables (never commit them).

Optional: create a folder named `malizangu` in Media Library (the app uses folder `malizangu` by default).

---

## 3. Create PostgreSQL on Render

1. Render Dashboard → **New +** → **PostgreSQL**
2. Settings:
   - **Name:** `malizangu-db`
   - **Database:** `malizangu`
   - **User:** `malizangu` (or default)
   - **Region:** same region you will use for the web service (e.g. Oregon)
   - **Plan:** Free
3. Create the database and wait until it is **Available**.
4. Open the database → **Connections** → copy **Internal Database URL**  
   (format: `postgres://USER:PASSWORD@HOST:PORT/DATABASE`)  
   You will paste this as `DATABASE_URL` on the web service.

> PostGIS: free Render Postgres may not include PostGIS. Coordinates are stored as `latitude` / `longitude` numbers and work without PostGIS for v1 maps.

---

## 4. Create the Web Service on Render

### Option A — Docker (recommended)

1. **New +** → **Web Service**
2. Connect GitHub → select **`kengodhil/MaliZangu`**
3. Settings:

| Field | Value |
|--------|--------|
| Name | `malizangu-api` |
| Region | Same as Postgres |
| Runtime | **Docker** |
| Branch | `main` |
| Plan | Free |

4. **Health Check Path:** `/actuator/health`

### Option B — Native Java (no Docker)

| Field | Value |
|--------|--------|
| Runtime | Java |
| Build Command | `mvn -B -DskipTests package` |
| Start Command | `java -Dserver.port=$PORT -jar target/malizangu-0.1.0-SNAPSHOT.jar` |

If Maven is unavailable on the native runtime, use **Docker** (Option A).

---

## 5. Environment variables (required)

In the web service → **Environment** → add:

| Key | Value | Notes |
|-----|--------|--------|
| `SPRING_PROFILES_ACTIVE` | `prod` | Production profile |
| `DATABASE_URL` | *(Internal Database URL from step 3)* | App converts `postgres://` → JDBC + SSL |
| `JWT_SECRET` | long random string (32+ chars) | Use Generate / a password manager |
| `JWT_EXPIRATION_MS` | `86400000` | 24 hours |
| `CORS_ALLOWED_ORIGINS` | `*` for testing, or your frontend origin | Restrict in production |
| `CLOUDINARY_CLOUD_NAME` | from Cloudinary dashboard | |
| `CLOUDINARY_API_KEY` | from Cloudinary dashboard | |
| `CLOUDINARY_API_SECRET` | from Cloudinary dashboard | |

Optional: `CLOUDINARY_FOLDER=malizangu`

Save → **Deploy**.

---

## 6. Wait for deploy & verify

1. Open the service **Logs**. You should see Flyway migrate and Tomcat start.
2. Health: `https://YOUR-SERVICE.onrender.com/actuator/health` → `{"status":"UP"}`
3. Swagger: `https://YOUR-SERVICE.onrender.com/swagger-ui.html`
4. Map demo: `https://YOUR-SERVICE.onrender.com/map-demo.html`

> Free tier services **spin down** after idle time; the first request after sleep can take 30–60 seconds.

---

## 7. Smoke test the live API

Replace `BASE` with your Render URL.

```bash
# Register
curl -s -X POST "$BASE/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"owner@example.com","password":"SecurePass1","fullName":"Amina Owner"}'

# Login → copy accessToken
curl -s -X POST "$BASE/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"owner@example.com","password":"SecurePass1"}'

TOKEN=paste_token_here

# Create property
curl -s -X POST "$BASE/api/v1/properties" \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Mikocheni Apartments","category":"APARTMENT_BUILDING","region":"Dar es Salaam","district":"Kinondoni","latitude":-6.765,"longitude":39.250}'

# GeoJSON
curl -s "$BASE/api/v1/properties/geojson" -H "Authorization: Bearer $TOKEN"

# Upload image (Cloudinary CDN)
curl -s -X POST "$BASE/api/v1/media/images" \
  -H "Authorization: Bearer $TOKEN" -F "file=@/path/to/photo.jpg"

# Upload video
curl -s -X POST "$BASE/api/v1/media/videos" \
  -H "Authorization: Bearer $TOKEN" -F "file=@/path/to/clip.mp4"
```

---

## 8. Common failures

| Symptom | Fix |
|---------|-----|
| Build fails on Maven | Use **Docker** runtime |
| App crashes on DB | Use **Internal** Database URL |
| JWT errors | `JWT_SECRET` must be 32+ characters |
| Cloudinary 401 | Check cloud name / api key / secret |
| Health check fails | Path `/actuator/health`; wait for first boot |
| CORS errors | Set `CORS_ALLOWED_ORIGINS=*` for tests |

---

## 9. Security notes

- Never commit real secrets.
- Prefer Internal Database URL on Render.
- Restrict CORS once you have a real frontend domain.
- Sensitive documents should use private Cloudinary delivery later.

**Product:** Mali Zangu — GIS Property & Asset Management SaaS (Tanzania)
