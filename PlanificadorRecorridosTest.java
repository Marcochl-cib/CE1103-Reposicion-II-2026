package cr.ac.tec.examen2.recorridos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlanificadorRecorridosTest {

    private static final String TRAMOS_CSV = "../datos/reposicion/tramos.csv";
    private static final String AUDITORIA_CSV = "../datos/reposicion/tramos_auditoria.csv";

    private static PlanificadorRecorridos desdeCsv(String ruta) {
        return new PlanificadorRecorridos(GrafoDirigido.desdeCsv(ruta));
    }

    // ---------------------------------------------------------------- RF4-01

    @Test
    void rf4_01_valorExacto_redSinCicloNegativoEsValidaYLaDeAuditoriaReportaError() {
        assertDoesNotThrow(() -> desdeCsv(TRAMOS_CSV).validarRed());
        assertThrows(CicloNegativoException.class, () -> desdeCsv(AUDITORIA_CSV).validarRed());
    }

    @Test
    void rf4_01_casoLimite_redVaciaCicloDeCostoCeroYAutociclosNegativo() {
        assertDoesNotThrow(() -> new PlanificadorRecorridos(new GrafoDirigido()).validarRed());

        GrafoDirigido ceroNeto = new GrafoDirigido();
        ceroNeto.agregarTramo("A", "B", 2);
        ceroNeto.agregarTramo("B", "A", -2);
        assertDoesNotThrow(() -> new PlanificadorRecorridos(ceroNeto).validarRed());

        GrafoDirigido autociclo = new GrafoDirigido();
        autociclo.agregarTramo("A", "A", -1);
        assertThrows(CicloNegativoException.class, () -> new PlanificadorRecorridos(autociclo).validarRed());
    }

    @Test
    void rf4_01_casoLimite_validaTodaLaRedAunqueElCicloNoSeaAlcanzableDesdeElOrigen() {
        GrafoDirigido grafo = new GrafoDirigido();
        grafo.agregarTramo("A", "B", 1);
        grafo.agregarTramo("C", "D", -3);
        grafo.agregarTramo("D", "C", 1);
        PlanificadorRecorridos planificador = new PlanificadorRecorridos(grafo);

        assertThrows(CicloNegativoException.class, planificador::validarRed);
        assertThrows(CicloNegativoException.class, () -> planificador.buscarRecorrido("A", "B"));
    }

    @Test
    void rf4_01_entradaInvalida_grafoNuloArchivoInexistenteYTramoSinNombre() {
        assertThrows(IllegalArgumentException.class, () -> new PlanificadorRecorridos(null));
        assertThrows(IllegalArgumentException.class, () -> GrafoDirigido.desdeCsv("../datos/no-existe.csv"));
        assertThrows(IllegalArgumentException.class, () -> new GrafoDirigido().agregarTramo(" ", "B", 1));
        assertThrows(IllegalArgumentException.class, () -> new GrafoDirigido().agregarTramo("A", null, 1));
    }

    // ---------------------------------------------------------------- RF4-02

    @Test
    void rf4_02_valorExacto_menorCostoNetoConTramosNegativos() {
        PlanificadorRecorridos planificador = desdeCsv(TRAMOS_CSV);

        Recorrido aRioClaro = planificador.buscarRecorrido("Almacén Central", "Río Claro");
        assertTrue(aRioClaro.existe());
        assertEquals(-5L, aRioClaro.getCostoTotal());
        assertEquals("Almacén Central|Valle Azul|Bahía Norte|Río Claro", unir(aRioClaro.getCiudades()));

        Recorrido aCerroAlto = planificador.buscarRecorrido("Almacén Central", "Cerro Alto");
        assertEquals(45L, aCerroAlto.getCostoTotal());
        assertEquals("Almacén Central|Valle Azul|Bahía Norte|Río Claro|Puerto Sur|Las Palmas|Cerro Alto",
                unir(aCerroAlto.getCiudades()));
    }

    @Test
    void rf4_02_casoLimite_origenIgualADestinoYDestinoInalcanzable() {
        PlanificadorRecorridos planificador = desdeCsv(TRAMOS_CSV);
        Recorrido mismo = planificador.buscarRecorrido("Puerto Sur", "Puerto Sur");
        assertTrue(mismo.existe());
        assertEquals(0L, mismo.getCostoTotal());
        assertEquals("Puerto Sur", unir(mismo.getCiudades()));

        GrafoDirigido grafo = new GrafoDirigido();
        grafo.agregarTramo("A", "B", 4);
        grafo.agregarTramo("C", "B", 1); // C solo es de salida: no se llega a C desde A
        assertFalse(new PlanificadorRecorridos(grafo).buscarRecorrido("A", "C").existe());
    }

    @Test
    void rf4_02_casoLimite_respetaElSentidoDeCadaTramo() {
        GrafoDirigido grafo = new GrafoDirigido();
        grafo.agregarTramo("A", "B", 3);
        PlanificadorRecorridos planificador = new PlanificadorRecorridos(grafo);

        assertTrue(planificador.buscarRecorrido("A", "B").existe());
        assertFalse(planificador.buscarRecorrido("B", "A").existe());
    }

    @Test
    void rf4_02_entradaInvalida_ciudadInexistenteNulaOCicloNegativo() {
        PlanificadorRecorridos planificador = desdeCsv(TRAMOS_CSV);

        assertThrows(IllegalArgumentException.class, () -> planificador.buscarRecorrido("Nowhere", "Puerto Sur"));
        assertThrows(IllegalArgumentException.class, () -> planificador.buscarRecorrido("Puerto Sur", "Nowhere"));
        assertThrows(IllegalArgumentException.class, () -> planificador.buscarRecorrido(null, "Puerto Sur"));
        assertThrows(CicloNegativoException.class,
                () -> desdeCsv(AUDITORIA_CSV).buscarRecorrido("Almacén Central", "Puerto Sur"));
    }

    // ---------------------------------------------------------------- RF4-03

    @Test
    void rf4_03_valorExacto_muestraCiudadesEnOrdenYCostoTotal() {
        Recorrido recorrido = desdeCsv(TRAMOS_CSV).buscarRecorrido("Almacén Central", "Río Claro");

        assertEquals("Almacén Central -> Valle Azul -> Bahía Norte -> Río Claro | Costo total: -5",
                recorrido.mostrar());
    }

    @Test
    void rf4_03_casoLimite_indicaQueNoHayRecorridoYMuestraUnaSolaCiudad() {
        GrafoDirigido grafo = new GrafoDirigido();
        grafo.agregarTramo("A", "B", 4);
        grafo.agregarTramo("C", "B", 1);
        PlanificadorRecorridos planificador = new PlanificadorRecorridos(grafo);

        assertEquals("No hay recorrido", planificador.buscarRecorrido("A", "C").mostrar());
        assertEquals("A | Costo total: 0", planificador.buscarRecorrido("A", "A").mostrar());
    }

    @Test
    void rf4_03_entradaInvalida_recorridoSinCiudadesOCostoDeRecorridoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> Recorrido.de(null, 0));
        assertThrows(IllegalArgumentException.class, () -> Recorrido.de(new String[0], 0));
        assertThrows(IllegalStateException.class, () -> Recorrido.sinRecorrido().getCostoTotal());
        assertThrows(IllegalStateException.class, () -> Recorrido.sinRecorrido().getCiudades());
    }

    // --------------------------------------------------------------- RNF4-01

    /**
     * RNF4-01 («Completar validación, búsqueda y reconstrucción») no fija una
     * cota temporal: queda pendiente de aclaración. Esta prueba verifica que las
     * tres operaciones se completan y son coherentes entre sí sobre la red real.
     */
    @Test
    void rnf4_01_validacionBusquedaYReconstruccionSeCompletanParaTodasLasCiudades() {
        GrafoDirigido grafo = GrafoDirigido.desdeCsv(TRAMOS_CSV);
        PlanificadorRecorridos planificador = new PlanificadorRecorridos(grafo);
        assertDoesNotThrow(planificador::validarRed);

        String origen = "Almacén Central";
        String[] destinos = {"Almacén Central", "Valle Azul", "Las Palmas", "Cerro Alto", "Bahía Norte", "Río Claro", "Puerto Sur"};
        long[] costos = {0, 40, -5, 45, 30, -5, 15};
        for (int d = 0; d < destinos.length; d++) {
            Recorrido recorrido = planificador.buscarRecorrido(origen, destinos[d]);
            assertTrue(recorrido.existe());
            assertEquals(costos[d], recorrido.getCostoTotal());

            String[] ruta = recorrido.getCiudades();
            assertEquals(origen, ruta[0]);
            assertEquals(destinos[d], ruta[ruta.length - 1]);
            long suma = 0;
            for (int i = 0; i + 1 < ruta.length; i++) {
                suma += menorCostoDelTramo(grafo, ruta[i], ruta[i + 1]);
            }
            assertEquals(costos[d], suma);
        }
    }

    private static long menorCostoDelTramo(GrafoDirigido grafo, String desde, String hacia) {
        boolean hallado = false;
        long menor = 0;
        for (int t = 0; t < grafo.cantidadTramos(); t++) {
            if (grafo.nombreCiudad(grafo.origenDelTramo(t)).equals(desde)
                    && grafo.nombreCiudad(grafo.destinoDelTramo(t)).equals(hacia)) {
                if (!hallado || grafo.costoDelTramo(t) < menor) {
                    menor = grafo.costoDelTramo(t);
                    hallado = true;
                }
            }
        }
        assertTrue(hallado, "La ruta usa un tramo inexistente: " + desde + " -> " + hacia);
        return menor;
    }

    private static String unir(String[] ciudades) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ciudades.length; i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(ciudades[i]);
        }
        return sb.toString();
    }
}
