# Object Pool – Reserva de conexiones (Sabor del Huerto)

## Problema y caso de uso
En **Sabor del Huerto** (distribución de frutas y verduras) varias pantallas y procesos consultan la base de datos al mismo tiempo (reportes de ventas, inventario, pedidos). Abrir una conexión nueva en cada consulta es **costoso** (en el ejemplo se simula con 300 ms) y, sin control, podrían abrirse tantas conexiones que se saturaría la base de datos.

**Caso de uso:** *Generar reportes usando conexiones a la base de datos tomadas de una reserva.* El servicio adquiere una conexión, ejecuta la consulta y la devuelve para que otro consumidor la reutilice.

## Patrón aplicado: Object Pool (Reserva de objetos)
| Rol | Clase |
|---|---|
| Reserva (pool) | `ReservaConexiones` |
| Recurso reutilizable | `ConexionBD` |
| Consumidor (cliente) | `ServicioReportes` (y `Main` en la demostración) |
| Error de agotamiento | `ReservaAgotadaException` |

Cómo cumple cada criterio:
- **Adquisición y devolución con capacidad máxima:** `adquirir()` y `devolver(conexion)`. La capacidad se define al crear la reserva y nunca se excede (un `Semaphore` justo cuenta los lugares disponibles).
- **Sin entregar el mismo recurso a dos consumidores:** una conexión pasa de la lista de `libres` al conjunto `enUso` y solo regresa a `libres` al devolverla; el acceso a esas estructuras está sincronizado. Además, `ConexionBD` detecta cualquier uso simultáneo y lanza un error (en la demostración hay 0 conflictos).
- **Reutilización:** las conexiones se crean bajo demanda (hasta la capacidad) y después se reciclan; al devolver una, el siguiente consumidor recibe esa misma.
- **Devolución inválida:** devolver una conexión que no está en uso (por ejemplo, dos veces) lanza `IllegalStateException`.

## Política de agotamiento
Cuando **todas las conexiones están en uso**:
1. El consumidor **espera** hasta `esperaMaximaMs` (en la demostración, 500 ms en las pruebas manuales y 5000 ms en la prueba concurrente) a que otro consumidor devuelva una conexión.
2. Si una se libera en ese tiempo, se le entrega.
3. Si pasa el tiempo sin conexiones libres, se lanza `ReservaAgotadaException` con un mensaje claro: *"Reserva agotada: las 2 conexiones están en uso (se esperó 500 ms)"*. **No** se crean conexiones extra ni se entrega una ya ocupada.

Quien llama debe manejar la excepción (reintentar, avisar al usuario, etc.). Para no agotar la reserva, el consumidor debe devolver siempre la conexión en un bloque `finally`, como hace `ServicioReportes`.

## Estructura de carpetas
```
.
├── README.md
├── .gitignore
├── src/huerto/
│   ├── Main.java                              # demostración
│   ├── aplicacion/ServicioReportes.java       # consumidor
│   ├── recursos/ConexionBD.java               # recurso reutilizable
│   └── reserva/
│       ├── ReservaConexiones.java             # pool
│       └── ReservaAgotadaException.java
└── docs/
    ├── flujo_agentico.md
    ├── infografia_patron.png
    └── uml/
        ├── diagrama_clases.svg
        └── diagrama_secuencia.svg
```

## Requisitos
- JDK 17 o superior (probado con JDK 21).
- Git para clonar el repositorio.

## Instrucciones para ejecutar
Desde la raíz del repositorio:

**Linux / macOS**
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out huerto.Main
```

**Windows (PowerShell)**
```powershell
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out huerto.Main
```

### Salida esperada (el orden de los consumidores concurrentes puede variar)
```
Reserva creada: capacidad 2, espera máxima 500 ms

=== 1. Adquisición ===
  [creando conexión #1 – operación costosa...]
Consumidor A obtuvo la conexión #1
  [creando conexión #2 – operación costosa...]
Consumidor B obtuvo la conexión #2
Estado -> en uso: 2, disponibles: 0, capacidad: 2

=== 2. Política de agotamiento ===
Consumidor C pide una conexión (no hay libres, espera 500 ms)...
Rechazado: Reserva agotada: las 2 conexiones están en uso (se esperó 500 ms)

=== 3. Devolución y reutilización ===
Consumidor A devolvió la conexión #1
Consumidor C obtuvo la conexión #1 (veces usada: 2, ¿reutilizada?: sí)
Conexiones creadas en total: 2
Estado -> en uso: 2, disponibles: 0, capacidad: 2

=== 4. Devolución inválida ===
Rechazado: La conexión no está en uso o no pertenece a esta reserva
Estado -> en uso: 0, disponibles: 2, capacidad: 2

=== 5. Consumidores concurrentes (5 reportes, 2 conexiones) ===
  [creando conexión #1 – operación costosa...]
  [creando conexión #2 – operación costosa...]
Consumidor-1: Conexión #1 ejecutó: reporte "Ventas 1"
Consumidor-2: Conexión #2 ejecutó: reporte "Ventas 2"
...
Reportes generados: 5 | conflictos de exclusividad: 0 | conexiones creadas: 2 (capacidad 2)
```
