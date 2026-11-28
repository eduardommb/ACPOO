package br.edu.cs.poo.ac.seguro.excecoes;

import java.util.ArrayList;
import java.util.List;

public class ExcecaoValidacaoDados extends Exception {

	private static final long serialVersionUID = 1L;

	private List<String> mensagens;

	public ExcecaoValidacaoDados() {
		this.mensagens = new ArrayList<>();
	}

	public List<String> getMensagens() {
		return mensagens;
	}
}
