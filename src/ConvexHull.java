import java.util.ArrayList;
import java.util.List;

public class ConvexHull {


    private static int orientacion(Punto p, Punto q, Punto r) {
        double val = (q.getY() - p.getY()) * (r.getX() - q.getX()) -
                (q.getX() - p.getX()) * (r.getY() - q.getY());

        if (Math.abs(val) < 1e-9) return 0;
        return (val > 0) ? 1 : 2; // horario o anti-horario
    }

    public static List<Punto> calcular(List<Punto> puntos) {
        int n = puntos.size();
        if (n < 3) return puntos; // Se necesitan al menos 3 puntos

        List<Punto> envoltura = new ArrayList<>();

        // 1. Encontrar el punto más a la izquierda
        int masIzquierda = 0;
        for (int i = 1; i < n; i++) {
            if (puntos.get(i).getX() < puntos.get(masIzquierda).getX()) {
                masIzquierda = i;
            }
        }


        int p = masIzquierda;
        int q;
        do {
            envoltura.add(puntos.get(p));


            q = (p + 1) % n;
            for (int i = 0; i < n; i++) {
                if (orientacion(puntos.get(p), puntos.get(i), puntos.get(q)) == 2) {
                    q = i;
                }
            }

            p = q;

        } while (p != masIzquierda);

        return envoltura;
    }
}