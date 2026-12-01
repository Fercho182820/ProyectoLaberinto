package UNAM.ICO.generacion;

import UNAM.ICO.representacion.Laberinto;
import UNAM.ICO.representacion.MatrizLaberinto;
import java.util.Random;

/**
 * Generador de laberintos con Kruskal que cumple el contrato común {@link Generador}.
 * Envuelve a {@link GeneradorLaberinto}: recibe el tamaño de la matriz (impar, mínimo 15) y una
 * semilla, y abre un porcentaje de ciclos extra para que existan rutas alternativas.
 */
public final class GeneradorKruskal implements Generador {

    public static final int TAMANO_MINIMO = 15;

    private final int porcentajeCiclos;

    /** 10 % de ciclos extra (porcentaje respecto al número de celdas lógicas). */
    public GeneradorKruskal() {
        this(10);
    }

    public GeneradorKruskal(int porcentajeCiclos) {
        if (porcentajeCiclos < 0 || porcentajeCiclos > 100) {
            throw new IllegalArgumentException("El porcentaje de ciclos debe estar entre 0 y 100");
        }
        this.porcentajeCiclos = porcentajeCiclos;
    }

    @Override
    public Laberinto generar(int filas, int columnas, long semilla) {
        return Escenario.matrizDesde(generarEnteros(filas, columnas, semilla));
    }

    /** Igual que generar, pero devuelve la matriz de enteros (0 = pared, 1-9 = costo). */
    public int[][] generarEnteros(int filas, int columnas, long semilla) {
        validarTamano(filas, "filas");
        validarTamano(columnas, "columnas");
        if ((long) filas * columnas > MatrizLaberinto.MAX_CELDAS) {
            throw new IllegalArgumentException("El laberinto excede el máximo de "
                    + MatrizLaberinto.MAX_CELDAS + " celdas");
        }
        int filasLogicas = (filas - 1) / 2;
        int columnasLogicas = (columnas - 1) / 2;
        long celdasLogicas = (long) filasLogicas * columnasLogicas;
        int ciclos = porcentajeCiclos == 0 ? 0 : (int) Math.max(1, celdasLogicas * porcentajeCiclos / 100);
        return new GeneradorLaberinto(filasLogicas, columnasLogicas, ciclos, new Random(semilla))
                .generar().matriz();
    }

    private static void validarTamano(int valor, String nombre) {
        if (valor < TAMANO_MINIMO || valor % 2 == 0) {
            throw new IllegalArgumentException("Las " + nombre + " deben ser un número impar de al menos "
                    + TAMANO_MINIMO + " (recibido: " + valor + ")");
        }
    }

    @Override
    public String nombre() {
        return "Kruskal (" + porcentajeCiclos + "% de ciclos extra)";
    }
}
