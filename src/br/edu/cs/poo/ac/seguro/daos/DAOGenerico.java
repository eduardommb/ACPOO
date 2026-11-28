package br.edu.cs.poo.ac.seguro.daos;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Comparator;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;
import br.edu.cs.poo.ac.seguro.entidades.Registro;

public abstract class DAOGenerico<T extends Registro> {
	private CadastroObjetos cadastro;

	public DAOGenerico() {
		cadastro = new CadastroObjetos(getClasseEntidade());
	}

	public abstract Class getClasseEntidade();

	@SuppressWarnings("unchecked")
	public T buscar(String id) {
		return (T) cadastro.buscar(id);
	}

	public boolean incluir(T reg) {
		if (buscar(reg.getIdUnico()) != null) {
			return false;
		} else {
			cadastro.incluir(reg, reg.getIdUnico());
			return true;
		}
	}

	public boolean alterar(T reg) {
		if (buscar(reg.getIdUnico()) == null) {
			return false;
		} else {
			cadastro.alterar(reg, reg.getIdUnico());
			return true;
		}
	}

	public boolean excluir(String id) {
		if (buscar(id) == null) {
			return false;
		} else {
			cadastro.excluir(id);
			return true;
		}
	}

	public Registro[] buscarTodos() {
		Serializable[] rets = cadastro.buscarTodos();
		Registro[] registros = new Registro[rets.length];
		for (int i = 0; i < rets.length; i++) {
			registros[i] = (Registro) rets[i];
		}
		Arrays.sort(registros, Comparator.comparing(Registro::getIdUnico, Comparator.nullsLast(Comparator.naturalOrder())));
		return registros;
	}
}
