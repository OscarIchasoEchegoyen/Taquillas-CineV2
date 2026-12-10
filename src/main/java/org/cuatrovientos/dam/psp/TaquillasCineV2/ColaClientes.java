package org.cuatrovientos.dam.psp.TaquillasCineV2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class ColaClientes {

	private String nombre;

	private List<List<Cliente>> colas;

	private List<Cliente> clientesRecibidos;
	private List<Cliente> clientesAtendidos;
	private List<Cliente> clientesRechazados;

	private Semaphore semaforoCola = new Semaphore(1);

	public ColaClientes(String nombre) {
		this.nombre = nombre;

		colas = new ArrayList<>();

		clientesRecibidos = new ArrayList<>();
		clientesAtendidos = new ArrayList<>();
		clientesRechazados = new ArrayList<>();

		for (int i = 0; i < Configuracion.NUMERO_COLAS; i++) {
			colas.add(new ArrayList<Cliente>());
		}
	}

	public boolean agregarCliente(Cliente cliente) throws InterruptedException {

		semaforoCola.acquire();

		try {

			clientesRecibidos.add(cliente);

			for (int i = 0; i < colas.size(); i++) {

				List<Cliente> cola = colas.get(i);

				if (cola.size() < Configuracion.MAXIMO_PERSONAS_COLA) {

					cola.add(cliente);

					return true;
				}
			}

			clientesRechazados.add(cliente);

			return false;

		} finally {
			semaforoCola.release();
		}
	}

	public Cliente recuperarSiguienteCliente(int numeroCola) throws InterruptedException {

		semaforoCola.acquire();

		try {

			List<Cliente> cola = colas.get(numeroCola);

			if (!cola.isEmpty()) {
				return cola.remove(0);
			}

			return null;

		} finally {
			semaforoCola.release();
		}
	}

	public void finalizarAtencion(Cliente cliente) throws InterruptedException {

		semaforoCola.acquire();

		try {
			clientesAtendidos.add(cliente);
		} finally {
			semaforoCola.release();
		}
	}

	public int getNumeroColas() {
		return colas.size();
	}

	public int getClientesRecibidos() throws InterruptedException {

		semaforoCola.acquire();

		try {
			return clientesRecibidos.size();
		} finally {
			semaforoCola.release();
		}
	}

	public int getClientesAtendidos() throws InterruptedException {

		semaforoCola.acquire();

		try {
			return clientesAtendidos.size();
		} finally {
			semaforoCola.release();
		}
	}

	public int getClientesRechazados() throws InterruptedException {

		semaforoCola.acquire();

		try {
			return clientesRechazados.size();
		} finally {
			semaforoCola.release();
		}
	}

	@Override
	public String toString() {

		String resultado = nombre + "\n";

		for (int i = 0; i < colas.size(); i++) {
			resultado += "Cola " + (i + 1) + ": " + colas.get(i).size() + " clientes\n";
		}

		return resultado;
	}
}
