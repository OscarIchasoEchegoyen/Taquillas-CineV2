package org.cuatrovientos.dam.psp.TaquillasCineV2;

public class Cliente {

	private int numeroCliente;

	public Cliente(int numeroCliente) {
		this.numeroCliente = numeroCliente;
	}

	public int getNumeroCliente() {
		return numeroCliente;
	}

	@Override
	public String toString() {
		return "Cliente [numeroCliente=" + numeroCliente + "]";
	}
}
