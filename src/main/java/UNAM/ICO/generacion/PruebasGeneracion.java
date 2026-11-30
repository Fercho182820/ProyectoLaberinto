package generacion;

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
                if (v != Laberinto.PARED) {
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
                verificar(Alcanzabilidad.contarAlcanzables(res.matriz(), new Posicion(1, 1)) == 2 * celdas - 1,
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
            Posicion[] p = SelectorInicioFin.elegirAleatorio(m, random);
            verificar(!p[0].equals(p[1]), "inicio y fin distintos");
            SelectorInicioFin.validar(m, p[0], p[1]);
            Laberinto lab = new Laberinto(m, p[0], p[1]);
            verificar(lab.costo(p[0].fila(), p[0].columna()) == 1 && lab.costo(p[1].fila(), p[1].columna()) == 1,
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
        esperarError(() -> SelectorInicioFin.validar(m, new Posicion(0, 0), new Posicion(1, 1)), "inicio en pared");
        esperarError(() -> SelectorInicioFin.validar(m, new Posicion(1, 1), new Posicion(0, 0)), "fin en pared");
        esperarError(() -> SelectorInicioFin.validar(m, new Posicion(1, 1), new Posicion(1, 1)), "iguales");
        esperarError(() -> SelectorInicioFin.validar(m, new Posicion(-1, 1), new Posicion(1, 1)), "fuera de rango");
        int[][] aislado = {{1, 0, 1}};
        esperarError(() -> SelectorInicioFin.validar(aislado, new Posicion(0, 0), new Posicion(0, 2)), "sin camino");
    }

    private static void textoYCostoDeRuta() {
        Laberinto lab = Laberinto.desdeTexto("#####\n#S2E#\n#####\n");
        verificar(lab.toTexto().equals("#####\n#S2E#\n#####\n"), "texto reversible");
        List<Posicion> ruta = List.of(new Posicion(1, 1), new Posicion(1, 2), new Posicion(1, 3));
        verificar(lab.costoDeRuta(ruta) == 3, "costo = 2 + 1");
        esperarError(() -> lab.costoDeRuta(List.of(new Posicion(1, 1), new Posicion(1, 3))), "salto inválido");
        esperarError(() -> lab.costoDeRuta(List.of(new Posicion(1, 2), new Posicion(1, 3))), "no empieza en inicio");

        var res = new GeneradorLaberinto(6, 7, 3, new Random(8));
        int[][] m = res.generar().matriz();
        Laberinto grande = new Laberinto(m, new Posicion(1, 1), new Posicion(11, 13));
        verificar(Laberinto.desdeTexto(grande.toTexto()).toTexto().equals(grande.toTexto()), "ida y vuelta");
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
