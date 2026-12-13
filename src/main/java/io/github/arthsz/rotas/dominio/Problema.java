package io.github.arthsz.rotas.dominio;

import java.util.List;

/**
 * Problema de roteamento com capacidade (CVRP): sair do depósito, visitar todas as
 * paradas uma vez e voltar, sem passar da capacidade de cada veículo.
 */
public record Problema(Coordenada deposito, List<Parada> paradas, int veiculos, double capacidadeKg) {

    public Problema {
        paradas = List.copyOf(paradas);
        if (veiculos < 1) {
            throw new IllegalArgumentException("É preciso ao menos um veículo.");
        }
        if (capacidadeKg <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser positiva.");
        }
        for (Parada p : paradas) {
            if (p.pesoKg() > capacidadeKg) {
                throw new IllegalArgumentException(
                        "A parada " + p.id() + " (" + p.pesoKg() + " kg) não cabe em nenhum veículo.");
            }
        }
    }

    public double pesoTotal() {
        return paradas.stream().mapToDouble(Parada::pesoKg).sum();
    }

    /** Peso da parada pelo índice da matriz (1..n; 0 é o depósito). */
    public double peso(int indice) {
        return indice == 0 ? 0 : paradas.get(indice - 1).pesoKg();
    }
}
