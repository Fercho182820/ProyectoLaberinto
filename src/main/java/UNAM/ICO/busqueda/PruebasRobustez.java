package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import UNAM.ICO.vista.VisualizadorAscii;
import java.util.List;

/** Intenta "romper" el código con entradas inválidas o extremas. Imprime PASA / FALLA por caso. */
public class PruebasRobustez {

    private static int pasan = 0;
    private static int fallan = 0;

    public static void main(String[] args) {
        Laberinto base = MatrizLaberinto.desdeTexto(
            "#######",
            "#11911#",
            "#1###1#",
            "#11111#",
            "#######"
        );
        Celda ini = new Celda(1, 1);
        Celda fin = new Celda(1, 5);

        for (Buscador b : new Buscador[]{new BFS(), new BFSHash(), new Dijkstra(), new AStar()}) {
            String n = b.nombre() + " | ";
            System.out.println("--- Entradas inválidas: " + b.nombre() + " ---");
            lanza(n + "laberinto null", NullPointerException.class, () -> b.buscar(null, ini, fin));
            lanza(n + "inicio null", NullPointerException.class, () -> b.buscar(base, null, fin));
            lanza(n + "fin null", NullPointerException.class, () -> b.buscar(base, ini, null));
            lanza(n + "inicio fuera de rango (-1,5)", IllegalArgumentException.class, () -> b.buscar(base, new Celda(-1, 5), fin));
            lanza(n + "fin fuera de rango (99,99)", IllegalArgumentException.class, () -> b.buscar(base, ini, new Celda(99, 99)));
            lanza(n + "inicio en pared (0,0)", IllegalArgumentException.class, () -> b.buscar(base, new Celda(0, 0), fin));
            lanza(n + "fin en pared (2,3)", IllegalArgumentException.class, () -> b.buscar(base, ini, new Celda(2, 3)));

            System.out.println("--- Casos límite: " + b.nombre() + " ---");
            Resultado igual = b.buscar(base, ini, ini);
            espera(n + "inicio == fin: ruta de 1 celda, costo 0, 1 explorada",
                    igual.encontrada() && igual.longitudRuta() == 1 && igual.costoTotal() == 0 && igual.celdasExploradas() == 1);

            Laberinto aislado = MatrizLaberinto.desdeTexto("#####", "#1#1#", "#####");
            Resultado sin = b.buscar(aislado, new Celda(1, 1), new Celda(1, 3));
            espera(n + "fin inalcanzable: no encontrada, ruta vacía, costo 0",
                    !sin.encontrada() && sin.ruta().isEmpty() && sin.costoTotal() == 0);

            Laberinto unico = MatrizLaberinto.desdeTexto("###", "#1#", "###");
            Resultado u = b.buscar(unico, new Celda(1, 1), new Celda(1, 1));
            espera(n + "laberinto 3x3 con una sola celda libre", u.encontrada() && u.costoTotal() == 0);

            Resultado r = b.buscar(base, ini, fin);
            lanza(n + "la ruta del Resultado no se puede modificar", UnsupportedOperationException.class, () -> r.ruta().add(ini));
            lanza(n + "el orden de exploración no se puede modificar", UnsupportedOperationException.class, () -> r.ordenExploracion().clear());
        }

        System.out.println("--- MatrizLaberinto ---");
        lanza("tamaño 2x2", IllegalArgumentException.class, () -> new MatrizLaberinto(2, 2));
        lanza("tamaño negativo (-5,10)", IllegalArgumentException.class, () -> new MatrizLaberinto(-5, 10));
        lanza("tamaño 0x0", IllegalArgumentException.class, () -> new MatrizLaberinto(0, 0));
        lanza("tamaño gigante 100000x100000 (sin OutOfMemory)", IllegalArgumentException.class, () -> new MatrizLaberinto(100000, 100000));
        lanza("tamaño gigante que desborda int (70000x70000)", IllegalArgumentException.class, () -> new MatrizLaberinto(70000, 70000));

        MatrizLaberinto m = new MatrizLaberinto(5, 5);
        lanza("abrir con costo 0", IllegalArgumentException.class, () -> m.abrir(1, 1, 0));
        lanza("abrir con costo negativo", IllegalArgumentException.class, () -> m.abrir(1, 1, -3));
        lanza("abrir con costo 10", IllegalArgumentException.class, () -> m.abrir(1, 1, 10));
        lanza("abrir con Integer.MAX_VALUE (desbordaría la suma)", IllegalArgumentException.class, () -> m.abrir(1, 1, Integer.MAX_VALUE));
        lanza("abrir fuera de rango", IllegalArgumentException.class, () -> m.abrir(9, 9, 1));
        lanza("costo() de una pared", IllegalArgumentException.class, () -> m.costo(0, 0));
        lanza("costo() fuera de rango", IllegalArgumentException.class, () -> m.costo(-1, -1));
        lanza("vecinos(null)", NullPointerException.class, () -> m.vecinos(null));
        espera("esTransitable fuera de rango devuelve false", !m.esTransitable(-1, 0) && !m.esTransitable(0, 99));

        System.out.println("--- desdeTexto ---");
        lanza("sin filas", IllegalArgumentException.class, () -> MatrizLaberinto.desdeTexto());
        lanza("arreglo null", IllegalArgumentException.class, () -> MatrizLaberinto.desdeTexto((String[]) null));
        lanza("fila null", IllegalArgumentException.class, () -> MatrizLaberinto.desdeTexto("###", null, "###"));
        lanza("filas de distinta longitud", IllegalArgumentException.class, () -> MatrizLaberinto.desdeTexto("###", "#1", "###"));
        lanza("carácter inválido 'x'", IllegalArgumentException.class, () -> MatrizLaberinto.desdeTexto("###", "#x#", "###"));
        lanza("dígito 0 (no es costo válido)", IllegalArgumentException.class, () -> MatrizLaberinto.desdeTexto("###", "#0#", "###"));

        System.out.println("--- VisualizadorAscii ---");
        noLanza("dibujar con ruta y visitadas null", () -> VisualizadorAscii.dibujar(base, ini, fin, null, null));
        noLanza("dibujar con inicio y fin null", () -> VisualizadorAscii.dibujar(base, null, null, java.util.Set.of(), java.util.Set.of()));
        lanza("dibujar con laberinto null", NullPointerException.class, () -> VisualizadorAscii.dibujar(null));

        System.out.println("--- Laberinto grande (sin recursión, sin StackOverflow) ---");
        MatrizLaberinto grande = new MatrizLaberinto(1001, 1001);
        for (int f = 0; f < 1001; f++) {
            for (int c = 0; c < 1001; c++) {
                grande.abrir(f, c, 1);
            }
        }
        for (Buscador b : new Buscador[]{new BFS(), new BFSHash(), new Dijkstra(), new AStar()}) {
            Resultado g = b.buscar(grande, new Celda(0, 0), new Celda(1000, 1000));
            espera(b.nombre() + " | 1001x1001 abierto: ruta de 2000 pasos, costo 2000 (" + String.format("%.0f", g.tiempoMs()) + " ms)",
                    g.encontrada() && g.longitudRuta() == 2001 && g.costoTotal() == 2000);
        }

        System.out.println();
        System.out.println("RESUMEN: " + pasan + " pasan, " + fallan + " fallan");
    }

    private static void lanza(String caso, Class<? extends Throwable> esperada, Runnable accion) {
        try {
            accion.run();
            falla(caso, "no lanzó " + esperada.getSimpleName());
        } catch (Throwable t) {
            if (esperada.isInstance(t)) {
                pasa(caso);
            } else {
                falla(caso, "lanzó " + t.getClass().getSimpleName() + ": " + t.getMessage());
            }
        }
    }

    private static void noLanza(String caso, Runnable accion) {
        try {
            accion.run();
            pasa(caso);
        } catch (Throwable t) {
            falla(caso, "lanzó " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    private static void espera(String caso, boolean condicion) {
        if (condicion) pasa(caso); else falla(caso, "la condición no se cumplió");
    }

    private static void pasa(String caso) {
        pasan++;
        System.out.println("  PASA  " + caso);
    }

    private static void falla(String caso, String motivo) {
        fallan++;
        System.out.println("  FALLA " + caso + "  ->  " + motivo);
    }
}
