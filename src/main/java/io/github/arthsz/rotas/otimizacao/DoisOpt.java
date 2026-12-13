package io.github.arthsz.rotas.otimizacao;

import io.github.arthsz.rotas.dominio.MatrizDistancias;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Busca local 2-opt: troca dois trechos da rota invertendo o pedaço entre eles sempre que
 * isso encurta o caminho. Na prática, desfaz os "cruzamentos" que aparecem no mapa.
 * Repete até não haver mais melhora (ótimo local).
 */
public final class DoisOpt {

    private static final double EPS = 1e-9;

    private DoisOpt() {
    }

    public static List<Integer> melhorar(List<Integer> rota, MatrizDistancias m) {
        // trabalha com o depósito nas duas pontas: [0, a, b, ..., z, 0]
        List<Integer> caminho = new ArrayList<>(rota.size() + 2);
        caminho.add(0);
        caminho.addAll(rota);
        caminho.add(0);

        boolean melhorou = true;
        while (melhorou) {
            melhorou = false;
            for (int i = 1; i < caminho.size() - 2; i++) {
                for (int k = i + 1; k < caminho.size() - 1; k++) {
                    int a = caminho.get(i - 1);
                    int b = caminho.get(i);
                    int c = caminho.get(k);
                    int d = caminho.get(k + 1);
                    double delta = m.km(a, c) + m.km(b, d) - m.km(a, b) - m.km(c, d);
                    if (delta < -EPS) {
                        Collections.reverse(caminho.subList(i, k + 1));
                        melhorou = true;
                    }
                }
            }
        }
        return new ArrayList<>(caminho.subList(1, caminho.size() - 1));
    }

    public static List<List<Integer>> melhorarTodas(List<List<Integer>> rotas, MatrizDistancias m) {
        return rotas.stream().map(r -> melhorar(r, m)).toList();
    }
}
