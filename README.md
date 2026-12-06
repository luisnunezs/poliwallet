# PoliWallet

Aplicación Android **offline-first** de finanzas personales para estudiantes del Instituto Politécnico Nacional (IPN), con catálogo universitario inicial enfocado en **UPIICSA**.

El diseño completo de arquitectura, modelo de datos y flujos se encuentra en:
- [`docs/PoliWallet_Diseno_Software_v1.0.pdf`](docs/PoliWallet_Diseno_Software_v1.0.pdf) (SDD v1.0)
- [`docs/PoliWallet_Resumen_Diagramas_v1.0.png`](docs/PoliWallet_Resumen_Diagramas_v1.0.png) (Diagramas D-01 a D-11)

---

## Alcance actual (Fases 0 y 1)

Esta etapa implementa el núcleo local **sin servicios en la nube ni IA**:
- Persistencia local en **Room** (`financial_transactions`, `categories`, `payment_methods`, `budgets`, `receipts` [solo metadatos] y cola outbox `sync_operations`).
- Escritura atómica en una sola transacción Room por movimiento/presupuesto + operación `PENDING` en `sync_operations`.
- Precarga automática en primera ejecución de 7 categorías comunes y 4 métodos de pago.
- Preferencias locales con **DataStore**.
- Contratos en `domain/repository/` listos para futuras fases (`AuthRepository`, `SyncRepository`, `ReceiptRepository`, `AssistantRepository`) sin implementación de Supabase ni Groq todavía.
- Navegación inferior con los 5 destinos de D-04 (**Inicio**, **Movimientos**, **Presupuestos**, **Análisis**, **Más**) + pantallas funcionales completas de **Movimientos** y **Nuevo movimiento** con `ViewModel`, `StateFlow` y `SavedStateHandle`.

---

## Stack técnico

- **Kotlin** `2.4.21` + **AGP** `9.5.3` (Kotlin integrado) + **Gradle** `9.9.3` (Version Catalog en `gradle/libs.versions.toml`)
- **Jetpack Compose** (BOM `2026.12.00`) + **Material 3** + **Navigation Compose** `2.10.2` (rutas type-safe)
- **Hilt** `2.61` + **KSP** `2.3.15` (sin `kapt`)
- **Room** `2.8.5` (con exportación de esquemas en `app/schemas/`) + **DataStore Preferences** `1.3.0`
- **Coroutines / Flow / StateFlow** `1.11.0`
- `applicationId`: `com.poliwallet` · `minSdk`: `26` · `compileSdk`: `37.2` · `targetSdk`: `37`

---

## Estructura de paquetes (D-11)

```text
app/src/main/java/com/poliwallet/
├── core/
│   ├── common/          # Dispatchers, Clock, UuidIdGenerator
│   ├── database/        # Módulo Hilt de Room
│   ├── designsystem/    # Tema Material 3 (guinda IPN provisional)
│   ├── network/         # (Reservado para fase cloud)
│   ├── notifications/   # (Reservado para fase de alertas)
│   ├── security/        # (Reservado para fase Auth/seguridad)
│   └── util/            # Formateadores de moneda MXN y fechas
├── data/
│   ├── local/           # Room (PoliWalletDatabase, entities, DAOs, converters, seed) + DataStore
│   ├── mapper/          # Conversión Entity/Row ↔ Domain
│   ├── remote/          # (Vacío en fase 0/1)
│   ├── repository/      # OfflineFirstTransactionRepository, OfflineFirstBudgetRepository, etc.
│   └── sync/            # OutboxOperationFactory
├── domain/              # Kotlin puro (sin Android, Room ni Hilt-Android)
│   ├── calculation/     # BudgetPeriodResolver, BudgetCalculator, DateRange
│   ├── common/          # IdGenerator
│   ├── model/           # Entidades de dominio y enums (SyncStatus, Currency, etc.)
│   ├── repository/      # Interfaces (incluidos contratos futuros)
│   ├── usecase/         # CreateTransactionUseCase, GetTransactionsUseCase, CalculateBudgetUseCase, ...
│   └── validation/      # TransactionValidator, AmountParser
├── presentation/
│   ├── components/      # PlaceholderScreen, CatalogLabels
│   ├── feature/         # home, movements, budgets, analytics, profile, university
│   └── navigation/      # Routes, TopLevelDestination, PoliWalletNavHost
└── worker/              # (Vacío en fase 0/1; reservado para WorkManager)
```

---

## Requisitos previos

1. **Android SDK** con `platforms;android-37.2` (si la licencia está aceptada, Gradle lo descarga automáticamente).
2. **JDK 21** (o cualquier JRE para arrancar Gradle: el proyecto incluye `foojay-resolver-convention` para provisionar JDK 21 automáticamente si falta `javac`).
3. Archivo `local.properties` en la raíz (ignorado por Git) apuntando al SDK:
   ```properties
   sdk.dir=/ruta/a/tu/Android/Sdk
   ```

---

## Cómo compilar y ejecutar pruebas

```bash
# Compilar APK debug
./gradlew assembleDebug

# Instalar en dispositivo o emulador conectado
./gradlew installDebug

# Ejecutar pruebas unitarias (CP-01, CP-02, AmountParser, BudgetCalculator y pureza de capas)
./gradlew testDebugUnitTest

# Ejecutar análisis estático Android Lint
./gradlew lintDebug

# Compilar pruebas instrumentadas (Room + atomicidad de outbox)
./gradlew assembleDebugAndroidTest

# Ejecutar pruebas instrumentadas en emulador o dispositivo conectado
./gradlew connectedDebugAndroidTest
```

Los reportes de pruebas unitarias se generan en `app/build/reports/tests/testDebugUnitTest/index.html` y `app/build/test-results/testDebugUnitTest/`.
