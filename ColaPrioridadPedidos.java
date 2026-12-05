package cr.ac.tec.examen2.despacho;

import cr.ac.tec.examen2.datos.CargadorCsv;

/**
 * Cola de prioridad propia: heap binario (máximo) sobre un arreglo que duplica
 * su capacidad al llenarse. Inserción O(log n) amortizado; extracción O(log n)
 * en el peor caso.
 */
public final class ColaPrioridadPedidos {

    private static final String[] ENCABEZADO = {"id", "cliente", "prioridad", "hora_limite"};

    private Pedido[] heap = new Pedido[8];
    private int tamano;

    /** Carga pedidos.csv (id,cliente,prioridad,hora_limite). */
    public static ColaPrioridadPedidos desdeCsv(String ruta) {
        String[][] filas = CargadorCsv.leerFilas(ruta, ENCABEZADO);
        ColaPrioridadPedidos cola = new ColaPrioridadPedidos();
        for (int i = 0; i < filas.length; i++) {
            String[] f = filas[i];
            cola.registrar(Pedido.crear(f[0], f[1], CargadorCsv.entero(f[2], "prioridad", i + 1), f[3]));
        }
        return cola;
    }

    public int tamano() {
        return tamano;
    }

    /** RF3-01: registra un pedido en la cola. */
    public void registrar(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido es obligatorio");
        }
        if (tamano == heap.length) {
            Pedido[] mayor = new Pedido[heap.length * 2];
            System.arraycopy(heap, 0, mayor, 0, tamano);
            heap = mayor;
        }
        heap[tamano] = pedido;
        subir(tamano);
        tamano++;
    }

    /** RF3-02: extrae el pedido de mayor prioridad (a igual prioridad, hora límite más temprana). */
    public Pedido asignarMayorPrioridad() {
        if (tamano == 0) {
            throw new IllegalStateException("No hay pedidos pendientes");
        }
        Pedido mejor = heap[0];
        tamano--;
        heap[0] = heap[tamano];
        heap[tamano] = null;
        if (tamano > 0) {
            bajar(0);
        }
        return mejor;
    }

    private void subir(int indice) {
        int i = indice;
        while (i > 0) {
            int padre = (i - 1) / 2;
            if (!heap[i].precedeA(heap[padre])) {
                break;
            }
            intercambiar(i, padre);
            i = padre;
        }
    }

    private void bajar(int indice) {
        int i = indice;
        while (true) {
            int izquierdo = 2 * i + 1;
            int derecho = izquierdo + 1;
            int mejor = i;
            if (izquierdo < tamano && heap[izquierdo].precedeA(heap[mejor])) {
                mejor = izquierdo;
            }
            if (derecho < tamano && heap[derecho].precedeA(heap[mejor])) {
                mejor = derecho;
            }
            if (mejor == i) {
                return;
            }
            intercambiar(i, mejor);
            i = mejor;
        }
    }

    private void intercambiar(int a, int b) {
        Pedido tmp = heap[a];
        heap[a] = heap[b];
        heap[b] = tmp;
    }
}
