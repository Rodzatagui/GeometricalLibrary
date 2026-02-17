import javax.swing.Timer;
import java.awt.Color;
import java.util.*;

public class Main {
    static PriorityQueue<Evento> colaEventos = new PriorityQueue<>();
    static List<Segmento> activos = new ArrayList<>();
    static Set<Punto> intersecciones = new HashSet<>();
    static double sweepX;

    public static void main(String[] args) {
        List<Segmento> todos = LectorArchivo.leerSegmentosEtiquetados("0.in");

        // Llenar la cola de eventos
        for (Segmento s : todos) {
            colaEventos.add(new Evento(Math.min(s.getPInicio().getX(), s.getPFin().getX()), Evento.Tipo.INICIO, s));
            colaEventos.add(new Evento(Math.max(s.getPInicio().getX(), s.getPFin().getX()), Evento.Tipo.FIN, s));
        }

        Visualizador vis = new Visualizador();
        for (Segmento s : todos) vis.agregarSegmento(s, Color.LIGHT_GRAY);
        Visualizador.mostrar(vis);

        // Definir el rango de movimiento de la línea
        double minX = todos.stream().mapToDouble(s -> Math.min(s.getPInicio().getX(), s.getPFin().getX())).min().orElse(0);
        double maxX = todos.stream().mapToDouble(s -> Math.max(s.getPInicio().getX(), s.getPFin().getX())).max().orElse(100);
        sweepX = minX;

        Timer animador = new Timer(30, e -> {
            if (sweepX > maxX) {
                ((Timer)e.getSource()).stop();
                System.out.println("Barrido terminado.");
                return;
            }

            // Mover la línea de barrido
            sweepX += (maxX - minX) / 200; // Ajusta el 200 para la velocidad del video
            vis.setSweepX(sweepX);


            while (!colaEventos.isEmpty() && colaEventos.peek().x <= sweepX) {
                Evento ev = colaEventos.poll();
                if (ev.tipo == Evento.Tipo.INICIO) {

                    for (Segmento activo : activos) {
                        List<Punto> pts = ev.segmento.obtenerIntersecciones(activo);
                        for (Punto p : pts) intersecciones.add(p);
                    }
                    activos.add(ev.segmento);
                } else {
                    activos.remove(ev.segmento);
                }
            }

            // Actualizar visualizador
            vis.limpiar();
            for (Segmento s : todos) vis.agregarSegmento(s, Color.LIGHT_GRAY);
            for (Segmento s : activos) vis.agregarSegmento(s, Color.CYAN); // PA QUE SE VEAN LOS ACTIVOS
            for (Punto p : intersecciones) vis.agregarPunto(p, Color.RED);

            vis.repaint();
            vis.guardarFotograma();
        });

        animador.start();
    }
}