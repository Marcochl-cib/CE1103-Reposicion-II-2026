package cr.ac.tec.examen2;

import cr.ac.tec.examen2.despacho.ColaPrioridadPedidos;
import cr.ac.tec.examen2.despacho.Pedido;
import cr.ac.tec.examen2.flota.ArbolFlota;
import cr.ac.tec.examen2.mantenimiento.ReporteMantenimiento;
import cr.ac.tec.examen2.ordenamiento.Sentido;
import cr.ac.tec.examen2.recorridos.CicloNegativoException;
import cr.ac.tec.examen2.recorridos.GrafoDirigido;
import cr.ac.tec.examen2.recorridos.PlanificadorRecorridos;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Ejecuta F1, F2, F3 y F4 con los CSV de datos/reposicion.
 *
 * Uso: Main [carpetaDatos] [origen] [destino] [sede]
 * Por defecto: ../datos, "Almacén Central", "Puerto Sur", "Almacén Central".
 * F2 se lista de menor a mayor kilometraje (sentido aprobado).
 */
public class Main {

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        String datos = args.length > 0 ? args[0] : "../datos";
        String origen = args.length > 1 ? args[1] : "Almacén Central";
        String destino = args.length > 2 ? args[2] : "Puerto Sur";
        String sede = args.length > 3 ? args[3] : "Almacén Central";
        String reposicion = datos + "/reposicion/";
        try {
            out.println("== F1 Flota por región");
            ArbolFlota flota = ArbolFlota.desdeCsv(reposicion + "camiones.csv", "Empresa");
            out.println("Capacidad total de la empresa: " + flota.capacidadTotalEmpresa() + " t");
            out.println("Capacidad total de la sede " + sede + ": " + flota.capacidadTotalSede(sede) + " t");

            out.println();
            out.println("== F2 Reporte de mantenimiento (kilometraje de menor a mayor)");
            String[] reporte = ReporteMantenimiento.generar(
                    ReporteMantenimiento.camionesDesdeCsv(reposicion + "camiones.csv"), Sentido.ASCENDENTE);
            for (int i = 0; i < reporte.length; i++) {
                out.println(reporte[i]);
            }

            out.println();
            out.println("== F3 Despacho de pedidos (orden de asignación)");
            ColaPrioridadPedidos cola = ColaPrioridadPedidos.desdeCsv(reposicion + "pedidos.csv");
            while (cola.tamano() > 0) {
                Pedido p = cola.asignarMayorPrioridad();
                out.println(p.getId() + " | " + p.getCliente() + " | prioridad " + p.getPrioridad()
                        + " | límite " + p.getHoraLimite());
            }

            out.println();
            out.println("== F4 Planificación de recorridos");
            String[] archivos = {"tramos.csv", "tramos_auditoria.csv"};
            for (int i = 0; i < archivos.length; i++) {
                out.println("Red: " + archivos[i]);
                PlanificadorRecorridos planificador =
                        new PlanificadorRecorridos(GrafoDirigido.desdeCsv(reposicion + archivos[i]));
                try {
                    planificador.validarRed();
                    out.println("  Red válida.");
                    out.println("  " + planificador.buscarRecorrido(origen, destino).mostrar());
                } catch (CicloNegativoException e) {
                    out.println("  ERROR: " + e.getMessage());
                }
            }
        } catch (IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
