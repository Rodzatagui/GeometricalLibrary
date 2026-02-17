import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class LectorArchivo {

    public static List<Segmento> leerSegmentosEtiquetados(String ruta) {
        List<Segmento> segmentos = new ArrayList<>();

        try (Scanner sc = new Scanner(new File(ruta))) {
            sc.useLocale(Locale.US); // Importante para leer puntos decimales

            while (sc.hasNext()) {
                // Verificamos que haya 4 números disponibles
                if (sc.hasNextDouble()) {
                    double x1 = sc.nextDouble();
                    double y1 = sc.nextDouble();
                    double x2 = sc.nextDouble();
                    double y2 = sc.nextDouble();

                    // Leemos la etiqueta (el "s96")
                    String etiqueta = sc.hasNext() ? sc.next() : "s/n";

                    Punto p1 = new Punto(x1, y1);
                    Punto p2 = new Punto(x2, y2);

                    segmentos.add(new Segmento(p1, p2, etiqueta));
                } else {
                    sc.next(); // Saltar cualquier texto extra o basura
                }
            }
        } catch (Exception e) {
            System.err.println("Error al leer el archivo de segmentos: " + e.getMessage());
        }

        return segmentos;
    }
}