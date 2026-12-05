package cr.ac.tec.examen2.despacho;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ColaPrioridadPedidosTest {

    private static final String PEDIDOS_CSV = "../datos/reposicion/pedidos.csv";

    // ---------------------------------------------------------------- RF3-01

    @Test
    void rf3_01_valorExacto_registraPedidoConPrioridadYHoraLimite() {
        ColaPrioridadPedidos cola = new ColaPrioridadPedidos();
        Pedido pedido = Pedido.crear("P01", "Ferretería Luna", 3, "14:00");
        cola.registrar(pedido);

        assertEquals(1, cola.tamano());
        assertEquals(3, pedido.getPrioridad());
        assertEquals(840, pedido.getHoraLimiteMinutos());
        assertEquals("14:00", pedido.getHoraLimite());
    }

    @Test
    void rf3_01_casoLimite_prioridadesExtremasYHorasExtremas() {
        Pedido minimo = Pedido.crear("A", "c", 1, "00:00");
        Pedido maximo = Pedido.crear("B", "c", 5, "23:59");

        assertEquals(1, minimo.getPrioridad());
        assertEquals(0, minimo.getHoraLimiteMinutos());
        assertEquals(5, maximo.getPrioridad());
        assertEquals(1439, maximo.getHoraLimiteMinutos());
        assertEquals(540, Pedido.crear("C", "c", 2, "9:00").getHoraLimiteMinutos());
    }

    @Test
    void rf3_01_entradaInvalida_prioridadFueraDeRangoHoraMalFormadaONulos() {
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 0, "10:00"));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 6, "10:00"));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 3, "24:00"));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 3, "10:60"));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 3, "abc"));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 3, "10:5"));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear("A", "c", 3, null));
        assertThrows(IllegalArgumentException.class, () -> Pedido.crear(null, "c", 3, "10:00"));
        assertThrows(IllegalArgumentException.class, () -> new ColaPrioridadPedidos().registrar(null));
    }

    // ---------------------------------------------------------------- RF3-02

    @Test
    void rf3_02_valorExacto_asignaPorPrioridadYDesempataPorHoraLimiteMasTemprana() {
        ColaPrioridadPedidos cola = ColaPrioridadPedidos.desdeCsv(PEDIDOS_CSV);

        String[] esperado = {"P03", "P02", "P05", "P06", "P01", "P04"};
        for (int i = 0; i < esperado.length; i++) {
            assertEquals(esperado[i], cola.asignarMayorPrioridad().getId());
        }
        assertEquals(0, cola.tamano());
    }

    @Test
    void rf3_02_casoLimite_unSoloPedidoYEmpateDePrioridadConHorasDistintas() {
        ColaPrioridadPedidos cola = new ColaPrioridadPedidos();
        cola.registrar(Pedido.crear("TARDE", "c", 5, "16:00"));
        cola.registrar(Pedido.crear("TEMPRANO", "c", 5, "11:30"));

        assertEquals("TEMPRANO", cola.asignarMayorPrioridad().getId());
        assertEquals("TARDE", cola.asignarMayorPrioridad().getId());
        assertEquals(0, cola.tamano());
    }

    @Test
    void rf3_02_entradaInvalida_asignarConLaColaVacia() {
        ColaPrioridadPedidos cola = new ColaPrioridadPedidos();
        assertThrows(IllegalStateException.class, cola::asignarMayorPrioridad);

        cola.registrar(Pedido.crear("P1", "c", 2, "08:00"));
        cola.asignarMayorPrioridad();
        assertThrows(IllegalStateException.class, cola::asignarMayorPrioridad);
    }

    // ------------------------------------------------- RNF3-01 / RNF3-02 (funcional)

    /**
     * Verificación funcional del heap con crecimiento del arreglo (muchas
     * inserciones y extracciones en orden). No mide tiempos: la cota
     * O(log n) se sustenta por el diseño (heap binario sobre arreglo con
     * duplicación de capacidad).
     */
    @Test
    void rnf3_01_rnf3_02_muchosPedidosSeExtraenEnOrdenCorrecto() {
        ColaPrioridadPedidos cola = new ColaPrioridadPedidos();
        long semilla = 99;
        int n = 2000;
        for (int i = 0; i < n; i++) {
            semilla = (semilla * 1103515245L + 12345L) & 0x7fffffffL;
            int prioridad = 1 + (int) (semilla % 5);
            int minutos = (int) ((semilla / 7) % 1440);
            String hora = (minutos / 60 < 10 ? "0" : "") + (minutos / 60) + ":" + (minutos % 60 < 10 ? "0" : "") + (minutos % 60);
            cola.registrar(Pedido.crear("P" + i, "c", prioridad, hora));
        }
        assertEquals(n, cola.tamano());

        Pedido anterior = cola.asignarMayorPrioridad();
        for (int i = 1; i < n; i++) {
            Pedido actual = cola.asignarMayorPrioridad();
            boolean enOrden = anterior.getPrioridad() > actual.getPrioridad()
                    || (anterior.getPrioridad() == actual.getPrioridad()
                        && anterior.getHoraLimiteMinutos() <= actual.getHoraLimiteMinutos());
            assertTrue(enOrden);
            anterior = actual;
        }
        assertEquals(0, cola.tamano());
    }
}
