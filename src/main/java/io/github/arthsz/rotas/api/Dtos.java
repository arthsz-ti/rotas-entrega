package io.github.arthsz.rotas.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Objetos de entrada e saída da API. */
public final class Dtos {

    private Dtos() {
    }

    public record PontoDto(
            @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
            @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng) {
    }

    public record ParadaDto(
            @NotBlank String id,
            String nome,
            @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
            @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng,
            @PositiveOrZero Double pesoKg) {

        public double pesoOuZero() {
            return pesoKg == null ? 0 : pesoKg;
        }
    }

    @Schema(description = "Depósito, entregas do dia e frota disponível")
    public record OtimizacaoRequest(
            @NotNull @Valid PontoDto deposito,
            @NotNull @Size(max = 300) List<@Valid ParadaDto> paradas,
            @Min(1) @Max(50) int veiculos,
            @Positive double capacidadeKg) {
    }

    public record ParadaNaRota(int ordem, String id, String nome, double lat, double lng,
                               double pesoKg, double kmDesdeAnterior) {
    }

    public record RotaDto(int veiculo, double distanciaKm, double cargaKg, double ocupacao,
                          List<ParadaNaRota> paradas) {
    }

    public record ResumoMetodo(String metodo, double distanciaKm, int rotas, double tempoMs,
                               double diferencaParaMelhor) {
    }

    public record OtimizacaoResponse(String metodo, double distanciaKm, double distanciaLinhaRetaKm,
                                     PontoDto deposito, List<RotaDto> rotas,
                                     List<ResumoMetodo> comparacao, List<String> avisos) {
    }
}
