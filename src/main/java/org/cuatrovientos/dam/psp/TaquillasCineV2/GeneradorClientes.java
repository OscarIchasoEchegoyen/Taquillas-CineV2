package org.cuatrovientos.dam.psp.TaquillasCineV2;

import java.util.Random;

public class GeneradorClientes implements Runnable {

	private ColaClientes colaClientes;

	private Random rand = new Random();

	private int numeroCliente = 0;

	private long timestampInicio = 0;

	public GeneradorClientes() {
		super();
	}

	@Override
	public void run() {

		timestampInicio = System.currentTimeMillis();

		try {

			boolean cineAbierto = true;

			while (cineAbierto) {

				int cantidadClientes = rand
						.nextInt(Configuracion.MAXIMO_CLIENTES_MINUTO - Configuracion.MINIMO_CLIENTES_MINUTO + 1)
						+ Configuracion.MINIMO_CLIENTES_MINUTO;

				long tiempoEntreClientes = (60000 / cantidadClientes) / Configuracion.FACTOR_TIEMPO;

				for (int i = 0; i < cantidadClientes; i++) {

					Cliente cliente = new Cliente(++numeroCliente);

					colaClientes.agregarCliente(cliente);

					logConTimestamp("Llega el cliente: " + cliente);

					Thread.sleep(tiempoEntreClientes);
				}
			}

		} catch (InterruptedException generalException) {

			logConTimestamp("Se detiene el generador de clientes");

			Thread.currentThread().interrupt();
		}
	}

	public void asignarColaClientes(ColaClientes cola) {
		this.colaClientes = cola;
	}

	public int getNumeroClientes() {
		return numeroCliente;
	}

	private void logConTimestamp(String log) {

		System.out.println("[" + Thread.currentThread().getName() + "][GENERADOR]; Timestamp: "
				+ (System.currentTimeMillis() - timestampInicio) + ": " + log);
	}
}
