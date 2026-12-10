package org.cuatrovientos.dam.psp.TaquillasCineV2;

import java.util.Random;

public class Taquilla implements Runnable {

	private String nombre;

	private ColaClientes colaClientes;

	private Cine cine;

	private Random rand = new Random();

	private long timestampInicio = 0;

	private long tiempoTotalVentas = 0;

	public Taquilla(String nombre) {
		super();
		this.nombre = nombre;
	}

	@Override
	public void run() {

		timestampInicio = System.currentTimeMillis();

		try {

			boolean taquillaAbierta = true;

			while (taquillaAbierta) {

				Cliente cliente = colaClientes.recuperarSiguienteCliente();

				if (cliente != null) {

					int tiempoVenta = rand.nextInt(
							Configuracion.TIEMPO_MAXIMO_VENTA_MILLIS - Configuracion.TIEMPO_MINIMO_VENTA_MILLIS + 1)
							+ Configuracion.TIEMPO_MINIMO_VENTA_MILLIS;

					logConTimestamp("Atendiendo a " + cliente);

					Thread.sleep(tiempoVenta);

					tiempoTotalVentas += tiempoVenta;

					boolean entradaVendida = cine.venderEntrada();

					if (entradaVendida) {

						colaClientes.finalizarAtencion(cliente);

						logConTimestamp("Entrada vendida a " + cliente);

					} else {

						logConTimestamp("No quedan entradas para " + cliente);
					}

				} else {

					Thread.sleep(Configuracion.ESPERA_TAQUILLA_MILLIS);
				}
			}

		} catch (InterruptedException generalException) {

			logConTimestamp("Se cierra la taquilla");

			Thread.currentThread().interrupt();
		}
	}

	public void asignarColaClientes(ColaClientes cola) {
		this.colaClientes = cola;
	}

	public void asignarCine(Cine cine) {
		this.cine = cine;
	}

	public long getTiempoTotalVentas() {
		return tiempoTotalVentas;
	}

	private void logConTimestamp(String log) {

		System.out.println("[" + Thread.currentThread().getName() + "][" + nombre + "]; Timestamp: "
				+ (System.currentTimeMillis() - timestampInicio) + ": " + log);
	}
}
