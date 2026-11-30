package UNAM.ICO;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import UNAM.ICO.vista.VisualizadorAscii;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Prueba de humo de la base común: dibuja dos rutas y calcula su costo. */
public class Main {

    public static void main(String[] args) {
        Laberinto lab = MatrizLaberinto.desdeTexto(
                "#######",
                "#11911#",
                "#1###1#",
                "#11111#",
                "#######"
        );
        Celda inicio = new Celda(1, 1);
        Celda fin = new Celda(1, 5);

        List<Celda> arriba = List.of(
                new Celda(1, 1), new Celda(1, 2), new Celda(1, 3), new Celda(1, 4), new Celda(1, 5));
        List<Celda> abajo = List.of(
                new Celda(1, 1), new Celda(2, 1), new Celda(3, 1), new Celda(3, 2), new Celda(3, 3),
                new Celda(3, 4), new Celda(3, 5), new Celda(2, 5), new Celda(1, 5));

        mostrar("RUTA ARRIBA", lab, inicio, fin, arriba);
        mostrar("RUTA ABAJO", lab, inicio, fin, abajo);
    }

    private static void mostrar(String titulo, Laberinto lab, Celda inicio, Celda fin, List<Celda> ruta) {
        System.out.println(titulo);
        System.out.println(VisualizadorAscii.dibujar(lab, inicio, fin, new HashSet<>(ruta), Set.of()));
        System.out.println("Pasos: " + (ruta.size() - 1) + " | Costo: " + costoRuta(lab, ruta));
        System.out.println();
    }

    /** Suma de costos de la ruta, sin contar la celda de inicio. */
    static int costoRuta(Laberinto lab, List<Celda> ruta) {
        int total = 0;
        for (int i = 1; i < ruta.size(); i++) {
            Celda c = ruta.get(i);
            total += lab.costo(c.fila(), c.col());
        }
        return total;
    }
}
