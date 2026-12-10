package org.cuatrovientos.dam.psp.TaquillasCineV2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class ColaClientes {

	private String nombre;

	private List<Cliente> clientesRecibidos;
	private List<Cliente> clientesEncolados;
	private List<Cliente> clientesAtendidos;

	private Semaphore semaforoCola = new Semaphore(1);

	public ColaClientes(String nombre) {
		this.nombre = nombre;
		this.clientesRecibidos = new ArrayList<>();
		this.clientesEncolados = new ArrayList<>();
		this.clientesAtendidos = new ArrayList<>();
	}

	public void agregarCliente(Cliente cliente) throws InterruptedException {

		semaforoCola.acquire();

		try {
			clientesRecibidos.add(cliente);
			clientesEncolados.add(cliente);
		} finally {
			semaforoCola.release();
		}
	}

	public Cliente recuperarSiguienteCliente() throws InterruptedException {

		Cliente cliente = null;

		semaforoCola.acquire();

		try {

			if (!clientesEncolados.isEmpty()) {

				cliente = clientesEncolados.remove(0);
			}

		} finally {
			semaforoCola.release();
		}

		return cliente;
	}

	public void finalizarAtencion(Cliente cliente) throws InterruptedException {

		semaforoCola.acquire();

		try {
			clientesAtendidos.add(cliente);
		} finally {
			semaforoCola.release();
		}
	}

	@Override
	public String toString() {

		return "ColaClientes [nombre=" + nombre + ", clientesRecibidos=" + clientesRecibidos.size()
				+ ", clientesEncolados=" + clientesEncolados.size() + ", clientesAtendidos=" + clientesAtendidos.size()
				+ "]";
	}
}
