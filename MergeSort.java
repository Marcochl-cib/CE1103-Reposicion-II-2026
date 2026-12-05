package cr.ac.tec.examen2.ordenamiento;

import cr.ac.tec.examen2.flota.Camion;

/**
 * Merge Sort propio y estable.
 *
 * <p>Complejidad (RNF2-01): el arreglo se divide siempre por la mitad, así que
 * la recursión tiene log2(n) niveles; en cada nivel la mezcla recorre cada
 * elemento una sola vez (trabajo lineal). La recurrencia es
 * T(n) = 2·T(n/2) + O(n), que resuelve a O(n log n). Como la división y la
 * mezcla no dependen del orden inicial de los datos, esta cota se cumple en el
 * peor caso, y también en el mejor y en el promedio. Usa O(n) de memoria
 * auxiliar. No se fija un límite en segundos.
 */
public final class MergeSort {

    private MergeSort() {
    }

    /** Ordena el arreglo en sitio por kilometraje en el sentido indicado. */
    public static void ordenarPorKilometraje(Camion[] camiones, Sentido sentido) {
        if (camiones == null) {
            throw new IllegalArgumentException("El arreglo de camiones es obligatorio");
        }
        if (sentido == null) {
            throw new IllegalArgumentException("El sentido del ordenamiento es obligatorio");
        }
        for (int i = 0; i < camiones.length; i++) {
            if (camiones[i] == null) {
                throw new IllegalArgumentException("Hay un camión nulo en la posición " + i);
            }
        }
        Camion[] auxiliar = new Camion[camiones.length];
        ordenar(camiones, auxiliar, 0, camiones.length, sentido);
    }

    private static void ordenar(Camion[] a, Camion[] aux, int desde, int hasta, Sentido sentido) {
        if (hasta - desde < 2) {
            return;
        }
        int medio = (desde + hasta) >>> 1;
        ordenar(a, aux, desde, medio, sentido);
        ordenar(a, aux, medio, hasta, sentido);
        mezclar(a, aux, desde, medio, hasta, sentido);
    }

    private static void mezclar(Camion[] a, Camion[] aux, int desde, int medio, int hasta, Sentido sentido) {
        System.arraycopy(a, desde, aux, desde, hasta - desde);
        int i = desde;
        int j = medio;
        int k = desde;
        while (i < medio && j < hasta) {
            if (tomarIzquierdo(aux[i], aux[j], sentido)) {
                a[k++] = aux[i++];
            } else {
                a[k++] = aux[j++];
            }
        }
        while (i < medio) {
            a[k++] = aux[i++];
        }
        while (j < hasta) {
            a[k++] = aux[j++];
        }
    }

    /** Con empate se toma el izquierdo, lo que hace estable el ordenamiento. */
    private static boolean tomarIzquierdo(Camion izquierdo, Camion derecho, Sentido sentido) {
        if (sentido == Sentido.ASCENDENTE) {
            return izquierdo.getKilometraje() <= derecho.getKilometraje();
        }
        return izquierdo.getKilometraje() >= derecho.getKilometraje();
    }
}
