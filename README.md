# Examen 2 – Flota, mantenimiento, despacho y recorridos

CE1103 – Algoritmos y Estructuras de Datos I · Implementación en **Java 17 + Maven + JUnit 5**.

## Autores

Marco Antonio Chavarría León

Nombre oficial del proyecto, grupo y profesor: [COMPLETAR si difieren del título].
El registro de prompts de IA va en `PROMPTS.md` (integrantes, herramienta y texto exacto de cada prompt): [COMPLETAR].

---

## 1. Requerimientos aprobados (texto literal)

**F1 — Flota por región**
- RF1-01: Registrar un camión en una sede por capacidad.
- RF1-02: Trasladar camión de una sede a otra.
- RF1-03: Consultar capacidad total de una sede o toda empresa.
- RN: Registrar tiempos.

**F2 — Reporte de mantenimiento**
- RF2-01: Listar los 3 mil camiones de menor a mayor
- RF2-02: por kilometraje mostrando el
- RF2-03: kilometraje.
- RNF2-01: Generar reporte completo en peor caso.

**F3 — Despacho de pedidos**
- RF3-01: Registrar pedido con prioridad 1 a 5 y hora límite.
- RF3-02: Cuando un camión esté libre asignar pedido de mayor prioridad, en caso de empate se sale el de hora límite más temprana.
- RNF3-01: Insertar en O(log n) amortizado.
- RNF3-02: Seleccionar y extraer en O(log n) en el peor caso.

**F4 — Planificación de recorridos**
- RF4-01: Validar toda la red y reportar error en caso de ciclo negativo.
- RF4-02: De ser válido buscar recorrido de menor costo neto del origen al destino respetando cada tramo.
- RF4-03: Mostrar ciudades en orden y costo total o indicar que no hay recorrido.
- RNF4-01: Completar validación, búsqueda y reconstrucción.

**Aclaraciones aprobadas**
- Los renglones RF2-01, RF2-02 y RF2-03 forman una sola frase: «Listar los 3 mil camiones de menor a mayor por kilometraje mostrando el kilometraje». Se conservan el texto y los IDs tal como aparecen en la hoja.
- El sentido de ordenamiento de F2 es **de menor a mayor** (confirmado).
- El Merge Sort trabaja sobre la cantidad de registros que reciba; las pruebas con los datos del CSV usan sus 8 camiones, y las de 3000 usan camiones generados.

**Restricciones**
- Estructuras de datos y algoritmos con código propio; se permiten arreglos y `String`.
- Prohibida cualquier colección de `java.util` (`ArrayList`, `LinkedList`, `HashMap`, `HashSet`, `TreeMap`, `TreeSet`, `PriorityQueue`, `Stack`, `ArrayDeque`, etc.).
- Prohibido `Arrays.sort`, `Collections.sort`, `List.sort` y `sorted()` de Streams.
- Prohibidas las bibliotecas que implementen grafos o calculen caminos más cortos.
- JUnit solo para las pruebas unitarias.

---

## 2. Estado de los requerimientos

| ID | Estado | Detalle |
|---|---|---|
| RF1-01 | Implementado | `ArbolFlota.registrarCamion`. «por capacidad» se interpretó como registrar el camión con su capacidad, que se acumula en la sede. |
| RF1-02 | Implementado | `ArbolFlota.trasladarCamion`. Trasladar a la misma sede no cambia nada (el texto no define ese caso). |
| RF1-03 | Implementado | `capacidadTotalSede` y `capacidadTotalEmpresa`. |
| RN (F1) | **Excluido** | «Registrar tiempos» no indica qué se mide ni dónde se reporta. Pendiente de aclaración. |
| RF2-01 | Implementado | `ReporteMantenimiento.ordenar`, ascendente (menor a mayor), con Merge Sort propio, sobre la cantidad de registros recibida. |
| RF2-02 | Implementado | Ordenamiento por kilometraje; estable con kilometrajes iguales. |
| RF2-03 | Implementado | `ReporteMantenimiento.lineas`, con formato `CRG-106 \| 58200 km` (el formato es una decisión de implementación). |
| RNF2-01 | Implementado | `ReporteMantenimiento.generar`. Complejidad O(n log n) en el peor caso, justificada en la documentación de `MergeSort`; no se fija un límite en segundos. |
| RF3-01 | Implementado | `Pedido.crear` y `ColaPrioridadPedidos.registrar`. |
| RF3-02 | Implementado | `ColaPrioridadPedidos.asignarMayorPrioridad`. Se asumió que 5 es la prioridad más alta; si dos pedidos empatan en prioridad y hora límite, el orden entre ellos no está definido. |
| RNF3-01 | Implementado | Heap binario sobre arreglo con duplicación de capacidad: inserción O(log n) amortizado (por diseño). |
| RNF3-02 | Implementado | Extracción con `bajar` sobre el heap: O(log n) en el peor caso (por diseño). |
| RF4-01 | Implementado | `PlanificadorRecorridos.validarRed` valida toda la red, no solo lo alcanzable desde un origen, y lanza `CicloNegativoException`. |
| RF4-02 | Implementado | `buscarRecorrido` con Bellman-Ford propio, respetando el sentido de cada tramo. |
| RF4-03 | Implementado | `Recorrido.mostrar`: ciudades en orden y costo total, o «No hay recorrido». |
| RNF4-01 | **Parcial** | Las tres operaciones escritas (validación, búsqueda y reconstrucción) están implementadas y verificadas con pruebas. La línea no fija una cota temporal: pendiente de aclaración. |

