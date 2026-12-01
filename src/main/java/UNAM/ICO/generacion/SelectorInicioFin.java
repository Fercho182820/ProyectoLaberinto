package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Selección y validación del punto de inicio y del punto final. */
public final class SelectorInicioFin {

    private static final int MAX_INTENTOS = 100;

    private SelectorInicioFin() {
    }

    /**
     * Elige un inicio y un fin al azar entre las celdas transitables.
     * Procura que estén lejos (distancia en línea recta >= mitad de la suma de
     * dimensiones) para que la búsqueda sea interesante, y comprueba que el
     * fin sea alcanzable desde el inicio.
     *
     * @return arreglo {inicio, fin}
     */
    public static Celda[] elegirAleatorio(int[][] matriz, Random random) {
        List<Celda> abiertas = new ArrayList<>();
        for (int f = 0; f < matriz.length; f++) {
            for (int c = 0; c < matriz[0].length; c++) {
                if (matriz[f][c] != Escenario.PARED) {
                    abiertas.add(new Celda(f, c));
                }
            }
        }
        if (abiertas.size() < 2) {
            throw new IllegalArgumentException("Se necesitan al menos 2 celdas transitables");
        }
        int distanciaMinima = (matriz.length + matriz[0].length) / 2;

        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            Celda inicio = abiertas.get(random.nextInt(abiertas.size()));
            List<Celda> candidatas = new ArrayList<>();
            int mayorDistancia = 0;
            for (Celda p : abiertas) {
                int d = distancia(p, inicio);
                if (d >= distanciaMinima) {
                    candidatas.add(p);
                }
                mayorDistancia = Math.max(mayorDistancia, d);
            }
            if (candidatas.isEmpty()) {
                // Laberinto muy pequeño: usa las celdas más lejanas disponibles.
                for (Celda p : abiertas) {
                    if (distancia(p, inicio) == mayorDistancia) {
                        candidatas.add(p);
                    }
                }
            }
            Celda fin = candidatas.get(random.nextInt(candidatas.size()));
            if (!inicio.equals(fin) && Alcanzabilidad.hayCamino(matriz, inicio, fin)) {
                return new Celda[]{inicio, fin};
            }
        }
        throw new IllegalStateException("No se encontró un par inicio/fin válido");
    }

    /**
     * Valida un inicio y fin dados (por ejemplo, ingresados por el usuario).
     *
     * @throws IllegalArgumentException con un mensaje claro si no son válidos
     */
    public static void validar(int[][] matriz, Celda inicio, Celda fin) {
        comprobarCelda(matriz, inicio, "inicio");
        comprobarCelda(matriz, fin, "fin");
        if (inicio.equals(fin)) {
            throw new IllegalArgumentException("El inicio y el fin deben ser distintos");
        }
        if (!Alcanzabilidad.hayCamino(matriz, inicio, fin)) {
            throw new IllegalArgumentException("No existe camino entre " + inicio + " y " + fin);
        }
    }

    private static void comprobarCelda(int[][] matriz, Celda p, String nombre) {
        boolean dentro = p.fila() >= 0 && p.fila() < matriz.length
                && p.col() >= 0 && p.col() < matriz[0].length;
        if (!dentro) {
            throw new IllegalArgumentException("El " + nombre + " " + p + " está fuera del laberinto");
        }
        if (matriz[p.fila()][p.col()] == Escenario.PARED) {
            throw new IllegalArgumentException("El " + nombre + " " + p + " cae sobre una pared");
        }
    }

    /** Distancia en línea recta entre dos celdas, redondeada hacia abajo. */
    private static int distancia(Celda a, Celda b) {
        long dFila = a.fila() - b.fila();
        long dCol = a.col() - b.col();
        return (int) Math.sqrt(dFila * dFila + dCol * dCol);
    }
}
