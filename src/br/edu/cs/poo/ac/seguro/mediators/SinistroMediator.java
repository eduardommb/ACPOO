package br.edu.cs.poo.ac.seguro.mediators;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;

public class SinistroMediator {

	private static SinistroMediator instancia;

	private VeiculoDAO daoVeiculo = new VeiculoDAO();
	private ApoliceDAO daoApolice = new ApoliceDAO();
	private SinistroDAO daoSinistro = new SinistroDAO();

	private SinistroMediator() {
	}

	public static SinistroMediator getInstancia() {
		if (instancia == null) {
			instancia = new SinistroMediator();
		}
		return instancia;
	}

	public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual) throws ExcecaoValidacaoDados {
		ExcecaoValidacaoDados excecao = new ExcecaoValidacaoDados();
		List<String> mensagens = excecao.getMensagens();

		if (dados == null) {
			mensagens.add("Dados do sinistro devem ser informados");
			throw excecao;
		}

		if (dados.getDataHoraSinistro() == null) {
			mensagens.add("Data/hora do sinistro deve ser informada");
		} else if (dataHoraAtual != null && !dados.getDataHoraSinistro().isBefore(dataHoraAtual)) {
			mensagens.add("Data/hora do sinistro deve ser menor que a data/hora atual");
		}

		Veiculo veiculo = null;
		if (StringUtils.ehNuloOuBranco(dados.getPlaca())) {
			mensagens.add("Placa do Veículo deve ser informada");
		} else {
			veiculo = daoVeiculo.buscar(dados.getPlaca());
			if (veiculo == null) {
				mensagens.add("Veículo não cadastrado");
			}
		}

		if (StringUtils.ehNuloOuBranco(dados.getUsuarioRegistro())) {
			mensagens.add("Usuário do registro de sinistro deve ser informado");
		}

		if (dados.getValorSinistro() <= 0) {
			mensagens.add("Valor do sinistro deve ser maior que zero");
		}

		TipoSinistro tipo = TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro());
		if (tipo == null) {
			mensagens.add("Código do tipo de sinistro inválido");
		}

		if (!mensagens.isEmpty()) {
			throw excecao;
		}

		Apolice apoliceVigente = buscarApoliceVigente(dados.getPlaca(), dados.getDataHoraSinistro().toLocalDate());
		if (apoliceVigente == null) {
			mensagens.add("Não existe apólice vigente para o veículo");
			throw excecao;
		}

		BigDecimal valorSinistro = new BigDecimal(dados.getValorSinistro());
		if (apoliceVigente.getValorMaximoSegurado() != null
				&& valorSinistro.compareTo(apoliceVigente.getValorMaximoSegurado()) > 0) {
			mensagens.add("Valor do sinistro não pode ultrapassar o valor máximo segurado constante na apólice");
			throw excecao;
		}

		int sequencial = calcularProximoSequencial(apoliceVigente.getNumero());
		String numeroSinistro = "S" + apoliceVigente.getNumero() + String.format("%03d", sequencial);

		Sinistro sinistro = new Sinistro(
				numeroSinistro,
				veiculo,
				dados.getDataHoraSinistro(),
				dataHoraAtual,
				dados.getUsuarioRegistro(),
				valorSinistro,
				tipo
		);
		sinistro.setNumeroApolice(apoliceVigente.getNumero());
		sinistro.setSequencial(sequencial);

		daoSinistro.incluir(sinistro);
		return numeroSinistro;
	}

	private Apolice buscarApoliceVigente(String placa, LocalDate dataSinistro) {
		Registro[] registros = daoApolice.buscarTodos();
		for (Registro reg : registros) {
			Apolice ap = (Apolice) reg;
			if (ap.getVeiculo() != null && placa.equals(ap.getVeiculo().getPlaca())) {
				LocalDate inicio = ap.getDataInicioVigencia();
				if (inicio != null) {
					LocalDate fim = inicio.plusYears(1);
					if (!dataSinistro.isBefore(inicio) && !dataSinistro.isAfter(fim)) {
						return ap;
					}
				}
			}
		}
		return null;
	}

	private int calcularProximoSequencial(String numeroApolice) {
		Registro[] registros = daoSinistro.buscarTodos();
		List<Sinistro> sinistrosDaApolice = new ArrayList<>();
		for (Registro reg : registros) {
			Sinistro sin = (Sinistro) reg;
			if (numeroApolice.equals(sin.getNumeroApolice())) {
				sinistrosDaApolice.add(sin);
			}
		}

		if (sinistrosDaApolice.isEmpty()) {
			return 1;
		}

		Collections.sort(sinistrosDaApolice, new ComparadorSinistroSequencial());
		return sinistrosDaApolice.get(sinistrosDaApolice.size() - 1).getSequencial() + 1;
	}
}
