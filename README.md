# Sistema de Alertas Médicas en Tiempo Real

**Experiencia 2 — Desarrollo Cloud Native I (DSY2206) — Semana 6**

Backend asíncrono basado en colas (RabbitMQ) y microservicios Spring Boot para
gestionar señales vitales de pacientes críticos de un hospital.

## Arquitectura

```
Dispositivos médicos
        │ REST (señales vitales)
        ▼
 productor-signos ──┐                ┌── productor-resumen (@Scheduled cada 5 min)
 (Productor 1)      │                │   (Productor 2)
                    ▼                ▼
            ┌──────────── RabbitMQ ────────────┐
            │   exchange → colas de alerta      │
            └──────┬──────────────────┬─────────┘
                   ▼                  ▼
       consumidor-oracle      consumidor-json
       (Consumidor 1)         (Consumidor 2)
       JPA → Oracle XE        Jackson → archivos .json
       + CRUD REST
```

| Componente          | Rol                                                                 |
|---------------------|---------------------------------------------------------------------|
| `productor-signos`  | Recibe señales vitales por REST; si detecta anomalía publica alerta |
| `productor-resumen` | Envía resumen periódico de señales vitales cada 5 min               |
| `consumidor-oracle` | Persiste alertas en Oracle (JPA) y expone CRUD REST                 |
| `consumidor-json`   | Genera archivos `.json` con las alertas (Jackson)                   |
| `oracle-db`         | Base de datos Oracle XE 21c (desarrollo local)                      |
| `rabbitmq`          | Broker de mensajería (se agrega en Fase 1)                          |

## Requisitos

- Docker Desktop (Docker 28+, Compose v2)
- Java 17 + Maven (para desarrollo de los microservicios)

---

## Fase 0 — Base de datos Oracle XE (paso a paso)

1. **Levantar Oracle XE:**
   ```bash
   docker compose up -d oracle-db
   ```

2. **Esperar la inicialización** (la primera vez tarda ~1–2 min). Verificar estado:
   ```bash
   docker compose ps
   docker compose logs -f oracle-db   # esperar el mensaje "DATABASE IS READY TO USE!"
   ```

3. **Datos de conexión:**

   | Parámetro     | Valor                                       |
   |---------------|---------------------------------------------|
   | Host          | `localhost`                                 |
   | Puerto (host) | `1522`  *(mapeado al 1521 del contenedor)*   |
   | Service name  | `XEPDB1`                                      |
   | Usuario app   | `hospital`                                   |
   | Password app  | `hospital123`                                |
   | JDBC URL      | `jdbc:oracle:thin:@//localhost:1522/XEPDB1`  |
   | Admin (SYS)   | `system` / `Oracle123`                       |

   > **Nota:** se usa el puerto host **1522** porque el 1521 ya está ocupado por un
   > Oracle instalado localmente en el equipo. Desde los contenedores de los
   > microservicios el host es `oracle-db` y el puerto **1521**
   > (`jdbc:oracle:thin:@//oracle-db:1521/XEPDB1`).

4. **Verificar el esquema creado** (tablas `ALERTAS` y `RESUMENES`):
   ```bash
   docker exec -it hospital-oracle sqlplus hospital/hospital123@//localhost:1521/XEPDB1
   ```
   ```sql
   SELECT table_name FROM user_tables;
   SELECT * FROM alertas;
   ```

5. **Detener / reiniciar:**
   ```bash
   docker compose stop oracle-db     # detener conservando datos
   docker compose down               # detener y eliminar contenedor (el volumen persiste)
   docker compose down -v            # ⚠ elimina también los datos (vuelve a ejecutar los scripts init)
   ```

> Los scripts de `infra/oracle/init/` solo se ejecutan en la **primera** creación de la
> base. Si modificas el esquema, usa `docker compose down -v` para recrearla.

---

## Fase 1 — Broker de mensajería RabbitMQ (paso a paso)

1. **Levantar RabbitMQ:**
   ```bash
   docker compose up -d rabbitmq
   ```

2. **Panel de administración:** http://localhost:15672 — usuario `hospital` / `hospital123`

3. **Topología** (se carga automáticamente desde `infra/rabbitmq/definitions.json`):

   | Elemento     | Nombre            | Detalle                                            |
   |--------------|-------------------|----------------------------------------------------|
   | Exchange     | `hospital.signos` | tipo `topic`, durable                              |
   | Cola         | `alertas.oracle.q`| alertas → las persiste el Consumidor 1 (Oracle)    |
   | Cola         | `alertas.json.q`  | alertas → el Consumidor 2 genera `.json`           |
   | Cola         | `resumenes.q`     | resúmenes periódicos del Productor 2               |
   | Binding      | `alerta.#`        | enruta a `alertas.oracle.q` **y** `alertas.json.q` |
   | Binding      | `resumen.#`       | enruta a `resumenes.q`                             |

   ```
                       routing key "alerta.#"   ┌─► alertas.oracle.q
   Productor 1 ─► [ hospital.signos (topic) ] ──┤
                                                └─► alertas.json.q
                       routing key "resumen.#"
   Productor 2 ─► [ hospital.signos (topic) ] ───► resumenes.q
   ```

4. **Datos de conexión AMQP** (para los microservicios):

   | Parámetro    | Desde el host | Desde contenedores |
   |--------------|---------------|--------------------|
   | Host         | `localhost`   | `rabbitmq`         |
   | Puerto AMQP  | `5672`        | `5672`             |
   | Usuario      | `hospital`    | `hospital`         |
   | Password     | `hospital123` | `hospital123`      |
   | Virtual host | `/`           | `/`                |

