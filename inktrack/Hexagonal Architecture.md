# Arquitectura Hexagonal en InkTrack

## ¿Qué es la Arquitectura Hexagonal?

La **Arquitectura Hexagonal** (también llamada **Ports & Adapters**) fue creada por Alistair Cockburn. Su idea central es simple:

> **Tu lógica de negocio no debería saber ni preocuparse de dónde vienen los datos ni hacia dónde van.**

Imagina tu aplicación como un hexágono. En el centro vive tu lógica de negocio pura. Los bordes del hexágono son **puertos** (interfaces), y fuera del hexágono están los **adaptadores** (implementaciones concretas) que conectan tu app al mundo exterior: bases de datos, interfaces de usuario, APIs externas, etc.

```
                    ┌──────────────────────────┐
                    │      MUNDO EXTERIOR       │
                    │  (Vaadin UI, REST APIs)   │
                    └──────────┬───────────────┘
                               │
                    ┌──────────▼───────────────┐
                    │   ADAPTADORES DE ENTRADA  │
                    │   (Views / Controllers)   │
                    │   "adapter.in"             │
                    └──────────┬───────────────┘
                               │ usa
                    ┌──────────▼───────────────┐
                    │     PUERTOS DE ENTRADA     │
                    │  (Interfaces / Services)   │
                    │     "port.in"              │
                    └──────────┬───────────────┘
                               │ implementa
                    ┌──────────▼───────────────┐
                    │   ══════════════════════   │
                    │   ║  DOMINIO (NÚCLEO)  ║   │
                    │   ║  Models + Services ║   │
                    │   ║  Reglas de negocio ║   │
                    │   ══════════════════════   │
                    └──────────┬───────────────┘
                               │ usa
                    ┌──────────▼───────────────┐
                    │    PUERTOS DE SALIDA       │
                    │    (Interfaces)             │
                    │    "port.out"               │
                    └──────────┬───────────────┘
                               │ implementa
                    ┌──────────▼───────────────┐
                    │   ADAPTADORES DE SALIDA   │
                    │   (Repositories / APIs)    │
                    │   "adapter.out"            │
                    └──────────┬───────────────┘
                               │
                    ┌──────────▼───────────────┐
                    │      MUNDO EXTERIOR       │
                    │   (H2 DB, MySQL, APIs)    │
                    └──────────────────────────┘
```

---

## ¿Por qué usar Arquitectura Hexagonal?

| Problema sin hexagonal | Solución con hexagonal |
|---|---|
| Tu UI tiene SQL directo → si cambias la DB, reescribes la UI | La UI solo habla con servicios, nunca con la DB directamente |
| Tus reglas de negocio están esparcidas entre controllers y repositories | Las reglas viven en el dominio, un solo lugar |
| Para testear necesitas levantar toda la app | Puedes testear el dominio sin base de datos ni UI |
| Cambiar de H2 a MySQL requiere tocar muchos archivos | Solo cambias el adaptador de salida (repository) |
| Agregar una API REST además de la UI web requiere duplicar lógica | Añades un nuevo adaptador de entrada que usa los mismos servicios |

---

## ¿Cómo se ve en InkTrack?

Tu proyecto ya sigue esta estructura. Veamos cómo se mapea cada carpeta:

