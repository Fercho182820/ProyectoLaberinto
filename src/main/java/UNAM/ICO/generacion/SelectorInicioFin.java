package generacion;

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
     * Procura que estén lejos (distancia Manhattan >= mitad de la suma de
     * dimensiones) para que la búsqueda sea interesante, y comprueba que el
     * fin sea alcanzable desde el inicio.
     *
     * @return arreglo {inicio, fin}
     */
    public static Posicion[] elegirAleatorio(int[][] matriz, Random random) {
        List<Posicion> abiertas = new ArrayList<>();
        for (int f = 0; f < matriz.length; f++) {
            for (int c = 0; c < matriz[0].length; c++) {
                if (matriz[f][c] != Laberinto.PARED) {
                    abiertas.add(new Posicion(f, c));
                }
            }
        }
        if (abiertas.size() < 2) {
            throw new IllegalArgumentException("Se necesitan al menos 2 celdas transitables");
        }
        int distanciaMinima = (matriz.length + matriz[0].length) / 2;

        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            Posicion inicio = abiertas.get(random.nextInt(abiertas.size()));
            List<Posicion> candidatas = new ArrayList<>();
            int mayorDistancia = 0;
            for (Posicion p : abiertas) {
                int d = p.distanciaManhattan(inicio);
                if (d >= distanciaMinima) {
                    candidatas.add(p);
                }
                mayorDistancia = Math.max(mayorDistancia, d);
            }
            if (candidatas.isEmpty()) {
                // Laberinto muy pequeño: usa las celdas más lejanas disponibles.
                for (Posicion p : abiertas) {
                    if (p.distanciaManhattan(inicio) == mayorDistancia) {
                        candidatas.add(p);
                    }
                }
            }
            Posicion fin = candidatas.get(random.nextInt(candidatas.size()));
            if (!inicio.equals(fin) && Alcanzabilidad.hayCamino(matriz, inicio, fin)) {
                return new Posicion[]{inicio, fin};
            }
        }
        throw new IllegalStateException("No se encontró un par inicio/fin válido");
    }

    /**
     * Valida un inicio y fin dados (por ejemplo, ingresados por el usuario).
     *
     * @throws IllegalArgumentException con un mensaje claro si no son válidos
     */
    public static void validar(int[][] matriz, Posicion inicio, Posicion fin) {
        comprobarCelda(matriz, inicio, "inicio");
        comprobarCelda(matriz, fin, "fin");
        if (inicio.equals(fin)) {
            throw new IllegalArgumentException("El inicio y el fin deben ser distintos");
        }
        if (!Alcanzabilidad.hayCamino(matriz, inicio, fin)) {
            throw new IllegalArgumentException("No existe camino entre " + inicio + " y " + fin);
        }
    }

    private static void comprobarCelda(int[][] matriz, Posicion p, String nombre) {
        boolean dentro = p.fila() >= 0 && p.fila() < matriz.length
                && p.columna() >= 0 && p.columna() < matriz[0].length;
        if (!dentro) {
            throw new IllegalArgumentException("El " + nombre + " " + p + " está fuera del laberinto");
        }
        if (matriz[p.fila()][p.columna()] == Laberinto.PARED) {
            throw new IllegalArgumentException("El " + nombre + " " + p + " cae sobre una pared");
        }
    }
}