5. **Verificar la topología y probar el ruteo:**
   ```bash
   docker exec hospital-rabbitmq rabbitmqctl list_queues name messages
   docker exec hospital-rabbitmq rabbitmqctl list_bindings source_name destination_name routing_key

   # Publicar una alerta de prueba (debe llegar a las 2 colas de alerta)
   curl -u hospital:hospital123 -H "content-type:application/json" \
     -XPOST http://localhost:15672/api/exchanges/%2f/hospital.signos/publish \
     -d '{"properties":{},"routing_key":"alerta.test","payload":"hola","payload_encoding":"string"}'
   ```

---

## Levantar / detener toda la infraestructura

```bash
docker compose up -d            # Oracle + RabbitMQ
docker compose ps               # estado
docker compose stop             # detener (conserva datos)
docker compose down             # eliminar contenedores (los volúmenes persisten)
docker compose down -v          # ⚠ elimina también los datos
```

---

## Fase 2 — Microservicios productores

### `productor-signos` (Productor 1) — puerto 8081

API REST que recibe lecturas de signos vitales. Si el valor sale del rango normal
(configurable en `application.yml`), construye una alerta y la publica en
`hospital.signos` con routing key `alerta.<tipo>`.

| Método | Endpoint                 | Descripción                                  |
|--------|--------------------------|----------------------------------------------|
| POST   | `/api/signos`            | Recibe una lectura y evalúa si genera alerta |
| GET    | `/api/signos/umbrales`   | Lista los rangos normales configurados       |
| GET    | `/api/signos/health`     | Estado del servicio                          |

```bash
# Señal anómala (taquicardia) -> genera alerta CRÍTICA a las 2 colas de alerta
curl -H "content-type:application/json" -XPOST http://localhost:8081/api/signos \
  -d '{"pacienteId":"PAC-010","tipoSigno":"FRECUENCIA_CARDIACA","valor":155,"unidad":"lpm"}'
```

### `productor-resumen` (Productor 2) — puerto 8082

Tarea `@Scheduled` (cada 5 min por defecto, `app.intervalo-ms`) que publica resúmenes
periódicos de señales vitales con routing key `resumen.<tipo>` para el registro histórico.
Incluye un endpoint para dispararlo manualmente (útil en la demo).

| Método | Endpoint                 | Descripción                              |
|--------|--------------------------|------------------------------------------|
| POST   | `/api/resumen/generar`   | Genera y publica resúmenes inmediatamente |
| GET    | `/api/resumen/health`    | Estado del servicio                      |

```bash
curl -XPOST http://localhost:8082/api/resumen/generar
```

> Para la demo se puede acortar el intervalo del Productor 2 con la variable de entorno
> `APP_INTERVALO_MS` (p.ej. `60000` = 1 min) en el `docker-compose.yml`.

---

## Fase 3 — Microservicios consumidores

### `consumidor-oracle` (Consumidor 1) — puerto 8083

Escucha `alertas.oracle.q` y `resumenes.q`, persiste en Oracle (JPA/Hibernate) y
expone el **CRUD REST completo** de alertas para el personal médico.

| Método | Endpoint                          | Descripción                          |
|--------|-----------------------------------|--------------------------------------|
| GET    | `/api/alertas`                    | Lista alertas (`?pacienteId=` `?severidad=`) |
| GET    | `/api/alertas/{id}`               | Obtiene una alerta                   |
| POST   | `/api/alertas`                    | Crea una alerta                      |
| PUT    | `/api/alertas/{id}`               | Actualiza una alerta                 |
| DELETE | `/api/alertas/{id}`               | Elimina una alerta                   |
| GET    | `/api/resumenes`                  | Lista resúmenes históricos           |

```bash
curl http://localhost:8083/api/alertas
curl http://localhost:8083/api/alertas?pacienteId=PAC-555
```

### `consumidor-json` (Consumidor 2) — puerto 8084

Escucha `alertas.json.q` y genera un archivo `.json` por alerta (Jackson) en el
directorio configurado, montado en `./data/alertas` del host.

```bash
ls ./data/alertas/            # archivos alerta-<paciente>-<fecha>-<seq>.json
curl http://localhost:8084/api/json/health
```

### Flujo completo verificado

```
POST /api/signos (8081)  ─►  hospital.signos  ─►  alertas.oracle.q ─► Oracle (tabla ALERTAS) + CRUD
                                              └►  alertas.json.q   ─► archivo .json en ./data/alertas
POST /api/resumen/generar (8082) ─► resumenes.q ─► Oracle (tabla RESUMENES)
```

---

## Demo rápida de extremo a extremo

```bash
# 1) Generar una alerta crítica (SpO2 baja)
curl -H "content-type:application/json" -XPOST http://localhost:8081/api/signos \
  -d '{"pacienteId":"PAC-555","tipoSigno":"SPO2","valor":78,"unidad":"%"}'

# 2) Ver la alerta persistida en Oracle (vía API del Consumidor 1)
curl http://localhost:8083/api/alertas?pacienteId=PAC-555

# 3) Ver el archivo .json generado por el Consumidor 2
ls ./data/alertas/

# 4) Generar resúmenes y consultarlos
curl -XPOST http://localhost:8082/api/resumen/generar
curl http://localhost:8083/api/resumenes
```

---

## Puertos de los servicios

| Servicio            | Puerto | URL                                   |
|---------------------|--------|---------------------------------------|
| productor-signos    | 8081   | http://localhost:8081/api/signos      |
| productor-resumen   | 8082   | http://localhost:8082/api/resumen     |
| consumidor-oracle   | 8083   | http://localhost:8083/api/alertas     |
| consumidor-json     | 8084   | http://localhost:8084/api/json/health |
| RabbitMQ (panel)    | 15672  | http://localhost:15672                |
| Oracle XE           | 1522   | jdbc:oracle:thin:@//localhost:1522/XEPDB1 |
