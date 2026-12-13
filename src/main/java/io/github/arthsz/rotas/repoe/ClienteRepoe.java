package io.github.arthsz.rotas.repoe;

import io.github.arthsz.rotas.api.Dtos.OtimizacaoRequest;
import io.github.arthsz.rotas.api.Dtos.ParadaDto;
import io.github.arthsz.rotas.api.ServicoDeRotas;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Lê as entregas pendentes do dia na API do Repõe. */
@Component
public class ClienteRepoe {

    /** Formato devolvido por GET /api/entregas/ do Repõe. */
    public record EntregaRepoe(long id, String cliente, String endereco, double latitude,
                               double longitude, Double peso_kg, String status) {
    }

    private final RestClient http;
    private final RepoeProperties props;

    public ClienteRepoe(RestClient.Builder builder, RepoeProperties props) {
        this.props = props;
        RestClient.Builder b = builder.baseUrl(props.url() == null ? "http://localhost:8000" : props.url());
        if (props.token() != null && !props.token().isBlank()) {
            b.defaultHeader(HttpHeaders.AUTHORIZATION, "Token " + props.token());
        }
        this.http = b.build();
    }

    public List<EntregaRepoe> entregasPendentes(LocalDate dia) {
        try {
            EntregaRepoe[] resposta = http.get()
                    .uri(u -> u.path("/api/entregas/")
                            .queryParam("data", dia)
                            .queryParam("status", "pendente")
                            .build())
                    .retrieve()
                    .body(EntregaRepoe[].class);
            return resposta == null ? List.of() : List.of(resposta);
        } catch (RestClientException e) {
            throw new RepoeIndisponivelException(
                    "Não foi possível buscar as entregas no Repõe (" + props.url() + "): "
                            + e.getMessage(), e);
        }
    }

    public OtimizacaoRequest requisicaoDoDia(LocalDate dia, int veiculos, double capacidadeKg) {
        List<ParadaDto> paradas = entregasPendentes(dia).stream()
                .map(e -> new ParadaDto("#" + e.id(), e.cliente() + " · " + e.endereco(),
                        e.latitude(), e.longitude(), e.peso_kg() == null ? 0 : e.peso_kg()))
                .toList();
        return new OtimizacaoRequest(ServicoDeRotas.ponto(props.depositoLat(), props.depositoLng()),
                paradas, veiculos, capacidadeKg);
    }
}
