package io.github.arthsz.rotas.dominio;

import java.util.List;

/**
 * Distâncias entre todos os pontos. O índice 0 é o depósito; 1..n são as paradas.
 *
 * <p>Sem um serviço de mapas, a distância real pelas ruas é estimada multiplicando a
 * linha reta por um fator de sinuosidade (1,3 é um valor comum para áreas urbanas).
 */
public final class MatrizDistancias {

    public static final double FATOR_URBANO = 1.3;

    private final double[][] km;

    private MatrizDistancias(double[][] km) {
        this.km = km;
    }

    public static MatrizDistancias de(Problema problema) {
        return de(problema, FATOR_URBANO);
    }

    public static MatrizDistancias de(Problema problema, double fator) {
        List<Coordenada> pontos = new java.util.ArrayList<>();
        pontos.add(problema.deposito());
        problema.paradas().forEach(p -> pontos.add(p.local()));
        int n = pontos.size();
        double[][] km = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double d = pontos.get(i).distanciaKm(pontos.get(j)) * fator;
                km[i][j] = d;
                km[j][i] = d;
            }
        }
        return new MatrizDistancias(km);
    }

    /** Para testes e para quem já tem a matriz real (ex.: de um serviço de mapas). */
    public static MatrizDistancias de(double[][] km) {
        int n = km.length;
        double[][] copia = new double[n][];
        for (int i = 0; i < n; i++) {
            if (km[i].length != n) {
                throw new IllegalArgumentException("A matriz precisa ser quadrada.");
            }
            copia[i] = km[i].clone();
        }
        return new MatrizDistancias(copia);
    }

    public double km(int de, int para) {
        return km[de][para];
    }

    public int tamanho() {
        return km.length;
    }

    /** Distância de uma rota que sai e volta ao depósito. */
    public double distancia(List<Integer> rota) {
        if (rota.isEmpty()) {
            return 0;
        }
        double total = km(0, rota.get(0));
        for (int i = 0; i + 1 < rota.size(); i++) {
            total += km(rota.get(i), rota.get(i + 1));
        }
        return total + km(rota.get(rota.size() - 1), 0);
    }

    public double distanciaTotal(List<List<Integer>> rotas) {
        return rotas.stream().mapToDouble(this::distancia).sum();
    }
}