```
src/main/java/com/adso/inktrack/
├── domain/                          ← 🟢 NÚCLEO (lo más importante)
│   ├── model/                       ← Entidades JPA (Client, Producto, Venta...)
│   │   ├── AbstractEntity.java      ← Base con @Id, @Version
│   │   ├── Client.java              ← Entidad cliente
│   │   ├── Producto.java            ← Entidad producto
│   │   ├── Venta.java               ← Entidad venta
│   │   ├── Gasto.java               ← Entidad gasto
│   │   ├── Proveedor.java           ← Entidad proveedor
│   │   ├── Entrega.java             ← Entidad entrega
│   │   ├── MetodoPago.java          ← Enum de métodos de pago
│   │   └── ... (Pedido, etc.)
│   └── service/                     ← Lógica de dominio pura
│       ├── GestionFinanciera.java
│       └── GestionProveedores.java
│
├── application/                     ← 🟡 CAPA DE APLICACIÓN
│   ├── port/
│   │   ├── in/                      ← Puertos de entrada (interfaces que el exterior llama)
│   │   └── out/                     ← Puertos de salida (interfaces hacia la infra)
│   └── service/                     ← Servicios de aplicación (orquestan el dominio)
│       ├── ClientService.java
│       ├── ProductoService.java
│       ├── VentaService.java
│       ├── GastoService.java
│       ├── ProveedorService.java
│       └── EntregaService.java
│
├── infrastructure/                  ← 🔵 CAPA DE INFRAESTRUCTURA
│   ├── adapter/
│   │   ├── in/                      ← Adaptadores de ENTRADA (Vaadin Views)
│   │   │   ├── MainLayout.java
│   │   │   ├── dashboard/
│   │   │   │   └── DashboardView.java
│   │   │   ├── clientes/
│   │   │   │   ├── ClientesView.java
│   │   │   │   └── ClientForm.java
│   │   │   ├── inventario/
│   │   │   │   ├── InventarioView.java
│   │   │   │   └── ProductoForm.java
│   │   │   ├── ingresosgastos/
│   │   │   │   ├── IngresosGastosView.java
│   │   │   │   ├── VentaForm.java
│   │   │   │   └── GastoForm.java
│   │   │   ├── proveedores/
│   │   │   │   ├── ProveedoresView.java
│   │   │   │   ├── ProveedorForm.java
│   │   │   │   └── EntregaForm.java
│   │   │   └── reportes/
│   │   │       └── ReportesView.java
│   │   └── out/                     ← Adaptadores de SALIDA (Spring Data JPA Repos)
│   │       ├── ClientRepository.java
│   │       ├── ProductoRepository.java
│   │       ├── VentaRepository.java
│   │       ├── GastoRepository.java
│   │       ├── ProveedorRepository.java
│   │       └── EntregaRepository.java
│   └── config/                      ← Configuración de Spring
└── Application.java                 ← Punto de entrada (@SpringBootApplication)
```

---

## Las 3 Capas Explicadas con Ejemplo Real

Tomemos el flujo de **"Registrar una Venta"** como ejemplo:

### 1. 🟢 Dominio (`domain/`)

**¿Qué es?** El corazón de tu app. Define QUÉ es tu negocio.

```java
// domain/model/Venta.java — Define qué ES una venta
@Entity
public class Venta extends AbstractEntity {
    private Producto producto;      // ← qué se vendió
    private Integer cantidad;       // ← cuánto
    private BigDecimal total;       // ← por cuánto
    private Client cliente;         // ← a quién
    private MetodoPago metodoPago;  // ← cómo pagó
}
```

**Regla clave**: El dominio **NO sabe** que existe Vaadin, ni Spring Data, ni H2. Solo sabe de clientes, productos y ventas.

### 2. 🟡 Aplicación (`application/`)

**¿Qué es?** Los **casos de uso** de tu app. Define QUÉ PUEDE HACER el usuario.

```java
// application/service/VentaService.java — Define las ACCIONES posibles
@Service
public class VentaService {
    @Transactional
    public Venta update(Venta entity) {
        // REGLA DE NEGOCIO: No vender si no hay stock
        if (producto.getStock() < entity.getCantidad()) {
            throw new RuntimeException("No hay suficiente stock");
        }
        // REGLA DE NEGOCIO: Descontar stock
        producto.setStock(producto.getStock() - entity.getCantidad());

        // REGLA DE NEGOCIO: Si es fiado, aumentar deuda del cliente
        if (entity.getMetodoPago() == MetodoPago.FIADO) {
            client.setDeuda(client.getDeuda().add(entity.getTotal()));
        }
        return repository.save(entity);
    }
}
```

**Regla clave**: El servicio orquesta la lógica pero **NO sabe** cómo se muestra en pantalla ni cómo se guarda en la DB (solo llama a `repository.save()`).

### 3. 🔵 Infraestructura (`infrastructure/`)

**¿Qué es?** Los detalles técnicos: CÓMO se muestra y CÓMO se guarda.

```java
// infrastructure/adapter/in — CÓMO el usuario interactúa (Vaadin UI)
public class IngresosGastosView extends Composite<VerticalLayout> {
    // Llama a ventaService.update() cuando el usuario hace clic en "Guardar"
}

// infrastructure/adapter/out — CÓMO se persisten los datos (Spring Data JPA)
public interface VentaRepository extends JpaRepository<Venta, Long> {
    // Spring genera automáticamente la implementación SQL
}
```

**Regla clave**: Los adaptadores son **reemplazables**. Puedes cambiar Vaadin por React, o H2 por PostgreSQL, sin tocar la lógica de negocio.

