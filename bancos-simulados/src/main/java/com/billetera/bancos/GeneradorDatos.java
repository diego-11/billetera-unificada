package com.billetera.bancos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Genera datos bancarios FICTICIOS pero deterministas: el mismo número de cuenta
 * siempre produce los mismos movimientos (la semilla sale del número de cuenta y del día).
 * Así cada sincronización devuelve datos coherentes sin necesitar base de datos.
 */
@Component
public class GeneradorDatos {

    public static final int DIAS_HISTORIAL = 60;

    /** Comercio genérico: descripción y rango de valor en pesos. */
    private record Comercio(String descripcion, int minimo, int maximo) {
    }

    private static final List<Comercio> GASTOS = List.of(
            new Comercio("COMPRA SUPERMERCADO", 40_000, 250_000),
            new Comercio("COMPRA TIENDA DE BARRIO", 5_000, 40_000),
            new Comercio("RESTAURANTE", 20_000, 90_000),
            new Comercio("DOMICILIO APP COMIDA", 25_000, 70_000),
            new Comercio("TAXI APP", 8_000, 35_000),
            new Comercio("RECARGA TRANSPORTE PUBLICO", 10_000, 50_000),
            new Comercio("ESTACION DE GASOLINA", 50_000, 150_000),
            new Comercio("PAGO SERVICIO ENERGIA", 90_000, 200_000),
            new Comercio("PAGO INTERNET HOGAR", 70_000, 120_000),
            new Comercio("SUSCRIPCION STREAMING", 20_000, 45_000),
            new Comercio("DROGUERIA", 10_000, 80_000),
            new Comercio("TIENDA DE ROPA", 60_000, 220_000),
            new Comercio("COMPRA EN LINEA", 30_000, 180_000),
            new Comercio("CINE", 15_000, 40_000),
            new Comercio("TRANSFERENCIA ENVIADA", 50_000, 300_000)
    );

    private final String codigoBanco;

    public GeneradorDatos(@Value("${banco.codigo}") String codigoBanco) {
        this.codigoBanco = codigoBanco;
    }

    /** Una cuenta válida tiene solo dígitos y entre 6 y 12 caracteres. */
    public boolean cuentaValida(String numero) {
        return numero != null && numero.matches("\\d{6,12}");
    }

    public String tipoCuenta(String numero) {
        return new Random(semilla(numero)).nextBoolean() ? "AHORROS" : "CORRIENTE";
    }

    /** Movimientos de los últimos 60 días. monto negativo = gasto, positivo = ingreso. */
    public List<Movimiento> movimientos(String numero) {
        long base = semilla(numero);
        int salario = 1_600_000 + new Random(base).nextInt(1_400_000) / 1000 * 1000;
        List<Movimiento> lista = new ArrayList<>();
        LocalDate hoy = LocalDate.now();

        for (int d = DIAS_HISTORIAL - 1; d >= 0; d--) {
            LocalDate fecha = hoy.minusDays(d);
            long epochDay = fecha.toEpochDay();
            Random r = new Random(base ^ (epochDay * 7919L));

            if (fecha.getDayOfMonth() == 1 || fecha.getDayOfMonth() == 15) {
                lista.add(new Movimiento(ref(numero, epochDay, 9), fecha, "PAGO NOMINA", salario / 2.0));
            }
            if (r.nextInt(10) == 0) {
                lista.add(new Movimiento(ref(numero, epochDay, 8), fecha, "TRANSFERENCIA RECIBIDA",
                        redondear(50_000 + r.nextInt(250_000))));
            }
            int cantidad = r.nextInt(3); // 0, 1 o 2 gastos al día
            for (int k = 0; k < cantidad; k++) {
                Comercio c = GASTOS.get(r.nextInt(GASTOS.size()));
                double valor = redondear(c.minimo() + r.nextInt(c.maximo() - c.minimo()));
                lista.add(new Movimiento(ref(numero, epochDay, k), fecha, c.descripcion(), -valor));
            }
        }
        return lista;
    }

    /** Saldo = saldo inicial (según la cuenta) + suma de movimientos del periodo. */
    public double saldo(String numero) {
        double saldoInicial = 800_000 + new Random(semilla(numero) * 31).nextInt(3_000_000);
        double total = saldoInicial + movimientos(numero).stream().mapToDouble(Movimiento::monto).sum();
        return Math.round(Math.max(total, 15_000) * 100) / 100.0;
    }

    private long semilla(String numero) {
        return (codigoBanco + ":" + numero).hashCode() * 1_000_003L;
    }

    private String ref(String numero, long epochDay, int k) {
        return codigoBanco + "-" + numero + "-" + epochDay + "-" + k;
    }

    private static double redondear(int valor) {
        return Math.round(valor / 100.0) * 100.0;
    }

    /** Movimiento en formato interno del simulador. */
    public record Movimiento(String referencia, LocalDate fecha, String descripcion, double monto) {
    }
}
