package io.github.arthsz.rotas.otimizacao;

import java.util.List;

/** Resultado de uma heurística: rotas (índices 1..n), distância total e tempo de cálculo. */
public record Solucao(String metodo, List<List<Integer>> rotas, double distanciaKm, double tempoMs) {

    public Solucao {
        rotas = rotas.stream().map(List::copyOf).toList();
    }
}
