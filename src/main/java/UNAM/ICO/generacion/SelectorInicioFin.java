package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Selección y validación del punto de inicio y del punto final. */
public final class SelectorInicioFin {

    private static final int MAX_INTENTOS = 100;

    private SelectorInicioFin() {
    }

    private static int distanciaManhattan(Celda a, Celda b) {
        return Math.abs(a.fila() - b.fila()) + Math.abs(a.col() - b.col());
    }

    /**
     * Elige un inicio y un fin al azar entre las celdas transitables.
     * Procura que estén lejos (distancia Manhattan >= mitad de la suma de
     * dimensiones) para que la búsqueda sea interesante, y comprueba que el
     * fin sea alcanzable desde el inicio.
     *
     * @return arreglo {inicio, fin}
     */
    public static Celda[] elegirAleatorio(Laberinto lab, Random random) {
        List<Celda> abiertas = new ArrayList<>();
        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                if (lab.esTransitable(f, c)) {
                    abiertas.add(new Celda(f, c));
                }
            }
        }
        if (abiertas.size() < 2) {
            throw new IllegalArgumentException("Se necesitan al menos 2 celdas transitables");
        }
        int distanciaMinima = (lab.filas() + lab.columnas()) / 2;

        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            Celda inicio = abiertas.get(random.nextInt(abiertas.size()));
            List<Celda> candidatas = new ArrayList<>();
            int mayorDistancia = 0;
            for (Celda p : abiertas) {
                int d = distanciaManhattan(p, inicio);
                if (d >= distanciaMinima) {
                    candidatas.add(p);
                }
                mayorDistancia = Math.max(mayorDistancia, d);
            }
            if (candidatas.isEmpty()) {
                // Laberinto muy pequeño: usa las celdas más lejanas disponibles.
                for (Celda p : abiertas) {
                    if (distanciaManhattan(p, inicio) == mayorDistancia) {
                        candidatas.add(p);
                    }
                }
            }
            Celda fin = candidatas.get(random.nextInt(candidatas.size()));
            if (!inicio.equals(fin) && Alcanzabilidad.hayCamino(lab, inicio, fin)) {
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
    public static void validar(Laberinto lab, Celda inicio, Celda fin) {
        comprobarCelda(lab, inicio, "inicio");
        comprobarCelda(lab, fin, "fin");
        if (inicio.equals(fin)) {
            throw new IllegalArgumentException("El inicio y el fin deben ser distintos");
        }
        if (!Alcanzabilidad.hayCamino(lab, inicio, fin)) {
            throw new IllegalArgumentException("No existe camino entre " + inicio + " y " + fin);
        }
    }

    private static void comprobarCelda(Laberinto lab, Celda p, String nombre) {
        boolean dentro = p.fila() >= 0 && p.fila() < lab.filas()
                && p.col() >= 0 && p.col() < lab.columnas();
        if (!dentro) {
            throw new IllegalArgumentException("El " + nombre + " " + p + " está fuera del laberinto");
        }
        if (!lab.esTransitable(p.fila(), p.col())) {
            throw new IllegalArgumentException("El " + nombre + " " + p + " cae sobre una pared");
        }
    }
}
