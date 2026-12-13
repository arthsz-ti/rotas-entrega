package io.github.arthsz.rotas.api;

import io.github.arthsz.rotas.api.Dtos.OtimizacaoRequest;
import io.github.arthsz.rotas.api.Dtos.OtimizacaoResponse;
import io.github.arthsz.rotas.api.Dtos.ParadaDto;
import io.github.arthsz.rotas.api.Dtos.ParadaNaRota;
import io.github.arthsz.rotas.api.Dtos.PontoDto;
import io.github.arthsz.rotas.api.Dtos.ResumoMetodo;
import io.github.arthsz.rotas.api.Dtos.RotaDto;
import io.github.arthsz.rotas.dominio.Coordenada;
import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Parada;
import io.github.arthsz.rotas.dominio.Problema;
import io.github.arthsz.rotas.otimizacao.Otimizador;
import io.github.arthsz.rotas.otimizacao.Solucao;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Converte a requisição em problema, otimiza e monta a resposta. */
@Service
public class ServicoDeRotas {

    private final Otimizador otimizador;

    public ServicoDeRotas(Otimizador otimizador) {
        this.otimizador = otimizador;
    }

    public OtimizacaoResponse otimizar(OtimizacaoRequest req) {
        Problema problema = paraProblema(req);
        List<String> avisos = new ArrayList<>();
        double capacidadeFrota = req.veiculos() * req.capacidadeKg();
        if (problema.pesoTotal() > capacidadeFrota) {
            avisos.add(String.format(
                    "A carga total (%.1f kg) passa da capacidade da frota (%.1f kg): "
                            + "serão necessárias viagens extras.", problema.pesoTotal(), capacidadeFrota));
        }

        List<Solucao> solucoes = otimizador.comparar(problema);
        Solucao melhor = solucoes.get(0);
        if (melhor.rotas().size() > req.veiculos()) {
            avisos.add("A melhor solução usa " + melhor.rotas().size() + " rotas para "
                    + req.veiculos() + " veículo(s): algum veículo fará mais de uma viagem.");
        }

        MatrizDistancias linhaReta = MatrizDistancias.de(problema, 1.0);
        double retaKm = linhaReta.distanciaTotal(melhor.rotas());
        MatrizDistancias matriz = MatrizDistancias.de(problema);

        List<RotaDto> rotas = new ArrayList<>();
        int veiculo = 1;
        for (List<Integer> rota : melhor.rotas()) {
            rotas.add(montarRota(veiculo++, rota, problema, matriz));
        }
        List<ResumoMetodo> comparacao = solucoes.stream()
                .map(s -> new ResumoMetodo(s.metodo(), arred(s.distanciaKm()), s.rotas().size(),
                        arred(s.tempoMs()), melhor.distanciaKm() == 0 ? 0
                        : arred((s.distanciaKm() / melhor.distanciaKm() - 1) * 100)))
                .toList();

        return new OtimizacaoResponse(melhor.metodo(), arred(melhor.distanciaKm()), arred(retaKm),
                req.deposito(), rotas, comparacao, avisos);
    }

    private static Problema paraProblema(OtimizacaoRequest req) {
        Set<String> ids = new HashSet<>();
        List<Parada> paradas = new ArrayList<>();
        for (ParadaDto p : req.paradas()) {
            if (!ids.add(p.id())) {
                throw new IllegalArgumentException("Parada repetida: " + p.id());
            }
            paradas.add(new Parada(p.id(), p.nome() == null ? p.id() : p.nome(),
                    new Coordenada(p.lat(), p.lng()), p.pesoOuZero()));
        }
        return new Problema(new Coordenada(req.deposito().lat(), req.deposito().lng()), paradas,
                req.veiculos(), req.capacidadeKg());
    }

    private static RotaDto montarRota(int veiculo, List<Integer> rota, Problema problema,
                                      MatrizDistancias m) {
        List<ParadaNaRota> paradas = new ArrayList<>();
        int anterior = 0;
        double carga = 0;
        for (int i = 0; i < rota.size(); i++) {
            int idx = rota.get(i);
            Parada p = problema.paradas().get(idx - 1);
            paradas.add(new ParadaNaRota(i + 1, p.id(), p.nome(), p.local().lat(), p.local().lng(),
                    p.pesoKg(), arred(m.km(anterior, idx))));
            carga += p.pesoKg();
            anterior = idx;
        }
        return new RotaDto(veiculo, arred(m.distancia(rota)), arred(carga),
                arred(carga / problema.capacidadeKg()), paradas);
    }

    static double arred(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public static PontoDto ponto(double lat, double lng) {
        return new PontoDto(lat, lng);
    }
}
