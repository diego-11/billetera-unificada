package com.billetera.agregador.integracion;

import com.billetera.agregador.entity.FormatoApi;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Formato B (Banco Pacífico): snake_case, saldo como texto "1.250.000,50",
 * fechas dd/MM/yyyy y valores positivos con naturaleza D (débito) / C (crédito).
 */
@Component
public class PacificoAdapter implements BancoAdapter {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final RestClient http;

    public PacificoAdapter(RestClient http) {
        this.http = http;
    }

    @Override
    public FormatoApi formato() {
        return FormatoApi.B;
    }

    @Override
    public CuentaExterna consultar(String urlBase, String numero) {
        JsonNode saldo = http.get().uri(urlBase + "/pacifico/saldo?cuenta={n}", numero)
                .retrieve().body(JsonNode.class);
        JsonNode respuesta = http.get().uri(urlBase + "/pacifico/movimientos?cuenta={n}", numero)
                .retrieve().body(JsonNode.class);

        List<MovimientoExterno> movimientos = new ArrayList<>();
        for (JsonNode m : respuesta.get("movimientos")) {
            BigDecimal valor = new BigDecimal(m.get("valor").asText()).setScale(2, RoundingMode.HALF_UP);
            if ("D".equals(m.get("naturaleza").asText())) {
                valor = valor.negate(); // débito = gasto
            }
            movimientos.add(new MovimientoExterno(m.get("ref").asText(),
                    LocalDate.parse(m.get("fecha").asText(), FECHA), m.get("concepto").asText(), valor));
        }
        return new CuentaExterna(saldo.get("numero_cuenta").asText(), saldo.get("tipo_producto").asText(),
                textoAPesos(saldo.get("saldo_disponible").asText()), movimientos);
    }

    /** "1.250.000,50" -> 1250000.50 */
    static BigDecimal textoAPesos(String texto) {
        String normal = texto.replace(".", "").replace(",", ".").trim();
        return new BigDecimal(normal).setScale(2, RoundingMode.HALF_UP);
    }
}
