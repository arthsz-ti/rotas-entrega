package io.github.arthsz.rotas.api;

import io.github.arthsz.rotas.api.Dtos.OtimizacaoRequest;
import io.github.arthsz.rotas.api.Dtos.OtimizacaoResponse;
import io.github.arthsz.rotas.repoe.ClienteRepoe;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/rotas")
@Tag(name = "Rotas", description = "Otimização de rotas de entrega")
public class RotasController {

    private final ServicoDeRotas servico;
    private final ClienteRepoe repoe;

    public RotasController(ServicoDeRotas servico, ClienteRepoe repoe) {
        this.servico = servico;
        this.repoe = repoe;
    }

    @PostMapping("/otimizar")
    @Operation(summary = "Calcula as rotas e compara as heurísticas")
    public OtimizacaoResponse otimizar(@Valid @RequestBody OtimizacaoRequest req) {
        return servico.otimizar(req);
    }

    @GetMapping("/exemplo")
    @Operation(summary = "Gera uma requisição de exemplo com entregas fictícias")
    public OtimizacaoRequest exemplo(
            @RequestParam(defaultValue = "25") @Min(1) @Max(300) int paradas,
            @RequestParam(defaultValue = "3") @Min(1) @Max(50) int veiculos,
            @RequestParam(defaultValue = "120") @Positive double capacidadeKg,
            @RequestParam(defaultValue = "7") long semente) {
        return Exemplo.gerar(paradas, veiculos, capacidadeKg, semente);
    }

    @GetMapping("/repoe")
    @Operation(summary = "Busca as entregas pendentes do dia no Repõe e otimiza")
    public OtimizacaoResponse doRepoe(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(defaultValue = "2") @Min(1) @Max(50) int veiculos,
            @RequestParam(defaultValue = "120") @Positive double capacidadeKg) {
        LocalDate dia = data == null ? LocalDate.now() : data;
        return servico.otimizar(repoe.requisicaoDoDia(dia, veiculos, capacidadeKg));
    }
}
