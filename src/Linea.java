public class Linea {
    // Coeficientes de la ecuación general Ax + By + C = 0
    private final double a;
    private final double b;
    private final double c;

    //Crea una línea a partir de dos puntos (usando la deducción del pizarrón)
    public Linea(Punto p1, Punto p2) {
        // Basado en: (y1 - y2)x + (x2 - x1)y + (x1y2 - y1x2) = 0
        this.a = p1.getY() - p2.getY();
        this.b = p2.getX() - p1.getX();
        this.c = (p1.getX() * p2.getY()) - (p1.getY() * p2.getX());
    }

    // Constructor manual para casos específicos
    public Linea(double a, double b, double c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    //OBTENER PENDIENTE: m = -a / b
    public double obtenerPendiente() {
        if (Math.abs(b) < 1e-9) {
            return Double.NaN; // Línea vertical
        }
        return -a / b;
    }

    //Crea una nueva línea perpendicular que pasa por un punto P
    public Linea obtenerPerpendicular(Punto p) {
        // Si la original es Ax + By + C = 0, la perpendicular es -Bx + Ay + C' = 0
        double nuevaA = -this.b;
        double nuevaB = this.a;
        // Calculamos nuevaC despejando con el punto p: C' = -(A'x + B'y)
        double nuevaC = -(nuevaA * p.getX() + nuevaB * p.getY());

        return new Linea(nuevaA, nuevaB, nuevaC);
    }

    //Usa la Regla de Cramer para encontrar el punto donde se cruzan
    public Punto interseccion(Linea otra) {
        // Determinante principal: (a1 * b2) - (a2 * b1)
        double det = (this.a * otra.b) - (otra.a * this.b);

        if (Math.abs(det) < 1e-9) {
            return null; // Son paralelas, no hay intersección
        }

        // x = (b1*c2 - b2*c1) / det
        // y = (a2*c1 - a1*c2) / det
        double x = (this.b * otra.c - otra.b * this.c) / det;
        double y = (otra.a * this.c - this.a * otra.c) / det;

        return new Punto(x, y);
    }

    @Override
    public String toString() {
        return String.format("%.2fx + %.2fy + %.2fc = 0", a, b, c);
    }
}