---

## 3. Compilar, ejecutar y probar (Maven)

Requisitos: JDK 17 o superior y Maven.

```bash
cd java
mvn compile                                      # compilar
mvn test                                         # pruebas (JUnit 5)
java -cp target/classes cr.ac.tec.examen2.Main   # ejecutar con los CSV de ../datos
```

`Main` acepta argumentos opcionales: `[carpetaDatos] [origen] [destino] [sede]`.
Valores por defecto: `../datos`, `Almacén Central`, `Puerto Sur`, `Almacén Central`.

```bash
java -cp target/classes cr.ac.tec.examen2.Main ../datos "Almacén Central" "Río Claro" "Valle Azul"
```

Si la consola no muestra bien las tildes al pasarlas como argumento (p. ej. en Windows), use los valores por defecto o ejecute con `-Dfile.encoding=UTF-8`. La salida del programa siempre se imprime en UTF-8.

Verificación de restricciones (desde la raíz del repositorio; es informativa):

```bash
./scripts/verificar-restricciones.sh
```

Las pruebas leen los CSV con rutas relativas `../datos/...`, por lo que `mvn test` debe ejecutarse desde `java/`. Según la plantilla, borre la carpeta del lenguaje que no use (`csharp/`).

---

## 4. Estructura de carpetas

```text
.
├── README.md
├── PROMPTS.md                         # registro de prompts de IA (completar)
├── datos/
│   ├── reposicion/                    # camiones.csv, pedidos.csv, tramos.csv, tramos_auditoria.csv
│   ├── version-a/                     # no usado por esta solución
│   └── version-b/                     # no usado por esta solución
├── scripts/verificar-restricciones.sh
└── java/
    ├── pom.xml
    └── src/
        ├── main/java/cr/ac/tec/examen2/
        │   ├── Main.java                         # punto de entrada: ejecuta F1 a F4 con los CSV
        │   ├── datos/CargadorCsv.java            # lectura de CSV (UTF-8) con validación de encabezado
        │   ├── flota/                            # F1
        │   │   ├── Camion.java                   #   placa, capacidad (t) y kilometraje
        │   │   ├── NodoFlota.java                #   nodo del árbol general (empresa→región→sede→camión)
        │   │   └── ArbolFlota.java               #   RF1-01, RF1-02, RF1-03
        │   ├── ordenamiento/                     # F2 (algoritmo)
        │   │   ├── Sentido.java                  #   ASCENDENTE / DESCENDENTE
        │   │   └── MergeSort.java                #   Merge Sort propio, estable, O(n log n)
        │   ├── mantenimiento/
        │   │   └── ReporteMantenimiento.java     # F2: RF2-01, RF2-02, RF2-03, RNF2-01
        │   ├── despacho/                         # F3
        │   │   ├── Pedido.java                   #   prioridad 1 a 5 y hora límite
        │   │   └── ColaPrioridadPedidos.java     #   heap binario sobre arreglo
        │   └── recorridos/                       # F4
        │       ├── GrafoDirigido.java            #   grafo dirigido y ponderado propio
        │       ├── PlanificadorRecorridos.java   #   Bellman-Ford: RF4-01, RF4-02
        │       ├── Recorrido.java                #   resultado y presentación (RF4-03)
        │       └── CicloNegativoException.java
        └── test/java/cr/ac/tec/examen2/
            ├── SmokeTest.java                    # de la plantilla
            ├── flota/ArbolFlotaTest.java
            ├── ordenamiento/MergeSortTest.java
            ├── mantenimiento/ReporteMantenimientoTest.java
            ├── despacho/ColaPrioridadPedidosTest.java
            └── recorridos/PlanificadorRecorridosTest.java
```

