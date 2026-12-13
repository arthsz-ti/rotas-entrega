package io.github.arthsz.rotas.otimizacao;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.arthsz.rotas.dominio.Coordenada;
import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Parada;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HeuristicasTest {

    private static final Coordenada CENTRO = new Coordenada(-23.18, -46.89);

    private static Problema aleatorio(int n, int veiculos, double capacidade, long semente) {
        Random r = new Random(semente);
        List<Parada> paradas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            paradas.add(new Parada("P" + i, "P" + i,
                    new Coordenada(CENTRO.lat() + (r.nextDouble() - .5) * .08,
                            CENTRO.lng() + (r.nextDouble() - .5) * .08),
                    1 + r.nextInt(15)));
        }
        return new Problema(CENTRO, paradas, veiculos, capacidade);
    }

    private static void validar(Problema p, List<List<Integer>> rotas) {
        Set<Integer> vistos = new HashSet<>();
        for (List<Integer> rota : rotas) {
            double carga = rota.stream().mapToDouble(p::peso).sum();
            assertThat(carga).isLessThanOrEqualTo(p.capacidadeKg() + 1e-9);
            for (int idx : rota) {
                assertThat(vistos.add(idx)).as("parada %d visitada duas vezes", idx).isTrue();
            }
        }
        assertThat(vistos).containsExactlyInAnyOrderElementsOf(
                IntStream.rangeClosed(1, p.paradas().size()).boxed().toList());
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 42, 2026})
    void todasAsHeuristicasVisitamTudoUmaVezSemEstourarCapacidade(long semente) {
        Problema p = aleatorio(40, 3, 90, semente);
        MatrizDistancias m = MatrizDistancias.de(p);
        for (Heuristica h : List.of(new VizinhoMaisProximo(), new EconomiasClarkeWright(),
                new ComMelhoria2Opt(new VizinhoMaisProximo()),
                new ComMelhoria2Opt(new EconomiasClarkeWright()))) {
            validar(p, h.resolver(p, m));
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {5, 6, 7, 8})
    void doisOptNuncaPiora(long semente) {
        Problema p = aleatorio(30, 1, 10_000, semente);
        MatrizDistancias m = MatrizDistancias.de(p);
        List<Integer> rota = new VizinhoMaisProximo().resolver(p, m).get(0);
        List<Integer> melhorada = DoisOpt.melhorar(rota, m);
        assertThat(m.distancia(melhorada)).isLessThanOrEqualTo(m.distancia(rota) + 1e-9);
        assertThat(melhorada).containsExactlyInAnyOrderElementsOf(rota);
    }

    @Test
    void doisOptDesfazCruzamento() {
        // depósito (0) e quatro pontos nos cantos de um quadrado de lado 1
        // 0=(0,0) 1=(0,1) 2=(1,1) 3=(1,0): rota cruzada 1→3→2 deve virar 1→2→3
        double[][] pts = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        double[][] d = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                d[i][j] = Math.hypot(pts[i][0] - pts[j][0], pts[i][1] - pts[j][1]);
            }
        }
        MatrizDistancias m = MatrizDistancias.de(d);
        List<Integer> cruzada = List.of(1, 3, 2);
        List<Integer> melhor = DoisOpt.melhorar(cruzada, m);
        assertThat(m.distancia(melhor)).isEqualTo(4.0, org.assertj.core.data.Offset.offset(1e-9));
    }

    @Test
    void economiasJuntamParadasProximasNaMesmaRota() {
        // dois grupos em lados opostos do depósito, um veículo por grupo
        List<Parada> paradas = List.of(
                new Parada("L1", "L1", new Coordenada(-23.18, -46.95), 10),
                new Parada("L2", "L2", new Coordenada(-23.181, -46.951), 10),
                new Parada("O1", "O1", new Coordenada(-23.18, -46.83), 10),
                new Parada("O2", "O2", new Coordenada(-23.181, -46.831), 10));
        Problema p = new Problema(CENTRO, paradas, 2, 20);
        List<List<Integer>> rotas = new EconomiasClarkeWright().resolver(p, MatrizDistancias.de(p));
        assertThat(rotas).hasSize(2);
        assertThat(rotas).anySatisfy(r -> assertThat(r).containsExactlyInAnyOrder(1, 2));
        assertThat(rotas).anySatisfy(r -> assertThat(r).containsExactlyInAnyOrder(3, 4));
    }

    @Test
    void capacidadePequenaGeraMaisRotas() {
        Problema p = aleatorio(20, 1, 20, 9);
        List<List<Integer>> rotas = new VizinhoMaisProximo().resolver(p, MatrizDistancias.de(p));
        assertThat(rotas.size()).isGreaterThan(1);
        validar(p, rotas);
    }

    @Test
    void otimizadorOrdenaDaMenorParaAMaiorDistancia() {
        List<Solucao> s = new Otimizador().comparar(aleatorio(35, 3, 100, 11));
        assertThat(s).hasSize(4);
        for (int i = 0; i + 1 < s.size(); i++) {
            if (s.get(i).rotas().size() <= 3 && s.get(i + 1).rotas().size() <= 3) {
                assertThat(s.get(i).distanciaKm()).isLessThanOrEqualTo(s.get(i + 1).distanciaKm());
            }
        }
        assertThat(s.get(0).metodo()).isNotEqualTo("Vizinho mais próximo");
    }

    @Test
    void semParadas() {
        Problema p = new Problema(CENTRO, List.of(), 1, 10);
        assertThat(new Otimizador().comparar(p).get(0).distanciaKm()).isZero();
    }
}
