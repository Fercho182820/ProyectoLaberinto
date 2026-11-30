package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import UNAM.ICO.vista.VisualizadorAscii;
import java.util.HashSet;

/** Prueba manual de los buscadores (no toca el Main compartido). */
public class DemoBusqueda {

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

        Resultado bfs = probar(new BFS(), lab, inicio, fin);
        Resultado dijkstra = probar(new Dijkstra(), lab, inicio, fin);

        System.out.println("=== Comparación ===");
        System.out.printf("%-10s | pasos %d | costo %2d | explorados %d%n", bfs.algoritmo(),
                bfs.longitudRuta() - 1, bfs.costoTotal(), bfs.celdasExploradas());
        System.out.printf("%-10s | pasos %d | costo %2d | explorados %d%n", dijkstra.algoritmo(),
                dijkstra.longitudRuta() - 1, dijkstra.costoTotal(), dijkstra.celdasExploradas());
        System.out.println();

        // Las dos variantes de BFS deben coincidir
        Resultado a = new BFS().buscar(lab, inicio, fin);
        Resultado b = new BFSHash().buscar(lab, inicio, fin);
        System.out.println("BFS arreglos == BFS HashMap (ruta): " + a.ruta().equals(b.ruta()));
        System.out.println();

        // Laberinto sin conexión entre inicio y fin
        Laberinto aislado = MatrizLaberinto.desdeTexto(
                "#####",
                "#1#1#",
                "#####"
        );
        probar(new Dijkstra(), aislado, new Celda(1, 1), new Celda(1, 3));
    }

    static Resultado probar(Buscador buscador, Laberinto lab, Celda inicio, Celda fin) {
        Resultado r = buscador.buscar(lab, inicio, fin);
        System.out.println("=== " + r.algoritmo() + " ===");
        System.out.println(VisualizadorAscii.dibujar(lab, inicio, fin,
                new HashSet<>(r.ruta()), new HashSet<>(r.ordenExploracion())));
        System.out.println("Encontrada: " + r.encontrada());
        int pasos = r.encontrada() ? r.longitudRuta() - 1 : 0;
        System.out.println("Pasos: " + pasos
                + " | Costo: " + r.costoTotal()
                + " | Explorados: " + r.celdasExploradas());
        System.out.printf("Tiempo: %.3f ms%n", r.tiempoMs());
        System.out.println("Ruta: " + r.ruta());
        System.out.println();
        return r;
    }
}