---

## El Flujo Completo: Registrar una Venta

```
USUARIO                     INFRAESTRUCTURA              APLICACIÓN              DOMINIO
  │                              │                           │                      │
  │  Click "Guardar Venta"       │                           │                      │
  │─────────────────────────────>│                           │                      │
  │                              │                           │                      │
  │                    IngresosGastosView                     │                      │
  │                    (adapter.in)                           │                      │
  │                              │                           │                      │
  │                              │  ventaService.update()    │                      │
  │                              │──────────────────────────>│                      │
  │                              │                           │                      │
  │                              │                   VentaService                    │
  │                              │                   (application)                   │
  │                              │                           │                      │
  │                              │                           │  entity.getCantidad() │
  │                              │                           │─────────────────────>│
  │                              │                           │                      │
  │                              │                           │  Valida stock,       │
  │                              │                           │  calcula deuda       │
  │                              │                           │<─────────────────────│
  │                              │                           │                      │
  │                              │                           │  repository.save()   │
  │                              │  VentaRepository          │                      │
  │                              │  (adapter.out)            │                      │
  │                              │<──────────────────────────│                      │
  │                              │                           │                      │
  │                              │  INSERT INTO venta...     │                      │
  │                              │  (H2 Database)            │                      │
  │                              │                           │                      │
  │  Notificación "Éxito"       │                           │                      │
  │<─────────────────────────────│                           │                      │
```

---

## Los "Puertos" en InkTrack

Los puertos son las **interfaces** que definen cómo el exterior se comunica con tu dominio. En tu proyecto:

### Puertos de Entrada (`application/port/in/`)
- **Propósito**: Definen qué operaciones puede pedir el mundo exterior
- **Ejemplo real**: "Quiero poder registrar una venta", "Quiero ver todos los clientes"
- **Quién los implementa**: Los servicios de aplicación (`VentaService`, `ClientService`, etc.)
- **Quién los llama**: Los adaptadores de entrada (Vaadin Views)

### Puertos de Salida (`application/port/out/`)
- **Propósito**: Definen qué necesita el dominio del mundo exterior
- **Ejemplo real**: "Necesito guardar una venta", "Necesito buscar un producto por ID"
- **Quién los implementa**: Los adaptadores de salida (`VentaRepository`, `ProductoRepository`)
- **Quién los llama**: Los servicios de aplicación

> **Nota**: Actualmente tus `port/in` y `port/out` están vacíos (solo tienen `package-info.java`). Tus servicios dependen directamente de los repositories concretos. Esto funciona pero podrías extraer interfaces para mayor desacoplamiento en el futuro.

---

## Analogía: InkTrack como un Restaurante

| Concepto | Restaurante | InkTrack |
|---|---|---|
| **Dominio** | Las recetas y técnicas de cocina | `Client`, `Venta`, `Producto` y sus reglas |
| **Servicio de Aplicación** | El chef que sigue las recetas | `VentaService`, `ClientService` |
| **Puerto de Entrada** | El menú (lo que puedes pedir) | Interfaces en `port/in` |
| **Puerto de Salida** | La lista de proveedores necesarios | Interfaces en `port/out` |
| **Adaptador de Entrada** | El mesero que toma tu orden | Vaadin Views (`DashboardView`, etc.) |
| **Adaptador de Salida** | El proveedor que trae los ingredientes | Spring Data Repositories |
| **Base de Datos** | La bodega de ingredientes | H2 Database |

Si cambias de mesero (Vaadin → REST API), las recetas siguen igual.
Si cambias de proveedor (H2 → PostgreSQL), las recetas siguen igual.

---

## ¿Por qué el Hexágono?

El nombre "hexagonal" viene de la forma visual, pero lo importante es que **cada lado del hexágono es un puerto diferente**:

```
                         Vaadin UI
                            │
                    ┌───────┴───────┐
         REST API──│               │──Correo/Email
                   │   InkTrack    │
      Mobile App──│    DOMINIO    │──Base de Datos
                   │               │
                    └───────┬───────┘
                            │
                     Reportes PDF
```

Cada lado puede tener **múltiples adaptadores**. Hoy usas Vaadin como UI y H2 como DB. Mañana podrías agregar una API REST (nuevo adaptador de entrada) o migrar a MySQL (nuevo adaptador de salida), **sin tocar tu dominio**.

---

## Beneficios Concretos para InkTrack