---

## 5. Diagramas

### 5.1 Flujo del programa

```mermaid
flowchart TD
    A([Inicio: Main]) --> B[Leer argumentos opcionales<br/>datos, origen, destino, sede]
    B --> C[F1: cargar camiones.csv<br/>en ArbolFlota]
    C --> D[Imprimir capacidad total<br/>de la empresa y de la sede]
    D --> E[F2: leer camiones y generar reporte<br/>ASCENDENTE con Merge Sort]
    E --> F[F3: cargar pedidos.csv en el heap]
    F --> G{¿Quedan pedidos?}
    G -- Sí --> H[Asignar el de mayor prioridad<br/>y menor hora límite] --> G
    G -- No --> I[F4: para tramos.csv y tramos_auditoria.csv]
    I --> J[Cargar grafo y validar la red]
    J --> K{¿Ciclo negativo?}
    K -- Sí --> L[Imprimir error de ciclo negativo]
    K -- No --> M[Bellman-Ford: buscar recorrido<br/>origen → destino]
    M --> N{¿Hay recorrido?}
    N -- Sí --> O[Mostrar ciudades en orden<br/>y costo total]
    N -- No --> P[Mostrar: No hay recorrido]
    L --> Q{¿Otro archivo de tramos?}
    O --> Q
    P --> Q
    Q -- Sí --> J
    Q -- No --> R([Fin])
    C -.->|dato inválido o archivo ausente| S[Mensaje de error y salida con código 1]
```

### 5.2 Componentes

```mermaid
flowchart LR
    subgraph Datos
        CSV[(CSV de datos/reposicion)]
        CC[datos.CargadorCsv]
    end
    subgraph F1[Flota]
        AF[flota.ArbolFlota]
        NF[flota.NodoFlota]
        CA[flota.Camion]
    end
    subgraph F2[Mantenimiento]
        RM[mantenimiento.ReporteMantenimiento]
        MS[ordenamiento.MergeSort]
        SE[ordenamiento.Sentido]
    end
    subgraph F3[Despacho]
        CP[despacho.ColaPrioridadPedidos]
        PE[despacho.Pedido]
    end
    subgraph F4[Recorridos]
        PR[recorridos.PlanificadorRecorridos]
        GD[recorridos.GrafoDirigido]
        RE[recorridos.Recorrido]
        CN[recorridos.CicloNegativoException]
    end
    MAIN[Main]

    MAIN --> AF
    MAIN --> RM
    MAIN --> CP
    MAIN --> PR
    CC --> CSV
    AF --> CC
    AF --> NF
    AF --> CA
    RM --> CC
    RM --> MS
    RM --> CA
    MS --> SE
    MS --> CA
    CP --> CC
    CP --> PE
    GD --> CC
    PR --> GD
    PR --> RE
    PR --> CN
```

### 5.3 Grafo dirigido de `tramos.csv`

Los costos están en la etiqueta de cada arista. La arista punteada roja solo existe en `tramos_auditoria.csv`: cierra el ciclo Río Claro → Cerro Alto → Bahía Norte → Río Claro, de costo −5 + 30 − 35 = −10 (ciclo negativo).

```mermaid
flowchart LR
    AC((Almacén Central))
    VA((Valle Azul))
    LP((Las Palmas))
    CA((Cerro Alto))
    BN((Bahía Norte))
    RC((Río Claro))
    PS((Puerto Sur))

    AC -->|40| VA
    AC -->|25| LP
    VA -->|35| CA
    VA -->|-10| BN
    LP -->|50| CA
    LP -->|45| RC
    CA -->|30| BN
    CA -->|60| RC
    CA -->|-15| AC
    BN -->|-35| RC
    BN -->|55| PS
    RC -->|20| PS
    RC -->|50| AC
    PS -->|-20| LP
    PS -->|70| AC
    RC -.->|-5 solo en auditoría| CA

    linkStyle 15 stroke:#d00,stroke-width:2px,color:#d00
```

Menores costos desde Almacén Central en `tramos.csv` (calculados con Bellman-Ford y comprobados en las pruebas): Río Claro −5, Las Palmas −5, Puerto Sur 15, Bahía Norte 30, Valle Azul 40, Cerro Alto 45.

