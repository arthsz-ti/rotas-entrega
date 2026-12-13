package io.github.arthsz.rotas.otimizacao;

import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Algoritmo das economias de Clarke e Wright (1964).
 *
 * <p>Começa com uma rota por parada (depósito → i → depósito). Juntar as rotas de i e j
 * economiza {@code s(i,j) = d(0,i) + d(0,j) − d(i,j)}. As economias são aplicadas da
 * maior para a menor, sempre que i e j estão na ponta de rotas diferentes e a carga somada
 * cabe no veículo. É a heurística clássica para roteamento com vários veículos.
 */
public final class EconomiasClarkeWright implements Heuristica {

    private record Economia(int i, int j, double valor) {
    }

    @Override
    public String nome() {
        return "Economias (Clarke-Wright)";
    }

    @Override
    public List<List<Integer>> resolver(Problema problema, MatrizDistancias matriz) {
        int n = problema.paradas().size();
        List<List<Integer>> rotaDe = new ArrayList<>(Collections.nCopies(n + 1, null));
        double[] cargaDe = new double[n + 1];
        for (int i = 1; i <= n; i++) {
            List<Integer> rota = new ArrayList<>(List.of(i));
            rotaDe.set(i, rota);
            cargaDe[i] = problema.peso(i);
        }

        List<Economia> economias = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            for (int j = i + 1; j <= n; j++) {
                double s = matriz.km(0, i) + matriz.km(0, j) - matriz.km(i, j);
                if (s > 0) {
                    economias.add(new Economia(i, j, s));
                }
            }
        }
        economias.sort(Comparator.comparingDouble(Economia::valor).reversed());

        for (Economia e : economias) {
            List<Integer> ri = rotaDe.get(e.i());
            List<Integer> rj = rotaDe.get(e.j());
            if (ri == rj) {
                continue;
            }
            double carga = cargaDe[ri.get(0)] + cargaDe[rj.get(0)];
            if (carga > problema.capacidadeKg() + 1e-9) {
                continue;
            }
            List<Integer> unida = juntar(ri, rj, e.i(), e.j());
            if (unida == null) {
                continue;
            }
            for (int p : unida) {
                rotaDe.set(p, unida);
                cargaDe[p] = carga;
            }
        }

        List<List<Integer>> rotas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            List<Integer> r = rotaDe.get(i);
            if (rotas.stream().noneMatch(x -> x == r)) {
                rotas.add(r);
            }
        }
        return rotas;
    }

    /** Junta as rotas se i e j forem pontas; devolve null se não for possível. */
    private static List<Integer> juntar(List<Integer> ri, List<Integer> rj, int i, int j) {
        boolean iFim = ri.get(ri.size() - 1) == i;
        boolean iInicio = ri.get(0) == i;
        boolean jInicio = rj.get(0) == j;
        boolean jFim = rj.get(rj.size() - 1) == j;

        List<Integer> a;
        List<Integer> b;
        if (iFim && jInicio) {
            a = ri;
            b = rj;
        } else if (jFim && iInicio) {
            a = rj;
            b = ri;
        } else if (iFim && jFim) {
            a = ri;
            b = reverso(rj);
        } else if (iInicio && jInicio) {
            a = reverso(ri);
            b = rj;
        } else {
            return null;
        }
        List<Integer> unida = new ArrayList<>(a);
        unida.addAll(b);
        return unida;
    }

    private static List<Integer> reverso(List<Integer> rota) {
        List<Integer> copia = new ArrayList<>(rota);
        Collections.reverse(copia);
        return copia;
    }
}
