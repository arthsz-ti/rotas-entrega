package io.github.arthsz.rotas.otimizacao;

import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/** Roda todas as heurísticas e devolve as soluções ordenadas da menor para a maior distância. */
@Service
public class Otimizador {

    private final List<Heuristica> heuristicas;

    public Otimizador() {
        this(List.of(
                new VizinhoMaisProximo(),
                new ComMelhoria2Opt(new VizinhoMaisProximo()),
                new EconomiasClarkeWright(),
                new ComMelhoria2Opt(new EconomiasClarkeWright())));
    }

    public Otimizador(List<Heuristica> heuristicas) {
        this.heuristicas = List.copyOf(heuristicas);
    }

    public List<Solucao> comparar(Problema problema) {
        if (problema.paradas().isEmpty()) {
            return List.of(new Solucao("Sem entregas", List.of(), 0, 0));
        }
        MatrizDistancias matriz = MatrizDistancias.de(problema);
        List<Solucao> solucoes = new ArrayList<>();
        for (Heuristica h : heuristicas) {
            long inicio = System.nanoTime();
            List<List<Integer>> rotas = h.resolver(problema, matriz);
            double ms = (System.nanoTime() - inicio) / 1_000_000.0;
            solucoes.add(new Solucao(h.nome(), rotas, matriz.distanciaTotal(rotas), ms));
        }
        // prefere a solução que cabe na frota; depois, a mais curta
        solucoes.sort(Comparator
                .comparing((Solucao s) -> s.rotas().size() > problema.veiculos())
                .thenComparingDouble(Solucao::distanciaKm));
        return solucoes;
    }
}
