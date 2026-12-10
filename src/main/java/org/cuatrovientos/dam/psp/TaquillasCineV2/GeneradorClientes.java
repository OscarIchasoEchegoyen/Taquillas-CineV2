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

			while (!Thread.currentThread().isInterrupted()) {

				int cantidadClientes = rand
						.nextInt(Configuracion.MAXIMO_CLIENTES_MINUTO - Configuracion.MINIMO_CLIENTES_MINUTO + 1)
						+ Configuracion.MINIMO_CLIENTES_MINUTO;

				long tiempoEntreClientes = (60000 / cantidadClientes) / Configuracion.FACTOR_TIEMPO;

				for (int i = 0; i < cantidadClientes; i++) {

					if (Thread.currentThread().isInterrupted()) {
						break;
					}

					Cliente cliente = new Cliente(++numeroCliente);

					boolean introducido = colaClientes.agregarCliente(cliente);

					if (introducido) {

						logConTimestamp("Cliente entra en una cola: " + cliente);

					} else {

						logConTimestamp("Todas las colas estan llenas. " + cliente + " no puede entrar.");
					}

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