---

## 6. Pruebas

Cada RF de F1, F2, F3 y F4 tiene al menos una prueba de **valor exacto**, una de **caso límite** y una de **entrada inválida**. Los RNF se verifican de forma funcional: no se miden tiempos, y las cotas de complejidad se sustentan por el diseño.

| Clase de prueba | Pruebas | Cubre |
|---|---|---|
| `flota/ArbolFlotaTest` | 11 | RF1-01, RF1-02, RF1-03 |
| `ordenamiento/MergeSortTest` | 5 | Merge Sort: ambos sentidos, estabilidad, vacío, 3000 elementos, entradas inválidas |
| `mantenimiento/ReporteMantenimientoTest` | 10 | RF2-01, RF2-02, RF2-03, RNF2-01 |
| `despacho/ColaPrioridadPedidosTest` | 7 | RF3-01, RF3-02, RNF3-01, RNF3-02 (2000 pedidos) |
| `recorridos/PlanificadorRecorridosTest` | 12 | RF4-01, RF4-02, RF4-03, RNF4-01 |
| **Total** | **45** | |

### Resultados de ejecución verificados

El entorno de desarrollo no tenía Maven, JUnit ni `javac` suelto, y no tenía acceso a red. La verificación se hizo así:

- Se compiló el código principal y las pruebas con el módulo `jdk.compiler` de OpenJDK 21 usando `-source 17 -target 17`: sin errores.
- Las **45 pruebas** de la tabla anterior se ejecutaron con un reemplazo mínimo de la API de JUnit escrito solo para esa verificación (no forma parte de la entrega): **45 correctas, 0 fallidas**.
- `Main` se ejecutó con los CSV de `datos/reposicion/` y produjo la salida esperada (capacidad total 81 t; reporte de camiones de menor a mayor; orden de despacho P03, P02, P05, P06, P01, P04; red válida con recorrido de costo 15 para `tramos.csv` y error de ciclo negativo para `tramos_auditoria.csv`).
- `scripts/verificar-restricciones.sh`: 0 coincidencias.

**No verificado:** `mvn test` con JUnit 5 real, `SmokeTest.java` de la plantilla y el flujo de CI de GitHub. Ejecute `mvn test` desde `java/` para confirmar estos resultados con las herramientas oficiales: [COMPLETAR con el resultado].

# Registro de prompts

## 1. Implementación — Claude

