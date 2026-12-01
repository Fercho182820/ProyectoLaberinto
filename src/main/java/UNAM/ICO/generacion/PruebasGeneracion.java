package UNAM.ICO.generacion;

import UNAM.ICO.busqueda.Dijkstra;
import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Pruebas sin dependencias externas: java -cp out generacion.PruebasGeneracion */
public final class PruebasGeneracion {

    public static void main(String[] args) {
        arbolDeExpansion();
        ciclosExtra();
        costosEnRango();
        determinismoPorSemilla();
        inicioFinAleatorios();
        validacionesInicioFin();
        textoYCostoDeRuta();
        unionFind();
        contratoGenerador();
        puenteHaciaLaberintoComun();
        System.out.println("Todas las pruebas pasaron.");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLÓ: " + mensaje);
        }
    }

    private static int contarAbiertas(int[][] m) {
        int n = 0;
        for (int[] fila : m) {
            for (int v : fila) {
                if (v != Escenario.PARED) {
                    n++;
                }
            }
        }
        return n;
    }

    private static void arbolDeExpansion() {
        for (int tam = 1; tam <= 30; tam += 3) {
            for (long semilla = 0; semilla < 5; semilla++) {
                var res = new GeneradorLaberinto(tam, tam + 2, 0, new Random(semilla)).generar();
                int celdas = tam * (tam + 2);
                // Árbol: celdas + (celdas - 1) pasillos abiertos y todo conectado.
                verificar(contarAbiertas(res.matriz()) == 2 * celdas - 1, "árbol sin ciclos, tam=" + tam);
                verificar(Alcanzabilidad.contarAlcanzables(res.matriz(), new Celda(1, 1)) == 2 * celdas - 1,
                        "laberinto conexo, tam=" + tam);
                verificar(res.aristasArbol() == celdas - 1, "Kruskal usa celdas-1 aristas");
            }
        }
    }

    private static void ciclosExtra() {
        var res = new GeneradorLaberinto(10, 10, 7, new Random(1)).generar();
        verificar(res.ciclosAbiertos() == 7, "se abren 7 ciclos");
        verificar(contarAbiertas(res.matriz()) == 2 * 100 - 1 + 7, "7 pasillos adicionales");
        var exceso = new GeneradorLaberinto(2, 2, 999, new Random(1)).generar();
        verificar(exceso.ciclosAbiertos() == 1, "con 2x2 solo caben 4-3=1 ciclos");
    }

    private static void costosEnRango() {
        var res = new GeneradorLaberinto(20, 20, 15, new Random(3)).generar();
        boolean hay1 = false;
        boolean hay9 = false;
        for (int[] fila : res.matriz()) {
            for (int v : fila) {
                verificar(v >= 0 && v <= 9, "costo entre 0 y 9");
                hay1 |= v == 1;
                hay9 |= v == 9;
            }
        }
        verificar(hay1 && hay9, "aparecen costos 1 y 9");
    }

    private static void determinismoPorSemilla() {
        int[][] a = new GeneradorLaberinto(12, 9, 5, new Random(42)).generar().matriz();
        int[][] b = new GeneradorLaberinto(12, 9, 5, new Random(42)).generar().matriz();
        int[][] c = new GeneradorLaberinto(12, 9, 5, new Random(43)).generar().matriz();
        verificar(Arrays.deepEquals(a, b), "misma semilla, mismo laberinto");
        verificar(!Arrays.deepEquals(a, c), "semilla distinta, laberinto distinto");
    }

    private static void inicioFinAleatorios() {
        for (long semilla = 0; semilla < 200; semilla++) {
            Random random = new Random(semilla);
            int[][] m = new GeneradorLaberinto(2 + (int) (semilla % 12), 3 + (int) (semilla % 9), 4, random)
                    .generar().matriz();
            Celda[] p = SelectorInicioFin.elegirAleatorio(m, random);
            verificar(!p[0].equals(p[1]), "inicio y fin distintos");
            SelectorInicioFin.validar(m, p[0], p[1]);
            Escenario lab = new Escenario(m, p[0], p[1]);
            verificar(lab.costo(p[0].fila(), p[0].col()) == 1 && lab.costo(p[1].fila(), p[1].col()) == 1,
                    "inicio y fin con costo 1");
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
        int[][] m = new GeneradorLaberinto(3, 3, 0, new Random(5)).generar().matriz();
        esperarError(() -> SelectorInicioFin.validar(m, new Celda(0, 0), new Celda(1, 1)), "inicio en pared");
        esperarError(() -> SelectorInicioFin.validar(m, new Celda(1, 1), new Celda(0, 0)), "fin en pared");
        esperarError(() -> SelectorInicioFin.validar(m, new Celda(1, 1), new Celda(1, 1)), "iguales");
        esperarError(() -> SelectorInicioFin.validar(m, new Celda(-1, 1), new Celda(1, 1)), "fuera de rango");
        int[][] aislado = {{1, 0, 1}};
        esperarError(() -> SelectorInicioFin.validar(aislado, new Celda(0, 0), new Celda(0, 2)), "sin camino");
    }

    private static void textoYCostoDeRuta() {
        Escenario lab = Escenario.desdeTexto("#####\n#S2E#\n#####\n");
        verificar(lab.toTexto().equals("#####\n#S2E#\n#####\n"), "texto reversible");
        List<Celda> ruta = List.of(new Celda(1, 1), new Celda(1, 2), new Celda(1, 3));
        verificar(lab.costoDeRuta(ruta) == 3, "costo = 2 + 1");
        esperarError(() -> lab.costoDeRuta(List.of(new Celda(1, 1), new Celda(1, 3))), "salto inválido");
        esperarError(() -> lab.costoDeRuta(List.of(new Celda(1, 2), new Celda(1, 3))), "no empieza en inicio");

        var res = new GeneradorLaberinto(6, 7, 3, new Random(8));
        int[][] m = res.generar().matriz();
        Escenario grande = new Escenario(m, new Celda(1, 1), new Celda(11, 13));
        verificar(Escenario.desdeTexto(grande.toTexto()).toTexto().equals(grande.toTexto()), "ida y vuelta");
    }

    private static void unionFind() {
        UnionFind uf = new UnionFind(5);
        verificar(uf.componentes() == 5, "5 componentes");
        verificar(uf.unir(0, 1) && uf.unir(1, 2), "uniones válidas");
        verificar(!uf.unir(0, 2), "unir conectados devuelve false (ciclo)");
        verificar(uf.conectados(0, 2) && !uf.conectados(0, 4), "conectividad");
        verificar(uf.componentes() == 3, "3 componentes");
    }

    private static void contratoGenerador() {
        Generador generador = new GeneradorKruskal(10);
        Laberinto uno = generador.generar(31, 41, 99L);
        Laberinto igual = generador.generar(31, 41, 99L);
        verificar(uno.filas() == 31 && uno.columnas() == 41, "tamaño pedido");
        verificar(uno.vecinos(new Celda(1, 1)).equals(igual.vecinos(new Celda(1, 1))), "misma semilla, mismo laberinto");
        for (int f = 0; f < uno.filas(); f++) {
            for (int c = 0; c < uno.columnas(); c++) {
                verificar(uno.esTransitable(f, c) == igual.esTransitable(f, c), "misma semilla, mismas paredes");
                if (uno.esTransitable(f, c)) {
                    verificar(uno.costo(f, c) >= 1 && uno.costo(f, c) <= 9, "costo entre 1 y 9");
                }
            }
        }
        esperarError(() -> generador.generar(14, 15, 1L), "menor que 15");
        esperarError(() -> generador.generar(16, 15, 1L), "tamaño par");
        esperarError(() -> generador.generar(15, 14, 1L), "columnas pares");
        esperarError(() -> generador.generar(100001, 100001, 1L), "tamaño gigante");
        esperarError(() -> new GeneradorKruskal(-1), "porcentaje negativo");
        esperarError(() -> new GeneradorKruskal(101), "porcentaje mayor a 100");
        int[][] perfecto = new GeneradorKruskal(0).generarEnteros(15, 15, 5L);
        verificar(contarAbiertas(perfecto) == 2 * 49 - 1, "0 % de ciclos: laberinto perfecto");
    }

    private static void puenteHaciaLaberintoComun() {
        for (long semilla = 0; semilla < 50; semilla++) {
            Random random = new Random(semilla);
            int[][] m = new GeneradorKruskal(10).generarEnteros(21, 25, semilla);
            Celda[] p = SelectorInicioFin.elegirAleatorio(m, random);
            Escenario esc = new Escenario(m, p[0], p[1]);
            MatrizLaberinto lab = esc.laberinto();
            for (int f = 0; f < m.length; f++) {
                for (int c = 0; c < m[0].length; c++) {
                    verificar(lab.esTransitable(f, c) == (esc.costo(f, c) != Escenario.PARED), "paredes iguales");
                    if (lab.esTransitable(f, c)) {
                        verificar(lab.costo(f, c) == esc.costo(f, c), "costos iguales");
                    }
                }
            }
            Resultado r = new Dijkstra().buscar(lab, esc.inicio(), esc.fin());
            verificar(r.encontrada(), "el laberinto generado siempre tiene solución");
            verificar(esc.costoDeRuta(r.ruta()) == r.costoTotal(), "costo verificado por el Escenario");
        }
    }
}
