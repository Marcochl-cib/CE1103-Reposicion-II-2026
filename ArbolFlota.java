package cr.ac.tec.examen2.flota;

import cr.ac.tec.examen2.datos.CargadorCsv;

/** Jerarquía empresa → regiones → sedes → camiones sobre un árbol general propio. */
public final class ArbolFlota {

    private static final String[] ENCABEZADO = {"placa", "sede", "region", "kilometraje", "capacidad_ton"};

    private final NodoFlota raiz;

    public ArbolFlota(String nombreEmpresa) {
        exigirTexto(nombreEmpresa, "El nombre de la empresa");
        this.raiz = new NodoFlota(NodoFlota.Nivel.EMPRESA, nombreEmpresa.trim(), null);
    }

    /** Construye el árbol desde camiones.csv (placa,sede,region,kilometraje,capacidad_ton). */
    public static ArbolFlota desdeCsv(String ruta, String nombreEmpresa) {
        String[][] filas = CargadorCsv.leerFilas(ruta, ENCABEZADO);
        ArbolFlota arbol = new ArbolFlota(nombreEmpresa);
        for (int i = 0; i < filas.length; i++) {
            String[] f = filas[i];
            int km = CargadorCsv.entero(f[3], "kilometraje", i + 1);
            int cap = CargadorCsv.entero(f[4], "capacidad_ton", i + 1);
            arbol.registrarCamion(f[2], f[1], new Camion(f[0], cap, km));
        }
        return arbol;
    }

    /** RF1-01: registra un camión (con su capacidad) en una sede de una región. */
    public void registrarCamion(String region, String sede, Camion camion) {
        exigirTexto(region, "La región");
        exigirTexto(sede, "La sede");
        if (camion == null) {
            throw new IllegalArgumentException("El camión es obligatorio");
        }
        String nombreRegion = region.trim();
        String nombreSede = sede.trim();
        if (ubicarCamion(camion.getPlaca()) != null) {
            throw new IllegalArgumentException("Ya existe un camión con placa " + camion.getPlaca());
        }
        NodoFlota[] ubicacion = ubicarSede(nombreSede);
        NodoFlota nodoSede;
        if (ubicacion != null) {
            if (!ubicacion[0].getNombre().equals(nombreRegion)) {
                throw new IllegalArgumentException("La sede '" + nombreSede + "' pertenece a la región '"
                        + ubicacion[0].getNombre() + "', no a '" + nombreRegion + "'");
            }
            nodoSede = ubicacion[1];
        } else {
            NodoFlota nodoRegion = raiz.buscarHijo(nombreRegion);
            if (nodoRegion == null) {
                nodoRegion = new NodoFlota(NodoFlota.Nivel.REGION, nombreRegion, null);
                raiz.agregarHijo(nodoRegion);
            }
            nodoSede = new NodoFlota(NodoFlota.Nivel.SEDE, nombreSede, null);
            nodoRegion.agregarHijo(nodoSede);
        }
        nodoSede.agregarHijo(new NodoFlota(NodoFlota.Nivel.CAMION, camion.getPlaca(), camion));
    }

    /** RF1-02: traslada un camión a otra sede ya existente. */
    public void trasladarCamion(String placa, String sedeDestino) {
        exigirTexto(placa, "La placa");
        exigirTexto(sedeDestino, "La sede destino");
        NodoFlota[] origen = ubicarCamion(placa.trim());
        if (origen == null) {
            throw new IllegalArgumentException("No existe un camión con placa " + placa);
        }
        NodoFlota[] destino = ubicarSede(sedeDestino.trim());
        if (destino == null) {
            throw new IllegalArgumentException("No existe la sede " + sedeDestino);
        }
        NodoFlota sedeOrigen = origen[1];
        NodoFlota nodoCamion = origen[2];
        NodoFlota sedeNueva = destino[1];
        if (sedeOrigen == sedeNueva) {
            return;
        }
        sedeOrigen.quitarHijo(nodoCamion);
        sedeNueva.agregarHijo(nodoCamion);
    }

    /** RF1-03: capacidad total (toneladas) de una sede. */
    public long capacidadTotalSede(String sede) {
        exigirTexto(sede, "La sede");
        NodoFlota[] ubicacion = ubicarSede(sede.trim());
        if (ubicacion == null) {
            throw new IllegalArgumentException("No existe la sede " + sede);
        }
        return ubicacion[1].capacidadTotal();
    }

    /** RF1-03: capacidad total (toneladas) de toda la empresa. */
    public long capacidadTotalEmpresa() {
        return raiz.capacidadTotal();
    }

    /** Nombre de la sede donde está el camión, o null si no existe. */
    public String sedeDelCamion(String placa) {
        if (placa == null) {
            return null;
        }
        NodoFlota[] ubicacion = ubicarCamion(placa.trim());
        return ubicacion == null ? null : ubicacion[1].getNombre();
    }

    /** Devuelve {región, sede} o null. */
    private NodoFlota[] ubicarSede(String nombreSede) {
        for (int r = 0; r < raiz.cantidadHijos(); r++) {
            NodoFlota region = raiz.hijo(r);
            NodoFlota sede = region.buscarHijo(nombreSede);
            if (sede != null) {
                return new NodoFlota[] {region, sede};
            }
        }
        return null;
    }

    /** Devuelve {región, sede, nodoCamión} o null. */
    private NodoFlota[] ubicarCamion(String placa) {
        for (int r = 0; r < raiz.cantidadHijos(); r++) {
            NodoFlota region = raiz.hijo(r);
            for (int s = 0; s < region.cantidadHijos(); s++) {
                NodoFlota sede = region.hijo(s);
                NodoFlota camion = sede.buscarHijo(placa);
                if (camion != null) {
                    return new NodoFlota[] {region, sede, camion};
                }
            }
        }
        return null;
    }

    private static void exigirTexto(String valor, String descripcion) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(descripcion + " es obligatorio");
        }
    }
}