### 1. Cambiar la Base de Datos
Hoy usas H2 (en memoria). Si mañana quieres MySQL:
- Solo necesitas cambiar `application.properties` y agregar la dependencia en `pom.xml`
- Tus servicios, modelos y vistas **no cambian nada**

### 2. Agregar una API REST
Si quieres una app móvil que consuma datos de InkTrack:
- Creas un nuevo paquete `infrastructure/adapter/in/api/`
- Agregas `@RestController` que llame a los mismos servicios
- La UI de Vaadin y la API REST coexisten sin conflictos

### 3. Testear sin Base de Datos
Puedes crear tests unitarios para `VentaService` usando mocks:
```java
@Test
void noDebeVenderSinStock() {
    // Mock del repository — no necesitas H2 real
    Producto producto = new Producto();
    producto.setStock(0);
    // Verifica que lanza excepción al intentar vender
}
```

### 4. Entender el Código Rápidamente
- ¿Quieres entender qué ES un Cliente? → `domain/model/Client.java`
- ¿Quieres saber qué PUEDE HACER con clientes? → `application/service/ClientService.java`
- ¿Quieres ver CÓMO se muestra? → `infrastructure/adapter/in/clientes/ClientesView.java`
- ¿Quieres saber CÓMO se guarda? → `infrastructure/adapter/out/ClientRepository.java`

---

## Regla de Dependencia (La Regla de Oro)

```
    Infraestructura  →  Aplicación  →  Dominio
    (puede conocer)     (puede conocer)  (NO conoce a nadie)
```

- ✅ `ClientesView` puede importar `ClientService` y `Client`
- ✅ `ClientService` puede importar `Client` y `ClientRepository`
- ❌ `Client` NO debe importar `ClientService` ni `ClientesView`
- ❌ `ClientService` NO debe importar `ClientesView`

**Las dependencias siempre apuntan hacia adentro, nunca hacia afuera.**

---

## Resumen Visual

```
┌─────────────────────────────────────────────────────────┐
│                    INFRAESTRUCTURA                       │
│                                                         │
│  ┌─────────────┐                     ┌───────────────┐  │
│  │ DashboardView│                    │ClientRepository│  │
│  │ ClientesView │   Adaptadores      │VentaRepository │  │
│  │ InventarioV. │   de Entrada       │GastoRepository │  │
│  │ IngresosG.V. │        │           │ProductoRepo.   │  │
│  │ ProveedoresV.│        │           │ProveedorRepo.  │  │
│  │ ReportesView │        │           │EntregaRepo.    │  │
│  └──────┬───────┘        │           └───────┬────────┘  │
│         │                │                   │           │
│  ┌──────┼────────────────┼───────────────────┼────────┐  │
│  │      │          APLICACIÓN                │        │  │
│  │      │                                    │        │  │
│  │      ▼                                    ▼        │  │
│  │  ClientService    VentaService    ProductoService   │  │
│  │  GastoService     EntregaService  ProveedorService  │  │
│  │                                                    │  │
│  │  ┌──────────────────────────────────────────────┐  │  │
│  │  │                 DOMINIO                      │  │  │
│  │  │                                              │  │  │
│  │  │  Client  Venta  Producto  Gasto              │  │  │
│  │  │  Proveedor  Entrega  MetodoPago              │  │  │
│  │  │  AbstractEntity                              │  │  │
│  │  │                                              │  │  │
│  │  │  GestionFinanciera  GestionProveedores       │  │  │
│  │  └──────────────────────────────────────────────┘  │  │
│  └────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

---

## Próximos Pasos para Mejorar la Arquitectura

1. **Definir interfaces en `port/in`** — Crear interfaces como `ClientUseCase` que `ClientService` implemente. Esto hará que las Views dependan de la interfaz, no de la implementación concreta.

2. **Definir interfaces en `port/out`** — Crear interfaces como `ClientPersistencePort` que `ClientRepository` implemente. Así el servicio no depende directamente de Spring Data.

3. **Separar modelos de dominio de entidades JPA** — Tus modelos son al mismo tiempo entidades JPA (`@Entity`) y objetos de dominio. Para mayor pureza, podrías tener objetos de dominio simples (POJOs) y mapearlos a entidades JPA solo en la capa de infraestructura.

> **Nota pragmática**: Los pasos 1-3 son mejoras opcionales. Para un proyecto del tamaño de InkTrack, la estructura actual ya da buena separación. Implementar todo puede ser sobreingeniería.
