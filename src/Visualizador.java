import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Visualizador extends JPanel {
    private record DibujableSegmento(Segmento segmento, Color color) {}
    private record DibujablePunto(Punto punto, Color color) {}

    private final List<DibujableSegmento> segmentos = new ArrayList<>();
    private final List<DibujablePunto> puntos = new ArrayList<>();

    private double minX = Double.MAX_VALUE, maxX = Double.MIN_VALUE;
    private double minY = Double.MAX_VALUE, maxY = Double.MIN_VALUE;

    private int frameCount = 0;
    private final String CARPETA_VIDEO = "render_frames";

    public Visualizador() {
        // Establecemos un fondo blanco por defecto
        setBackground(Color.WHITE);
        File carpeta = new File(CARPETA_VIDEO);
        if (!carpeta.exists()) carpeta.mkdir();
    }

    public void agregarSegmento(Segmento s, Color c) {
        segmentos.add(new DibujableSegmento(s, c));
        actualizarLimites(s.getPInicio());
        actualizarLimites(s.getPFin());
    }

    public void agregarPunto(Punto p, Color c) {
        puntos.add(new DibujablePunto(p, c));
        actualizarLimites(p);
    }

    private void actualizarLimites(Punto p) {
        if (p.getX() < minX) minX = p.getX();
        if (p.getX() > maxX) maxX = p.getX();
        if (p.getY() < minY) minY = p.getY();
        if (p.getY() > maxY) maxY = p.getY();
    }
    private double sweepX = Double.MIN_VALUE;

    public void setSweepX(double x) {
        this.sweepX = x;
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Limpia el fondo (ahora blanco)
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Si no hay nada que dibujar, no calculamos escalas
        if (puntos.isEmpty() && segmentos.isEmpty()) return;

        // --- CÁLCULO DE ESCALA Y PADDING (Aquí es donde nacen las variables) ---
        int padding = 60;
        double rangoX = (maxX - minX == 0) ? 1 : maxX - minX;
        double rangoY = (maxY - minY == 0) ? 1 : maxY - minY;

        double escala = Math.min((getWidth() - 2 * padding) / rangoX,
                (getHeight() - 2 * padding) / rangoY);

        // 1. Dibujar Ejes (Gris tenue)
        g2.setColor(new Color(230, 230, 230));
        int ejeX = transformarY(0, escala, padding);
        int ejeY = transformarX(0, escala, padding);
        g2.drawLine(0, ejeX, getWidth(), ejeX);
        g2.drawLine(ejeY, 0, ejeY, getHeight());

        // --- 2. DIBUJAR LÍNEA DE BARRIDO (SWEEP LINE) ---
        // Ahora que escala y padding existen, podemos usarlos
        if (sweepX != Double.MIN_VALUE) {
            g2.setColor(new Color(0, 150, 255, 120)); // Azul semi-transparente
            int xVis = transformarX(sweepX, escala, padding);
            g2.setStroke(new BasicStroke(3));
            g2.drawLine(xVis, 0, xVis, getHeight());

            // Opcional: Etiqueta con la posición actual de la línea
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            g2.drawString(String.format("X: %.2f", sweepX), xVis + 5, 20);
        }

        // 3. Dibujar Segmentos
        g2.setStroke(new BasicStroke(2));
        for (DibujableSegmento ds : segmentos) {
            g2.setColor(ds.color());
            int x1 = transformarX(ds.segmento().getPInicio().getX(), escala, padding);
            int y1 = transformarY(ds.segmento().getPInicio().getY(), escala, padding);
            int x2 = transformarX(ds.segmento().getPFin().getX(), escala, padding);
            int y2 = transformarY(ds.segmento().getPFin().getY(), escala, padding);
            g2.drawLine(x1, y1, x2, y2);
        }

        // 4. Dibujar Puntos
        for (DibujablePunto dp : puntos) {
            g2.setColor(dp.color());
            int x = transformarX(dp.punto().getX(), escala, padding);
            int y = transformarY(dp.punto().getY(), escala, padding);
            g2.fillOval(x - 4, y - 4, 8, 8);
        }
    }

    private int transformarX(double x, double escala, int padding) {
        return (int) (padding + (x - minX) * escala);
    }

    private int transformarY(double y, double escala, int padding) {
        return (int) (getHeight() - padding - (y - minY) * escala);
    }

    public void guardarFotograma() {
        if (getWidth() <= 0 || getHeight() <= 0) return;

        BufferedImage imagen = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = imagen.createGraphics();

        // ¡Truco clave!: Pintamos el fondo de la imagen manualmente
        // porque el BufferedImage inicia en negro total.
        g2d.setColor(getBackground());
        g2d.fillRect(0, 0, getWidth(), getHeight());

        this.paint(g2d);
        g2d.dispose();

        try {
            File file = new File(String.format("%s/frame_%04d.png", CARPETA_VIDEO, frameCount++));
            ImageIO.write(imagen, "png", file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void limpiar() {
        segmentos.clear();
        puntos.clear();
    }

    public static void mostrar(Visualizador panel) {
        JFrame frame = new JFrame("Intersección de Segmentos - Rodrigo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.setSize(1024, 768); // Usamos 1024x768 (ambos pares) para FFmpeg
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }


}