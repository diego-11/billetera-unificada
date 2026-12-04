package com.billetera.agregador.integracion;

import com.billetera.agregador.entity.FormatoApi;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Formato C (CooperaCafé): una sola llamada, valores en centavos y fechas en milisegundos. */
@Component
public class CooperaAdapter implements BancoAdapter {

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private final RestClient http;

    public CooperaAdapter(RestClient http) {
        this.http = http;
    }

    @Override
    public FormatoApi formato() {
        return FormatoApi.C;
    }

    @Override
    public CuentaExterna consultar(String urlBase, String numero) {
        JsonNode estado = http.get().uri(urlBase + "/coop/socios/{n}/estado", numero)
                .retrieve().body(JsonNode.class);
        JsonNode cuenta = estado.get("cuenta");

        List<MovimientoExterno> movimientos = new ArrayList<>();
        for (JsonNode t : estado.get("transacciones")) {
            movimientos.add(new MovimientoExterno(
                    t.get("codigo").asText(),
                    Instant.ofEpochMilli(t.get("timestamp").asLong()).atZone(ZONA).toLocalDate(),
                    t.get("detalle").asText(),
                    centavos(t.get("valorCentavos").asLong())));
        }
        return new CuentaExterna(cuenta.get("num").asText(), cuenta.get("modalidad").asText(),
                centavos(cuenta.get("saldoCentavos").asLong()), movimientos);
    }

    /** 125000050 centavos -> 1250000.50 pesos */
    private static BigDecimal centavos(long valor) {
        return BigDecimal.valueOf(valor, 2);
    }
}
