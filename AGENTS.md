# Reglas del workspace · PoliWallet

Este archivo resume las decisiones de arquitectura y las reglas obligatorias derivadas del SDD v1.0 (`docs/PoliWallet_Diseno_Software_v1.0.pdf`). **Cualquier cambio futuro debe respetarlas.**

---

## Reglas de diseño obligatorias

1. **Importes en centavos enteros (`Long`, `amount_minor`):**
   - Nunca usar `Double` ni `Float` para representar, sumar o calcular importes o porcentajes de presupuesto (DD-04).
   - Para parsear entrada de usuario o formatear a texto MXN se permite `BigDecimal` únicamente en el borde (`AmountParser`, `MoneyFormatter`), devolviendo siempre `Long` en el dominio y en Room.

2. **UUID generado en el dispositivo:**
   - Todo movimiento y operación outbox recibe un UUID v4 generado localmente mediante `IdGenerator` (`UuidIdGenerator`) antes de persistirse (DD-03).

3. **Esquema Room y tabla outbox `sync_operations`:**
   - Tablas del núcleo local: `financial_transactions`, `categories`, `payment_methods`, `budgets`, `receipts` (solo metadatos, nunca blobs de imagen) y `sync_operations`.
   - `sync_operations` usa referencia polimórfica (`entity_type` + `entity_id`, sin FK directa) y los estados exactos de D-06: `PENDING`, `SYNCING`, `SYNCED`, `FAILED_RETRYABLE`, `FAILED_PERMANENT`, `CONFLICT`, además de `operation_id`, `operation_type`, `attempts`, `next_attempt_at`, `last_error`, `created_at`.
   - Mantener `exportSchema = true` y versionar los JSON generados en `app/schemas/`.

4. **Atomicidad movimiento/presupuesto + outbox:**
   - Guardar (crear, editar o marcar borrado lógico) un movimiento o presupuesto y encolar su operación en `sync_operations` debe ocurrir **siempre en UNA sola transacción Room** (`database.withTransaction { ... }`).

5. **Separación estricta MVVM + Repository (D-02):**
   - Flujo obligatorio: `Composable → ViewModel → UseCase → Repository → Room / DataStore / Remote`.
   - La capa `presentation/` nunca importa `com.poliwallet.data.*`, `com.poliwallet.domain.repository.*`, `androidx.room.*` ni `androidx.datastore.*`. Esto se verifica automáticamente con `PresentationBoundariesTest`.

6. **Pureza de `domain/`:**
   - `domain/` es Kotlin puro y no puede importar `android.*`, `androidx.*`, `dagger.*` ni `com.google.android.*` (solo Kotlin stdlib, JVM `java.time`/`java.math`, `kotlinx.coroutines` y `javax.inject.Inject`). Esto se verifica automáticamente con `DomainPurityTest`.

7. **Textos de UI en `strings.xml` (español):**
   - Todo texto visible al usuario debe estar en `app/src/main/res/values/strings.xml`.
   - Los catálogos precargados usan `system_key` (`food`, `transport`, `school`, `entertainment`, `health`, `other`, `income`; `cash`, `debit_card`, `credit_card`, `transfer`) y `CatalogLabels` los mapea a `R.string.*`. Solo las categorías/métodos personalizados por el usuario (`system_key = null`) muestran su campo `name`.

8. **Precarga de catálogos en primera ejecución:**
   - `SeedDatabaseCallback.onCreate` precarga las 7 categorías comunes y los 4 métodos de pago con UUIDs fijos (`DefaultCatalog`) usando `INSERT OR IGNORE`.

---

## Decisiones de diseño cerradas por el equipo

- **`user_id` / `owner_id`:** nullable mientras no exista autenticación (`null` = dato local sin dueño; se vinculará en la fase Auth).
- **Borrado lógico:** las tablas `financial_transactions` y `budgets` incluyen `deleted_at` (tombstone), `version`, `created_at` y `updated_at`. Nunca aplicar "última escritura gana" de forma silenciosa para movimientos financieros.
- **Métodos de pago:** precargados (Efectivo, Tarjeta de débito, Tarjeta de crédito, Transferencia) y **opcionales** en el formulario de movimiento.
- **Semana del presupuesto:** inicia en **lunes** (ISO-8601), usando la zona horaria del dispositivo (`Clock`).
- **Ciclo de vida (CP-04):** el estado editable de los formularios debe sobrevivir rotación y recreación de proceso (`SavedStateHandle`).

---

## Límites de fase y ambigüedades del SDD

- **No integrar Supabase, Groq ni Edge Functions** hasta que el usuario autorice explícitamente la fase cloud/IA. Mantener los contratos en `domain/repository/` (`AuthRepository`, `SyncRepository`, `ReceiptRepository`, `AssistantRepository`).
- **Nunca poner secretos ni API keys en el APK.** La IA se invocará únicamente mediante Edge Function con consentimiento explícito y datos agregados mínimos (D-09).
- **Si algún requisito del SDD es ambiguo o está marcado como "Pendiente"** (umbrales de notificación, perfil académico, política de eliminación de cuenta, identidad visual final, proveedor/cuotas de IA), **preguntar al equipo antes de asumir e implementar**.

---

## Convenciones técnicas del build

- **AGP 9 con Kotlin integrado:** no aplicar `org.jetbrains.kotlin.android` ni `kapt`. Todos los procesadores (Hilt, Room) usan **KSP**.
- Mantener la versión de Kotlin en `gradle/libs.versions.toml` compatible con la versión máxima de metadatos soportada por el compilador de Hilt.
- **Paquetes según D-11:** respetar `core/`, `data/`, `domain/`, `presentation/` y `worker/`.

---

## Verificación obligatoria antes de cerrar una tarea

Ejecutar y reportar resultados reales (nunca suponer que pasan):

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug
```
