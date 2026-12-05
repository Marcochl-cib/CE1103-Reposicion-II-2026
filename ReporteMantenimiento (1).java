package cr.ac.tec.examen2.mantenimiento;

import cr.ac.tec.examen2.datos.CargadorCsv;
import cr.ac.tec.examen2.flota.Camion;
import cr.ac.tec.examen2.ordenamiento.MergeSort;
import cr.ac.tec.examen2.ordenamiento.Sentido;

/**
 * F2 — Reporte de mantenimiento: lista los camiones ordenados por kilometraje
 * mostrando el kilometraje (RF2-01, RF2-02 y RF2-03 leídos como una sola frase).
 * Trabaja con la cantidad de registros que reciba (p. ej. 3000).
 *
 * El sentido aprobado para F2 es de menor a mayor ({@link Sentido#ASCENDENTE});
 * se recibe como parámetro y {@code Main} lo usa en ascendente.
 */
public final class ReporteMantenimiento {

    private static final String[] ENCABEZADO = {"placa", "sede", "region", "kilometraje", "capacidad_ton"};

    private ReporteMantenimiento() {
    }

    /** Lee camiones.csv (placa,sede,region,kilometraje,capacidad_ton) en el orden del archivo. */
    public static Camion[] camionesDesdeCsv(String ruta) {
        String[][] filas = CargadorCsv.leerFilas(ruta, ENCABEZADO);
        Camion[] camiones = new Camion[filas.length];
        for (int i = 0; i < filas.length; i++) {
            String[] f = filas[i];
            camiones[i] = new Camion(f[0], CargadorCsv.entero(f[4], "capacidad_ton", i + 1),
                    CargadorCsv.entero(f[3], "kilometraje", i + 1));
        }
        return camiones;
    }

    /** RF2-01 y RF2-02: devuelve una copia ordenada por kilometraje con Merge Sort; no modifica la entrada. */
    public static Camion[] ordenar(Camion[] camiones, Sentido sentido) {
        if (camiones == null) {
            throw new IllegalArgumentException("El arreglo de camiones es obligatorio");
        }
        Camion[] copia = new Camion[camiones.length];
        System.arraycopy(camiones, 0, copia, 0, camiones.length);
        MergeSort.ordenarPorKilometraje(copia, sentido);
        return copia;
    }

    /** RF2-03: una línea por camión con placa y kilometraje, p. ej. "CRG-106 | 58200 km". */
    public static String[] lineas(Camion[] camiones) {
        if (camiones == null) {
            throw new IllegalArgumentException("El arreglo de camiones es obligatorio");
        }
        String[] lineas = new String[camiones.length];
        for (int i = 0; i < camiones.length; i++) {
            if (camiones[i] == null) {
                throw new IllegalArgumentException("Hay un camión nulo en la posición " + i);
            }
            lineas[i] = camiones[i].getPlaca() + " | " + camiones[i].getKilometraje() + " km";
        }
        return lineas;
    }

    /** RNF2-01: reporte completo (ordenar + mostrar kilometraje), O(n log n) en el peor caso. */
    public static String[] generar(Camion[] camiones, Sentido sentido) {
        return lineas(ordenar(camiones, sentido));
    }
}
