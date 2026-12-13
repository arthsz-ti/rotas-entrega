package io.github.arthsz.rotas.otimizacao;

import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.ArrayList;
import java.util.List;

/**
 * Vizinho mais próximo com capacidade: de onde está, vai para a parada mais perto que
 * ainda cabe no veículo. Quando nada mais cabe, volta ao depósito e começa outra rota.
 *
 * <p>Rápido (O(n²)) e intuitivo, mas costuma deixar a "volta" para o fim e gerar cruzamentos.
 */
public final class VizinhoMaisProximo implements Heuristica {

    @Override
    public String nome() {
        return "Vizinho mais próximo";
    }

    @Override
    public List<List<Integer>> resolver(Problema problema, MatrizDistancias matriz) {
        int n = problema.paradas().size();
        boolean[] visitada = new boolean[n + 1];
        List<List<Integer>> rotas = new ArrayList<>();
        int restantes = n;

        while (restantes > 0) {
            List<Integer> rota = new ArrayList<>();
            double carga = 0;
            int atual = 0;
            while (true) {
                int melhor = -1;
                double melhorDist = Double.MAX_VALUE;
                for (int j = 1; j <= n; j++) {
                    if (!visitada[j] && carga + problema.peso(j) <= problema.capacidadeKg() + 1e-9) {
                        double d = matriz.km(atual, j);
                        if (d < melhorDist) {
                            melhorDist = d;
                            melhor = j;
                        }
                    }
                }
                if (melhor == -1) {
                    break;
                }
                visitada[melhor] = true;
                carga += problema.peso(melhor);
                rota.add(melhor);
                atual = melhor;
                restantes--;
            }
            rotas.add(rota);
        }
        return rotas;
    }
}
