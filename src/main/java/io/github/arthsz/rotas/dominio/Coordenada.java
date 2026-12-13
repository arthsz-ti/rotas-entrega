package io.github.arthsz.rotas.dominio;

/** Ponto geográfico em graus decimais. */
public record Coordenada(double lat, double lng) {

    private static final double RAIO_TERRA_KM = 6371.0088;

    public Coordenada {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new IllegalArgumentException("Coordenada fora do intervalo: " + lat + ", " + lng);
        }
    }

    /** Distância em linha reta pela fórmula de haversine. */
    public double distanciaKm(Coordenada outra) {
        double dLat = Math.toRadians(outra.lat - lat);
        double dLng = Math.toRadians(outra.lng - lng);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(outra.lat))
                * Math.pow(Math.sin(dLng / 2), 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.min(1, Math.sqrt(a)));
    }
}
