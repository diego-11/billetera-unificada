package com.billetera.agregador.integracion;

import com.billetera.agregador.entity.FormatoApi;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Formato A (Banco Andino): JSON en inglés, montos con signo, fechas ISO. */
@Component
public class AndinoAdapter implements BancoAdapter {

    private final RestClient http;

    public AndinoAdapter(RestClient http) {
        this.http = http;
    }

    @Override
    public FormatoApi formato() {
        return FormatoApi.A;
    }

    @Override
    public CuentaExterna consultar(String urlBase, String numero) {
        JsonNode cuenta = http.get().uri(urlBase + "/api/v1/accounts/{n}", numero)
                .retrieve().body(JsonNode.class);
        JsonNode transacciones = http.get().uri(urlBase + "/api/v1/accounts/{n}/transactions", numero)
                .retrieve().body(JsonNode.class);

        List<MovimientoExterno> movimientos = new ArrayList<>();
        for (JsonNode t : transacciones) {
            movimientos.add(new MovimientoExterno(
                    t.get("id").asText(),
                    LocalDate.parse(t.get("date").asText()),
                    t.get("description").asText(),
                    dinero(t.get("amount").asText())));
        }
        return new CuentaExterna(cuenta.get("accountNumber").asText(), cuenta.get("accountType").asText(),
                dinero(cuenta.get("balance").asText()), movimientos);
    }

    private static BigDecimal dinero(String valor) {
        return new BigDecimal(valor).setScale(2, RoundingMode.HALF_UP);
    }
}
