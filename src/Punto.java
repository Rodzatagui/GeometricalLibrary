import java.util.Objects;

public class Punto {
    // Atributos privados para proteger los datos (Encapsulamiento)
    private double x;
    private double y;

    // Constructor
    public Punto(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // Getters para acceder a las coordenadas
    public double getX() { return x; }
    public double getY() { return y; }

    // Compara este punto con otro usando un margen de error
    public boolean esIgualA(Punto otro, double epsilon) {
        return Math.abs(this.x - otro.x) < epsilon &&
                Math.abs(this.y - otro.y) < epsilon;
    }

    //Devuelve un nuevo punto desplazado
    public Punto trasladar(double dx, double dy) {
        return new Punto(this.x + dx, this.y + dy);
    }

    //Rota el punto respecto al origen (0,0)
    public Punto rotar(double grados) {
        double radianes = Math.toRadians(grados);
        double cos = Math.cos(radianes);
        double sin = Math.sin(radianes);

        double nuevoX = this.x * cos - this.y * sin;
        double nuevoY = this.x * sin + this.y * cos;

        return new Punto(nuevoX, nuevoY);
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Punto punto = (Punto) o;
        return Math.abs(punto.x - x) < 0.001 &&
                Math.abs(punto.y - y) < 0.001;
    }

    @Override
    public int hashCode() {
        // Redondeamos a 3 decimales para generar el código hash
        return Objects.hash(Math.round(x * 1000) / 1000.0,
                Math.round(y * 1000) / 1000.0);
    }

    public double distanciaA(Punto otro) {
        return Math.sqrt(Math.pow(otro.x - this.x, 2) + Math.pow(otro.y - this.y, 2));
    }

    @Override
    public String toString() {
        return String.format("(%.4f, %.4f)", x, y);
    }
}