```text
Implementá los siguientes requerimientos en Java 17 con Maven y JUnit 5, usando los cuatro CSV adjuntos. Entregá los archivos completos y sus rutas para incorporarlos en java/src/main/java y java/src/test/java, bajo el paquete cr.ac.tec.examen2 o sus subpaquetes.

Los requerimientos están cerrados. No sugirás mejoras ni cambios, no modifiqués su texto ni sus IDs y no agregués funcionalidades. Si encontrás una contradicción o un dato insuficiente, indicá el ID y avanzá con los bloques que sí se pueden implementar.

Implementá las estructuras de datos y algoritmos con código propio. Se permite usar arreglos y String. Se prohíbe cualquier colección de java.util, incluidas ArrayList, LinkedList, HashMap, HashSet, TreeMap, TreeSet, PriorityQueue, Stack y ArrayDeque. No usés Arrays.sort, Collections.sort, List.sort ni sorted() de Streams. No usés bibliotecas que implementen grafos o calculen caminos más cortos. Para las pruebas unitarias se permite JUnit.

F1 — Flota por región. Usá un árbol general propio para representar la jerarquía empresa → regiones → sedes → camiones. RF1-01: Registrar un camión en una sede por capacidad. RF1-02: Trasladar camión de una sede a otra. RF1-03: Consultar capacidad total de una sede o toda empresa. RN: Registrar tiempos.

F2 — Reporte de mantenimiento. Usá Merge Sort propio para ordenar por kilometraje, con O(n log n) en el peor caso. RF2-01: Listar los 3 mil camiones de menor a mayor. RF2-02: por kilometraje mostrando el. RF2-03: kilometraje. RNF2-01: Generar reporte completo en peor caso. La nota de diseño dice «descendente» y la línea RF2-01 dice «de menor a mayor». Señalá la contradicción y dejá pendiente el sentido del ordenamiento hasta que te confirme cuál quedó aprobado.

F3 — Despacho de pedidos. Usá una cola de prioridad propia con un heap binario sobre un arreglo. RF3-01: Registrar pedido con prioridad 1 a 5 y hora límite. RF3-02: Cuando un camión esté libre asignar pedido de mayor prioridad, en caso de empate se sale el de hora límite más temprana. RNF3-01: Insertar en O(log n) amortizado. RNF3-02: Seleccionar y extraer en O(log n) en el peor caso.

F4 — Planificación de recorridos. Usá un grafo dirigido y ponderado de implementación propia y el algoritmo Bellman-Ford. RF4-01: Validar toda la red y reportar error en caso de ciclo negativo. RF4-02: De ser válido buscar recorrido de menor costo neto del origen al destino respetando cada tramo. RF4-03: Mostrar ciudades en orden y costo total o indicar que no hay recorrido. RNF4-01: Completar validación, búsqueda y reconstrucción.

Trabajá con TDD. Para cada bloque, presentá primero las pruebas JUnit y después el código necesario para que pasen. Para cada RF incluí una prueba de valor exacto esperado, una de caso límite y una de entrada inválida. Si falta alguna, indicá el ID y el caso pendiente. Dejá un punto de entrada para ejecutar el programa con los CSV e indicá los comandos para compilar, ejecutar el programa y correr las pruebas. Reportá resultados de ejecución únicamente si pudiste verificarlos.
```
```text
F1 — Flota por región
RF1-01: Registrar un camión en una sede por capacidad.
RF1-02: Trasladar camión de una sede a otra.
RF1-03: Consultar capacidad total de una sede o toda empresa.
RN: Registrar tiempos.

F2 — Reporte de mantenimiento
RF2-01: Listar los 3 mil camiones de menor a mayor
RF2-02: por kilometraje mostrando el
RF2-03: kilometraje.
RNF2-01: Generar reporte completo en peor caso.

F3 — Despacho de pedidos
RF3-01: Registrar pedido con prioridad 1 a 5 y hora límite.
RF3-02: Cuando un camión esté libre asignar pedido de mayor prioridad, en caso de empate se sale el de hora límite más temprana.
RNF3-01: Insertar en O(log n) amortizado.
RNF3-02: Seleccionar y extraer en O(log n) en el peor caso.

F4 — Planificación de recorridos
RF4-01: Validar toda la red y reportar error en caso de ciclo negativo.
RF4-02: De ser válido buscar recorrido de menor costo neto del origen al destino respetando cada tramo.
RF4-03: Mostrar ciudades en orden y costo total o indicar que no hay recorrido.
RNF4-01: Completar validación, búsqueda y reconstrucción. Aclaración sobre la transcripción. Leé juntos los renglones RF2-01, RF2-02 y RF2-03. Forman la frase «Listar los 3 mil camiones de menor a mayor por kilometraje mostrando el kilometraje». Conservá el texto y los IDs tal como aparecen en la hoja.

Para F2, prepará Merge Sort sobre la cantidad de registros que reciba y usá los 8 camiones del CSV adjunto para las pruebas con esos datos. Conservá los 3 mil camiones como el tamaño mencionado en el requerimiento. Dejá pendiente el sentido definitivo del ordenamiento hasta que confirme la contradicción entre el RF y la nota de diseño. Para RNF2-01, explicá la complejidad O(n log n) de Merge Sort en el peor caso según la nota de diseño, sin añadir un límite en segundos.

En F1, dejá pendiente únicamente «Registrar tiempos», porque falta indicar qué se mide y dónde se reporta. Continuá con los RF de flota.

Para RNF4-01, verificá con pruebas las tres operaciones que sí están escritas: validación, búsqueda y reconstrucción. Si esa línea no fija una cota temporal, registralo como pendiente de aclaración y continuá con los RF de recorridos.

Mantené los requerimientos aprobados y las restricciones del primer mensaje. Indicá qué quedó implementado, qué quedó probado y qué sigue pendiente.Generá el README.md final con el código y las pruebas resultantes de esta conversación. Incluí el nombre del proyecto y los autores, la lista literal de requerimientos aprobados, las instrucciones para compilar, ejecutar con los CSV y correr las pruebas con Maven, y la jerarquía de carpetas con la función de cada módulo.

Indicá por ID qué requerimientos quedaron implementados y cuáles quedaron parciales o excluidos, con el motivo. Incluí tres diagramas Mermaid: flujo del programa, componentes y grafo dirigido con los costos de los tramos según el CSV. Dejá un marcador para cualquier dato de autor que falte y reportá resultados de pruebas únicamente si pudiste ejecutarlas.
```
