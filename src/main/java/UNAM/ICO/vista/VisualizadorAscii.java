package UNAM.ICO.vista;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import java.util.Objects;
import java.util.Set;

/** Dibuja el laberinto en consola con caracteres ASCII. */
public class VisualizadorAscii {

    /** Dibuja solo el laberinto. */
    public static String dibujar(Laberinto lab) {
        return dibujar(lab, null, null, Set.of(), Set.of());
    }

    /**
     * Dibuja el laberinto con inicio, fin, ruta y celdas visitadas.
     * Prioridad de símbolos: inicio > fin > ruta > visitada > libre > pared.
     * Cada celda ocupa 2 caracteres para que se vea más cuadrada.
     */
    public static String dibujar(Laberinto lab, Celda inicio, Celda fin,
                                 Set<Celda> rutaEntrada, Set<Celda> visitadasEntrada) {
        Objects.requireNonNull(lab, "El laberinto no puede ser null");
        Set<Celda> ruta = rutaEntrada == null ? Set.of() : rutaEntrada;
        Set<Celda> visitadas = visitadasEntrada == null ? Set.of() : visitadasEntrada;
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                Celda actual = new Celda(f, c);
                if (!lab.esTransitable(f, c))        sb.append("##");
                else if (actual.equals(inicio))      sb.append("S ");
                else if (actual.equals(fin))         sb.append("E ");
                else if (ruta.contains(actual))      sb.append("* ");
                else if (visitadas.contains(actual)) sb.append(". ");
                else                                 sb.append(lab.costo(f, c)).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
