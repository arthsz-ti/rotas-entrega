package io.github.arthsz.rotas.api;

import io.github.arthsz.rotas.api.Dtos.OtimizacaoRequest;
import io.github.arthsz.rotas.api.Dtos.ParadaDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Entregas fictícias espalhadas em torno de um depósito, sempre iguais para a mesma semente. */
public final class Exemplo {

    static final double LAT = -23.1857;
    static final double LNG = -46.8978;

    private static final String[] CLIENTES = {"Ana", "Bruno", "Carla", "Diego", "Elisa", "Fábio",
        "Gabi", "Hugo", "Isa", "João", "Karina", "Lucas", "Marina", "Nelson", "Olívia", "Paulo",
        "Renata", "Sérgio", "Tati", "Vítor", "Wagner", "Yara", "Zeca", "Alice", "Beto"};

    private Exemplo() {
    }

    public static OtimizacaoRequest gerar(int quantidade, int veiculos, double capacidadeKg, long semente) {
        Random rnd = new Random(semente);
        List<ParadaDto> paradas = new ArrayList<>();
        for (int i = 1; i <= quantidade; i++) {
            double lat = LAT + (rnd.nextDouble() - 0.5) * 0.07;
            double lng = LNG + (rnd.nextDouble() - 0.5) * 0.08;
            double peso = Math.round((2 + rnd.nextDouble() * 16) * 10) / 10.0;
            String nome = CLIENTES[(i - 1) % CLIENTES.length];
            paradas.add(new ParadaDto("E" + String.format("%02d", i), nome, lat, lng, peso));
        }
        return new OtimizacaoRequest(ServicoDeRotas.ponto(LAT, LNG), paradas, veiculos, capacidadeKg);
    }
}
