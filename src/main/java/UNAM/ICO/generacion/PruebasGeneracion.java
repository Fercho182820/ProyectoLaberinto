package UNAM.ICO.generacion;

import UNAM.ICO.busqueda.BFS;
import UNAM.ICO.busqueda.Buscador;
import UNAM.ICO.busqueda.Dijkstra;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import java.util.List;
import java.util.Random;

/** Pruebas sin dependencias externas: java -cp out UNAM.ICO.generacion.PruebasGeneracion */
public final class PruebasGeneracion {

    public static void main(String[] args) {
        arbolDeExpansion();
        ciclosExtra();
        costosEnRango();
        determinismoPorSemilla();
        inicioFinAleatorios();
        validacionesInicioFin();
        verificadorDeRuta();
        generacionConBusqueda();
        unionFind();
        System.out.println("Todas las pruebas pasaron.");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLÓ: " + mensaje);
        }
    }

    private static int contarAbiertas(Laberinto lab) {
        int n = 0;
        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                if (lab.esTransitable(f, c)) {
                    n++;
                }
            }
        }
        return n;
    }

    private static boolean iguales(Laberinto a, Laberinto b) {
        if (a.filas() != b.filas() || a.columnas() != b.columnas()) {
            return false;
        }
        for (int f = 0; f < a.filas(); f++) {
            for (int c = 0; c < a.columnas(); c++) {
                if (a.esTransitable(f, c) != b.esTransitable(f, c)) {
                    return false;
                }
                if (a.esTransitable(f, c) && a.costo(f, c) != b.costo(f, c)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void arbolDeExpansion() {
        for (int tam = 1; tam <= 30; tam += 3) {
            for (long semilla = 0; semilla < 5; semilla++) {
                var res = new GeneradorLaberinto(tam, tam + 2, 0, new Random(semilla)).generar();
                int celdas = tam * (tam + 2);
                // Árbol: celdas + (celdas - 1) pasillos abiertos y todo conectado.
                verificar(contarAbiertas(res.laberinto()) == 2 * celdas - 1, "árbol sin ciclos, tam=" + tam);
                verificar(Alcanzabilidad.contarAlcanzables(res.laberinto(), new Celda(1, 1)) == 2 * celdas - 1,
                        "laberinto conexo, tam=" + tam);
                verificar(res.aristasArbol() == celdas - 1, "Kruskal usa celdas-1 aristas");
            }
        }
    }

    private static void ciclosExtra() {
        var res = new GeneradorLaberinto(10, 10, 7, new Random(1)).generar();
        verificar(res.ciclosAbiertos() == 7, "se abren 7 ciclos");
        verificar(contarAbiertas(res.laberinto()) == 2 * 100 - 1 + 7, "7 pasillos adicionales");
        var exceso = new GeneradorLaberinto(2, 2, 999, new Random(1)).generar();
        verificar(exceso.ciclosAbiertos() == 1, "con 2x2 solo caben 4-3=1 ciclos");
    }

    private static void costosEnRango() {
        Laberinto lab = new GeneradorLaberinto(20, 20, 15, new Random(3)).generar().laberinto();
        boolean hay1 = false;
        boolean hay9 = false;
        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                if (lab.esTransitable(f, c)) {
                    int v = lab.costo(f, c);
                    verificar(v >= 1 && v <= MatrizLaberinto.MAX_COSTO, "costo entre 1 y 9");
                    hay1 |= v == 1;
                    hay9 |= v == 9;
                }
            }
        }
        verificar(hay1 && hay9, "aparecen costos 1 y 9");
    }

    private static void determinismoPorSemilla() {
        Laberinto a = new GeneradorLaberinto(12, 9, 5, new Random(42)).generar().laberinto();
        Laberinto b = new GeneradorLaberinto(12, 9, 5, new Random(42)).generar().laberinto();
        Laberinto c = new GeneradorLaberinto(12, 9, 5, new Random(43)).generar().laberinto();
        verificar(iguales(a, b), "misma semilla, mismo laberinto");
        verificar(!iguales(a, c), "semilla distinta, laberinto distinto");
    }

    private static void inicioFinAleatorios() {
        for (long semilla = 0; semilla < 200; semilla++) {
            Random random = new Random(semilla);
            Laberinto lab = new GeneradorLaberinto(2 + (int) (semilla % 12), 3 + (int) (semilla % 9), 4, random)
                    .generar().laberinto();
            Celda[] p = SelectorInicioFin.elegirAleatorio(lab, random);
            verificar(!p[0].equals(p[1]), "inicio y fin distintos");
            SelectorInicioFin.validar(lab, p[0], p[1]);
        }
    }

    private static void esperarError(Runnable accion, String mensaje) {
        try {
            accion.run();
        } catch (IllegalArgumentException esperado) {
            return;
        }
        throw new AssertionError("FALLÓ: " + mensaje);
    }

    private static void validacionesInicioFin() {
        Laberinto lab = new GeneradorLaberinto(3, 3, 0, new Random(5)).generar().laberinto();
        esperarError(() -> SelectorInicioFin.validar(lab, new Celda(0, 0), new Celda(1, 1)), "inicio en pared");
        esperarError(() -> SelectorInicioFin.validar(lab, new Celda(1, 1), new Celda(0, 0)), "fin en pared");
        esperarError(() -> SelectorInicioFin.validar(lab, new Celda(1, 1), new Celda(1, 1)), "iguales");
        esperarError(() -> SelectorInicioFin.validar(lab, new Celda(-1, 1), new Celda(1, 1)), "fuera de rango");
        Laberinto aislado = MatrizLaberinto.desdeTexto("#####", "#1#1#", "#####");
        esperarError(() -> SelectorInicioFin.validar(aislado, new Celda(1, 1), new Celda(1, 3)), "sin camino");
    }

    private static void verificadorDeRuta() {
        Laberinto lab = MatrizLaberinto.desdeTexto("#####", "#121#", "#####");
        Celda ini = new Celda(1, 1);
        Celda fin = new Celda(1, 3);
        List<Celda> ruta = List.of(ini, new Celda(1, 2), fin);
        verificar(VerificadorRuta.costo(lab, ruta, ini, fin) == 3, "costo = 2 + 1 (sin contar el inicio)");
        esperarError(() -> VerificadorRuta.costo(lab, List.of(ini, fin), ini, fin), "salto inválido");
        esperarError(() -> VerificadorRuta.costo(lab, List.of(new Celda(1, 2), fin), ini, fin), "no empieza en inicio");
        esperarError(() -> VerificadorRuta.costo(lab, List.of(ini, new Celda(1, 2)), ini, fin), "no termina en fin");
        esperarError(() -> VerificadorRuta.costo(lab, List.of(), ini, fin), "ruta vacía");
    }

    /** Integración generación -> búsqueda: siempre hay ruta y Dijkstra nunca cuesta más que BFS. */
    private static void generacionConBusqueda() {
        Buscador bfs = new BFS();
        Buscador dijkstra = new Dijkstra();
        for (long semilla = 0; semilla < 100; semilla++) {
            Random random = new Random(semilla);
            Laberinto lab = new GeneradorLaberinto(5 + (int) (semilla % 10), 5 + (int) (semilla % 8), 6, random)
                    .generar().laberinto();
            Celda[] p = SelectorInicioFin.elegirAleatorio(lab, random);
            Resultado rb = bfs.buscar(lab, p[0], p[1]);
            Resultado rd = dijkstra.buscar(lab, p[0], p[1]);
            verificar(rb.encontrada() && rd.encontrada(), "el laberinto generado siempre tiene solución");
            verificar(VerificadorRuta.costo(lab, rb.ruta(), p[0], p[1]) == rb.costoTotal(), "costo BFS coincide");
            verificar(VerificadorRuta.costo(lab, rd.ruta(), p[0], p[1]) == rd.costoTotal(), "costo Dijkstra coincide");
            verificar(rd.costoTotal() <= rb.costoTotal(), "Dijkstra nunca es más caro que BFS");
        }
    }

    private static void unionFind() {
        UnionFind uf = new UnionFind(5);
        verificar(uf.componentes() == 5, "5 componentes");
        verificar(uf.unir(0, 1) && uf.unir(1, 2), "uniones válidas");
        verificar(!uf.unir(0, 2), "unir conectados devuelve false (ciclo)");
        verificar(uf.conectados(0, 2) && !uf.conectados(0, 4), "conectividad");
        verificar(uf.componentes() == 3, "3 componentes");
    }
}
