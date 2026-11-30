package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Dibuja el laberinto como imagen PNG. Las paredes son oscuras, las celdas se
 * sombrean según su costo (más oscuro = más caro), las celdas exploradas por
 * la búsqueda llevan un tinte celeste y la ruta se marca en azul.
 * Inicio en verde, fin en rojo.
 */
public final class ExportadorImagen {

    private static final Color COLOR_PARED = new Color(30, 30, 35);
    private static final Color COLOR_INICIO = new Color(46, 160, 67);
    private static final Color COLOR_FIN = new Color(215, 58, 73);
    private static final Color COLOR_RUTA = new Color(30, 110, 230);
    private static final Color COLOR_VISITADA = new Color(120, 200, 235, 140);

    private ExportadorImagen() {
    }

    /**
     * @param ruta      ruta a resaltar (puede ser null)
     * @param visitadas celdas exploradas a teñir (puede ser null)
     */
    public static void guardarPng(Laberinto lab, Celda inicio, Celda fin, List<Celda> ruta,
                                  Collection<Celda> visitadas, Path archivo,
                                  int pixelesPorCelda) throws IOException {
        System.setProperty("java.awt.headless", "true");
        int ancho = lab.columnas() * pixelesPorCelda;
        int alto = lab.filas() * pixelesPorCelda;
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean mostrarNumeros = pixelesPorCelda >= 14;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(8, pixelesPorCelda / 2)));
        FontMetrics metricas = g.getFontMetrics();

        for (int f = 0; f < lab.filas(); f++) {
            for (int c = 0; c < lab.columnas(); c++) {
                int x = c * pixelesPorCelda;
                int y = f * pixelesPorCelda;
                if (!lab.esTransitable(f, c)) {
                    g.setColor(COLOR_PARED);
                    g.fillRect(x, y, pixelesPorCelda, pixelesPorCelda);
                    continue;
                }
                int costo = lab.costo(f, c);
                int gris = 245 - (costo - 1) * 20;
                g.setColor(new Color(gris, gris, gris));
                g.fillRect(x, y, pixelesPorCelda, pixelesPorCelda);
                if (mostrarNumeros) {
                    g.setColor(costo >= 6 ? Color.WHITE : Color.DARK_GRAY);
                    String texto = String.valueOf(costo);
                    int tx = x + (pixelesPorCelda - metricas.stringWidth(texto)) / 2;
                    int ty = y + (pixelesPorCelda + metricas.getAscent() - metricas.getDescent()) / 2;
                    g.drawString(texto, tx, ty);
                }
            }
        }

        if (visitadas != null) {
            g.setColor(COLOR_VISITADA);
            for (Celda p : visitadas) {
                g.fillRect(p.col() * pixelesPorCelda, p.fila() * pixelesPorCelda,
                        pixelesPorCelda, pixelesPorCelda);
            }
        }

        if (ruta != null) {
            int margen = Math.max(2, pixelesPorCelda / 4);
            g.setColor(COLOR_RUTA);
            for (Celda p : ruta) {
                g.fillRect(p.col() * pixelesPorCelda + margen, p.fila() * pixelesPorCelda + margen,
                        pixelesPorCelda - 2 * margen, pixelesPorCelda - 2 * margen);
            }
        }

        pintarCelda(g, inicio, COLOR_INICIO, pixelesPorCelda);
        pintarCelda(g, fin, COLOR_FIN, pixelesPorCelda);
        g.dispose();

        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        ImageIO.write(imagen, "png", archivo.toFile());
    }

    private static void pintarCelda(Graphics2D g, Celda p, Color color, int tam) {
        if (p == null) {
            return;
        }
        g.setColor(color);
        g.fillRect(p.col() * tam, p.fila() * tam, tam, tam);
    }
}
