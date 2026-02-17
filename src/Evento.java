public class Evento implements Comparable<Evento> {
    public enum Tipo { INICIO, FIN }

    double x;
    Tipo tipo;
    Segmento segmento;

    public Evento(double x, Tipo tipo, Segmento segmento) {
        this.x = x;
        this.tipo = tipo;
        this.segmento = segmento;
    }

    @Override
    public int compareTo(Evento otro) {
        return Double.compare(this.x, otro.x);
    }
}