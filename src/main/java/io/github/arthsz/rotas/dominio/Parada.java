package io.github.arthsz.rotas.dominio;

/** Uma entrega a ser feita. */
public record Parada(String id, String nome, Coordenada local, double pesoKg) {

    public Parada {
        if (pesoKg < 0) {
            throw new IllegalArgumentException("Peso negativo na parada " + id);
        }
    }
}
