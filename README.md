# CE1103-Reposicion-II-2026
Solución del examen de reposición de Algoritmos y Estructuras de Datos I (CE1103), II semestre de 2026. Aplicación en Java 17 para gestionar flotas, despachar pedidos y calcular recorridos de costo mínimo, con pruebas JUnit.
primer promp Implementá los siguientes requerimientos en Java 17 con Maven y JUnit 5, usando los cuatro CSV adjuntos. Entregá los archivos completos y sus rutas para incorporarlos en java/src/main/java y java/src/test/java, bajo el paquete cr.ac.tec.examen2 o sus subpaquetes.

Los requerimientos están cerrados. No sugirás mejoras ni cambios, no modifiqués su texto ni sus IDs y no agregués funcionalidades. Si encontrás una contradicción o un dato insuficiente, indicá el ID y avanzá con los bloques que sí se pueden implementar.

Implementá las estructuras de datos y algoritmos con código propio. Se permite usar arreglos y String. Se prohíbe cualquier colección de java.util, incluidas ArrayList, LinkedList, HashMap, HashSet, TreeMap, TreeSet, PriorityQueue, Stack y ArrayDeque. No usés Arrays.sort, Collections.sort, List.sort ni sorted() de Streams. No usés bibliotecas que implementen grafos o calculen caminos más cortos. Para las pruebas unitarias se permite JUnit.

F1 — Flota por región. Usá un árbol general propio para representar la jerarquía empresa → regiones → sedes → camiones. RF1-01: Registrar un camión en una sede por capacidad. RF1-02: Trasladar camión de una sede a otra. RF1-03: Consultar capacidad total de una sede o toda empresa. RN: Registrar tiempos.

F2 — Reporte de mantenimiento. Usá Merge Sort propio para ordenar por kilometraje, con O(n log n) en el peor caso. RF2-01: Listar los 3 mil camiones de menor a mayor. RF2-02: por kilometraje mostrando el. RF2-03: kilometraje. RNF2-01: Generar reporte completo en peor caso. La nota de diseño dice «descendente» y la línea RF2-01 dice «de menor a mayor». Señalá la contradicción y dejá pendiente el sentido del ordenamiento hasta que te confirme cuál quedó aprobado.

F3 — Despacho de pedidos. Usá una cola de prioridad propia con un heap binario sobre un arreglo. RF3-01: Registrar pedido con prioridad 1 a 5 y hora límite. RF3-02: Cuando un camión esté libre asignar pedido de mayor prioridad, en caso de empate se sale el de hora límite más temprana. RNF3-01: Insertar en O(log n) amortizado. RNF3-02: Seleccionar y extraer en O(log n) en el peor caso.

F4 — Planificación de recorridos. Usá un grafo dirigido y ponderado de implementación propia y el algoritmo Bellman-Ford. RF4-01: Validar toda la red y reportar error en caso de ciclo negativo. RF4-02: De ser válido buscar recorrido de menor costo neto del origen al destino respetando cada tramo. RF4-03: Mostrar ciudades en orden y costo total o indicar que no hay recorrido. RNF4-01: Completar validación, búsqueda y reconstrucción.

Trabajá con TDD. Para cada bloque, presentá primero las pruebas JUnit y después el código necesario para que pasen. Para cada RF incluí una prueba de valor exacto esperado, una de caso límite y una de entrada inválida. Si falta alguna, indicá el ID y el caso pendiente. Dejá un punto de entrada para ejecutar el programa con los CSV e indicá los comandos para compilar, ejecutar el programa y correr las pruebas. Reportá resultados de ejecución únicamente si pudiste verificarlos.
segundo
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
RNF4-01: Completar validación, búsqueda y reconstrucción.
Tercero 
Aclaración sobre la transcripción. Leé juntos los renglones RF2-01, RF2-02 y RF2-03. Forman la frase «Listar los 3 mil camiones de menor a mayor por kilometraje mostrando el kilometraje». Conservá el texto y los IDs tal como aparecen en la hoja.

Para F2, prepará Merge Sort sobre la cantidad de registros que reciba y usá los 8 camiones del CSV adjunto para las pruebas con esos datos. Conservá los 3 mil camiones como el tamaño mencionado en el requerimiento. Dejá pendiente el sentido definitivo del ordenamiento hasta que confirme la contradicción entre el RF y la nota de diseño. Para RNF2-01, explicá la complejidad O(n log n) de Merge Sort en el peor caso según la nota de diseño, sin añadir un límite en segundos.

En F1, dejá pendiente únicamente «Registrar tiempos», porque falta indicar qué se mide y dónde se reporta. Continuá con los RF de flota.

Para RNF4-01, verificá con pruebas las tres operaciones que sí están escritas: validación, búsqueda y reconstrucción. Si esa línea no fija una cota temporal, registralo como pendiente de aclaración y continuá con los RF de recorridos.

Mantené los requerimientos aprobados y las restricciones del primer mensaje. Indicá qué quedó implementado, qué quedó probado y qué sigue pendiente.
