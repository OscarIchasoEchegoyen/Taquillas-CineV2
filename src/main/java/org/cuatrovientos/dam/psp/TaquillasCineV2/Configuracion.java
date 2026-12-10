package org.cuatrovientos.dam.psp.TaquillasCineV2;

import java.time.Duration;

public final class Configuracion {

	private static final int FACTOR_ACELERACION = 1000;

	public static final int NUMERO_ASIENTOS = 200;
	public static final int NUMERO_TAQUILLAS = 2;

	public static final int NUMERO_COLAS = 4;
	public static final int MAXIMO_PERSONAS_COLA = 10;

	public static final long TIEMPO_APERTURA_MILLIS = Duration.ofMinutes(30).toMillis() / FACTOR_ACELERACION;

	public static final int TIEMPO_MINIMO_VENTA_MILLIS = 20000 / FACTOR_ACELERACION;
	public static final int TIEMPO_MAXIMO_VENTA_MILLIS = 30000 / FACTOR_ACELERACION;

	public static final int MINIMO_CLIENTES_MINUTO = 10;
	public static final int MAXIMO_CLIENTES_MINUTO = 15;

	public static final int FACTOR_TIEMPO = FACTOR_ACELERACION;
	public static final int ESPERA_TAQUILLA_MILLIS = 1;
}
