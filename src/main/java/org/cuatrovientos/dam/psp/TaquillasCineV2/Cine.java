package org.cuatrovientos.dam.psp.TaquillasCineV2;

import java.util.concurrent.Semaphore;

public class Cine {

	private int entradasDisponibles;

	private int entradasVendidas = 0;

	private Semaphore semaforoEntradas = new Semaphore(1);

	public Cine() {
		this.entradasDisponibles = Configuracion.NUMERO_ASIENTOS;
	}

	public boolean venderEntrada() throws InterruptedException {

		boolean vendida = false;

		semaforoEntradas.acquire();

		try {

			if (entradasDisponibles > 0) {

				entradasDisponibles--;

				entradasVendidas++;

				vendida = true;
			}

		} finally {
			semaforoEntradas.release();
		}

		return vendida;
	}

	public int getEntradasVendidas() throws InterruptedException {

		semaforoEntradas.acquire();

		try {
			return entradasVendidas;
		} finally {
			semaforoEntradas.release();
		}
	}

	public int getEntradasDisponibles() throws InterruptedException {

		semaforoEntradas.acquire();

		try {
			return entradasDisponibles;
		} finally {
			semaforoEntradas.release();
		}
	}

	public int getClientesSinEntrada(int totalClientes) throws InterruptedException {

		return totalClientes - getEntradasVendidas();
	}

	public static void main(String[] args) {

		Thread hiloGenerador = null;

		Thread[] hilosTaquillas = new Thread[Configuracion.NUMERO_TAQUILLAS];

		try {

			Cine cine = new Cine();

			ColaClientes cola = new ColaClientes("ColaPrincipal");

			GeneradorClientes generador = new GeneradorClientes();

			generador.asignarColaClientes(cola);

			Taquilla[] taquillas = new Taquilla[Configuracion.NUMERO_TAQUILLAS];

			for (int i = 0; i < taquillas.length; i++) {

				taquillas[i] = new Taquilla("Taquilla_" + (i + 1));

				taquillas[i].asignarColaClientes(cola);
				taquillas[i].asignarCine(cine);

				hilosTaquillas[i] = new Thread(taquillas[i], "TAQUILLA_" + (i + 1));
				
				hilosTaquillas[i].start();
			}

			System.out.println("=== CINE ABIERTO ===");

			hiloGenerador = new Thread(generador, "GENERADOR");
			
			hiloGenerador.start();

			Thread.sleep(Configuracion.TIEMPO_APERTURA_MILLIS);

			hiloGenerador.interrupt();

			hiloGenerador.join();

			cerrarHilosPendientes(hilosTaquillas);

			for (Thread hilo : hilosTaquillas) {
				hilo.join();
			}

			System.out.println("\n===== RESULTADOS =====");

			int totalClientes = generador.getNumeroClientes();

			System.out.println("Clientes que llegaron: " + totalClientes);

			System.out.println("Entradas vendidas: " + cine.getEntradasVendidas());

			System.out.println("Clientes sin entrada: " + cine.getClientesSinEntrada(totalClientes));

			System.out.println("Entradas disponibles: " + cine.getEntradasDisponibles());

			long tiempoTotal = 0;

			for (Taquilla taquilla : taquillas) {
				tiempoTotal += taquilla.getTiempoTotalVentas();
			}

			System.out.println("Tiempo total dedicado a ventas: " + (tiempoTotal * Configuracion.FACTOR_TIEMPO / 1000)
					+ " segundos");
			
			System.out.println("======================");

		} catch (Exception generalException) {

			System.err.println("Error en el cine: " + generalException.getMessage());

			generalException.printStackTrace();

			cerrarHilosPendientes(hiloGenerador);

			cerrarHilosPendientes(hilosTaquillas);
		}
	}

	private static void cerrarHilosPendientes(Thread... hilos) {

		for (Thread hilo : hilos) {

			if (hilo != null && hilo.isAlive()) {
				hilo.interrupt();
			}
		}
	}
}
