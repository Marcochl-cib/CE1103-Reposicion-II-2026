package cr.ac.tec.examen2.flota;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ArbolFlotaTest {

    private static final String CAMIONES_CSV = "../datos/reposicion/camiones.csv";

    private static ArbolFlota desdeCsv() {
        return ArbolFlota.desdeCsv(CAMIONES_CSV, "Empresa");
    }

    // ---------------------------------------------------------------- RF1-01

    @Test
    void rf1_01_valorExacto_registraCamionesYAcumulaCapacidadDeLaSede() {
        ArbolFlota arbol = new ArbolFlota("Empresa");
        arbol.registrarCamion("Central", "Almacén Central", new Camion("CRG-101", 12, 182500));
        arbol.registrarCamion("Central", "Almacén Central", new Camion("CRG-108", 10, 131000));

        assertEquals(22L, arbol.capacidadTotalSede("Almacén Central"));
        assertEquals("Almacén Central", arbol.sedeDelCamion("CRG-101"));
        assertEquals("Almacén Central", arbol.sedeDelCamion("CRG-108"));
    }

    @Test
    void rf1_01_casoLimite_capacidadMinimaDeUnaTonelada() {
        ArbolFlota arbol = new ArbolFlota("Empresa");
        arbol.registrarCamion("Sur", "Río Claro", new Camion("CRG-900", 1, 0));

        assertEquals(1L, arbol.capacidadTotalSede("Río Claro"));
        assertEquals(1L, arbol.capacidadTotalEmpresa());
    }

    @Test
    void rf1_01_entradaInvalida_capacidadCeroONegativa() {
        assertThrows(IllegalArgumentException.class, () -> new Camion("CRG-901", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Camion("CRG-901", -5, 10));
    }

    @Test
    void rf1_01_entradaInvalida_placaDuplicadaRegionNulaYSedeEnOtraRegion() {
        ArbolFlota arbol = new ArbolFlota("Empresa");
        arbol.registrarCamion("Central", "Valle Azul", new Camion("CRG-102", 8, 96400));

        assertThrows(IllegalArgumentException.class,
                () -> arbol.registrarCamion("Central", "Valle Azul", new Camion("CRG-102", 5, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> arbol.registrarCamion(null, "Valle Azul", new Camion("CRG-777", 5, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> arbol.registrarCamion("Norte", "Valle Azul", new Camion("CRG-778", 5, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> arbol.registrarCamion("Central", "Valle Azul", null));
        assertEquals(8L, arbol.capacidadTotalEmpresa());
    }

    // ---------------------------------------------------------------- RF1-02

    @Test
    void rf1_02_valorExacto_trasladaCamionEntreSedes() {
        ArbolFlota arbol = desdeCsv();
        arbol.trasladarCamion("CRG-101", "Valle Azul");

        assertEquals("Valle Azul", arbol.sedeDelCamion("CRG-101"));
        assertEquals(10L, arbol.capacidadTotalSede("Almacén Central"));
        assertEquals(20L, arbol.capacidadTotalSede("Valle Azul"));
        assertEquals(81L, arbol.capacidadTotalEmpresa());
    }

    @Test
    void rf1_02_casoLimite_trasladarElUnicoCamionDejaLaSedeEnCero() {
        ArbolFlota arbol = desdeCsv();
        arbol.trasladarCamion("CRG-106", "Puerto Sur"); // otra región, Río Claro solo tenía este camión

        assertEquals(0L, arbol.capacidadTotalSede("Río Claro"));
        assertEquals(18L, arbol.capacidadTotalSede("Puerto Sur"));
        assertEquals(81L, arbol.capacidadTotalEmpresa());
    }

    @Test
    void rf1_02_casoLimite_trasladarALaMismaSedeNoCambiaNada() {
        ArbolFlota arbol = desdeCsv();
        arbol.trasladarCamion("CRG-104", "Cerro Alto");

        assertEquals("Cerro Alto", arbol.sedeDelCamion("CRG-104"));
        assertEquals(15L, arbol.capacidadTotalSede("Cerro Alto"));
    }

    @Test
    void rf1_02_entradaInvalida_placaOSedeInexistenteONula() {
        ArbolFlota arbol = desdeCsv();

        assertThrows(IllegalArgumentException.class, () -> arbol.trasladarCamion("CRG-999", "Valle Azul"));
        assertThrows(IllegalArgumentException.class, () -> arbol.trasladarCamion("CRG-101", "Sede Fantasma"));
        assertThrows(IllegalArgumentException.class, () -> arbol.trasladarCamion(null, "Valle Azul"));
        assertThrows(IllegalArgumentException.class, () -> arbol.trasladarCamion("CRG-101", null));
        assertEquals("Almacén Central", arbol.sedeDelCamion("CRG-101"));
    }

    // ---------------------------------------------------------------- RF1-03

    @Test
    void rf1_03_valorExacto_capacidadPorSedeYDeTodaLaEmpresa() {
        ArbolFlota arbol = desdeCsv();

        assertEquals(81L, arbol.capacidadTotalEmpresa());
        assertEquals(22L, arbol.capacidadTotalSede("Almacén Central"));
        assertEquals(10L, arbol.capacidadTotalSede("Las Palmas"));
        assertEquals(15L, arbol.capacidadTotalSede("Cerro Alto"));
    }

    @Test
    void rf1_03_casoLimite_empresaSinCamionesYSedeVaciaDanCero() {
        assertEquals(0L, new ArbolFlota("Empresa").capacidadTotalEmpresa());

        ArbolFlota arbol = desdeCsv();
        arbol.trasladarCamion("CRG-106", "Puerto Sur");
        assertEquals(0L, arbol.capacidadTotalSede("Río Claro"));
    }

    @Test
    void rf1_03_entradaInvalida_sedeInexistenteNulaOEnBlanco() {
        ArbolFlota arbol = desdeCsv();

        assertThrows(IllegalArgumentException.class, () -> arbol.capacidadTotalSede("Sede Fantasma"));
        assertThrows(IllegalArgumentException.class, () -> arbol.capacidadTotalSede(null));
        assertThrows(IllegalArgumentException.class, () -> arbol.capacidadTotalSede("  "));
    }
}
