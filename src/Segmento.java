import java.util.ArrayList;
import java.util.List;

public class Segmento {
    private Punto pInicio;
    private Punto pFin;
    private String id; // Para guardar el "s96", "s97", etc.

    public Segmento(Punto pInicio, Punto pFin, String id) {
        this.pInicio = pInicio;
        this.pFin = pFin;
        this.id = id;
    }

    // Getters
    public Punto getPInicio() { return pInicio; }
    public Punto getPFin() { return pFin; }
    public String getId() { return id; }

    @Override
    public String toString() {
        return id + ": [" + pInicio + " -> " + pFin + "]";
    }
    // Convierte este segmento en una línea infinita
    public Linea obtenerLinea() {
        return new Linea(pInicio, pFin);
    }

    // Calcula la longitud del segmento usando el método de Punto
    public double longitud() {
        return pInicio.distanciaA(pFin);
    }

    public List<Punto> obtenerIntersecciones(Segmento otro) {
        List<Punto> puntos = new ArrayList<>();

        double x1 = pInicio.getX(), y1 = pInicio.getY();
        double x2 = pFin.getX(), y2 = pFin.getY();
        double x3 = otro.pInicio.getX(), y3 = otro.pInicio.getY();
        double x4 = otro.pFin.getX(), y4 = otro.pFin.getY();

        double den = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);

        if (Math.abs(den) > 1e-9) {
            // --- Caso 1: Intersección estándar ---
            double t = ((x1 - x3) * (y3 - y4) - (y1 - y3) * (x3 - x4)) / den;
            double u = -((x1 - x2) * (y1 - y3) - (y1 - y2) * (x1 - x3)) / den;

            if (t >= 0 && t <= 1 && u >= 0 && u <= 1) {
                puntos.add(new Punto(x1 + t * (x2 - x1), y1 + t * (y2 - y1)));
            }
        } else {
            // --- Caso 2: Paralelos o Colineales ---
            // Verificamos si son colineales usando la orientación (debe ser 0)
            if (calcularOrientacion(pInicio, pFin, otro.pInicio) == 0) {
                // Si se solapan, los puntos de intersección "críticos" son los extremos
                // de un segmento que caen dentro del otro.
                if (puntoEnSegmento(pInicio, otro)) puntos.add(pInicio);
                if (puntoEnSegmento(pFin, otro)) puntos.add(pFin);
                if (puntoEnSegmento(otro.pInicio, this)) puntos.add(otro.pInicio);
                if (puntoEnSegmento(otro.pFin, this)) puntos.add(otro.pFin);
            }
        }
        return puntos;
    }

    private boolean puntoEnSegmento(Punto p, Segmento s) {
        return p.getX() >= Math.min(s.pInicio.getX(), s.pFin.getX()) - 1e-9 &&
                p.getX() <= Math.max(s.pInicio.getX(), s.pFin.getX()) + 1e-9 &&
                p.getY() >= Math.min(s.pInicio.getY(), s.pFin.getY()) - 1e-9 &&
                p.getY() <= Math.max(s.pInicio.getY(), s.pFin.getY()) + 1e-9;
    }

    private int calcularOrientacion(Punto a, Punto b, Punto c) {
        double val = (b.getY() - a.getY()) * (c.getX() - b.getX()) -
                (b.getX() - a.getX()) * (c.getY() - b.getY());
        if (Math.abs(val) < 1e-9) return 0;
        return (val > 0) ? 1 : 2;
    }
    public boolean contienePunto(Punto p, double epsilon) {
        // 1. Verificamos si el punto está dentro del "Bounding Box" (rectángulo delimitador)
        boolean enX = p.getX() >= Math.min(pInicio.getX(), pFin.getX()) - epsilon &&
                p.getX() <= Math.max(pInicio.getX(), pFin.getX()) + epsilon;

        boolean enY = p.getY() >= Math.min(pInicio.getY(), pFin.getY()) - epsilon &&
                p.getY() <= Math.max(pInicio.getY(), pFin.getY()) + epsilon;

        return enX && enY;
    }
}