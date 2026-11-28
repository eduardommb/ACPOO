package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;
import br.edu.cs.poo.ac.seguro.mediators.DadosSinistro;
import br.edu.cs.poo.ac.seguro.mediators.SinistroMediator;
import br.edu.cs.poo.ac.seguro.mediators.StringUtils;

public class TelaSinistro extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	// Atributo do Mediator e DAOs auxiliares (Requisito 4)
	private SinistroMediator sinistroMediator = SinistroMediator.getInstancia();
	private SinistroDAO sinistroDAO = new SinistroDAO();
	private VeiculoDAO veiculoDAO = new VeiculoDAO();

	// Consulta por Número (gerado automaticamente na inclusão)
	private JTextField txtNumero = new JTextField(16);
	private JButton btnBuscar = new JButton("Buscar");

	// Veículo Envolvido
	private JTextField txtPlacaVeiculo = new JTextField(10);
	private JButton btnVerificarVeiculo = new JButton("Verificar Veículo");
	private JLabel lblDadosVeiculo = new JLabel("Nenhum veículo verificado");

	// Dados de entrada para inclusão via SinistroMediator (DadosSinistro)
	private JComboBox<TipoSinistro> cbTipo = new JComboBox<>(TipoSinistro.values());
	private JTextField txtDataHoraSinistro = new JTextField(16); // dd/MM/yyyy HH:mm
	private JTextField txtValorSinistro = new JTextField(12);
	private JTextField txtUsuarioRegistro = new JTextField(18);

	// Campos informativos somente leitura (preenchidos após inclusão/busca)
	private JTextField txtNumeroApolice = new JTextField(14);
	private JTextField txtSequencial = new JTextField(6);
	private JTextField txtDataHoraRegistro = new JTextField(16);

	// Botões de Ação
	private JButton btnIncluir = new JButton("Incluir Sinistro");
	private JButton btnExcluir = new JButton("Excluir");
	private JButton btnLimpar = new JButton("Limpar");

	public TelaSinistro() {
		configurarJanela();
		construirLayout();
		configurarAcoes();
		limparFormulario();
	}

	private void configurarJanela() {
		setTitle("Cadastro e Registro de Sinistros");
		setSize(700, 580);
		setMinimumSize(new Dimension(620, 520));
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
	}

	private void construirLayout() {
		JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
		painelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		// Topo: Busca de Sinistro já registrado
		JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		painelBusca.setBorder(BorderFactory.createTitledBorder("Consulta de Sinistro (Número gerado automaticamente na inclusão)"));
		painelBusca.add(new JLabel("Número do Sinistro:"));
		painelBusca.add(txtNumero);
		painelBusca.add(btnBuscar);
		painelPrincipal.add(painelBusca, BorderLayout.NORTH);

		// Centro: Formulário principal
		JPanel painelCentro = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;

		// Seção 1: Veículo Envolvido
		JPanel painelVeiculo = new JPanel(new GridBagLayout());
		painelVeiculo.setBorder(BorderFactory.createTitledBorder("Veículo Envolvido"));
		GridBagConstraints gbcV = new GridBagConstraints();
		gbcV.insets = new Insets(5, 5, 5, 5);
		gbcV.fill = GridBagConstraints.HORIZONTAL;

		gbcV.gridx = 0; gbcV.gridy = 0;
		painelVeiculo.add(new JLabel("Placa do Veículo:"), gbcV);

		gbcV.gridx = 1;
		painelVeiculo.add(txtPlacaVeiculo, gbcV);

		gbcV.gridx = 2;
		painelVeiculo.add(btnVerificarVeiculo, gbcV);

		gbcV.gridx = 0; gbcV.gridy = 1; gbcV.gridwidth = 3;
		lblDadosVeiculo.setFont(new Font("SansSerif", Font.ITALIC, 12));
		lblDadosVeiculo.setForeground(new Color(51, 65, 85));
		painelVeiculo.add(lblDadosVeiculo, gbcV);

		gbc.gridx = 0; gbc.gridy = 0;
		painelCentro.add(painelVeiculo, gbc);

		// Seção 2: Dados do Sinistro (DadosSinistro)
		JPanel painelOcorrencia = new JPanel(new GridBagLayout());
		painelOcorrencia.setBorder(BorderFactory.createTitledBorder("Dados da Ocorrência (Inclusão via SinistroMediator)"));
		GridBagConstraints gbcO = new GridBagConstraints();
		gbcO.insets = new Insets(5, 5, 5, 5);
		gbcO.fill = GridBagConstraints.HORIZONTAL;

		// Linha 0: Tipo do Sinistro (Dropdown list para o Enum TipoSinistro)
		gbcO.gridx = 0; gbcO.gridy = 0;
		painelOcorrencia.add(new JLabel("Tipo do Sinistro:"), gbcO);

		gbcO.gridx = 1; gbcO.gridwidth = 3;
		cbTipo.setRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof TipoSinistro) {
					TipoSinistro t = (TipoSinistro) value;
					setText(t.getCodigo() + " - " + t.getNome() + " (" + t.name() + ")");
				}
				return this;
			}
		});
		painelOcorrencia.add(cbTipo, gbcO);

		// Linha 1: Data/Hora do Sinistro e Valor
		gbcO.gridx = 0; gbcO.gridy = 1; gbcO.gridwidth = 1;
		painelOcorrencia.add(new JLabel("Data/Hora Sinistro (dd/MM/yyyy HH:mm):"), gbcO);
		gbcO.gridx = 1;
		painelOcorrencia.add(txtDataHoraSinistro, gbcO);

		gbcO.gridx = 2;
		painelOcorrencia.add(new JLabel("Valor do Sinistro (R$):"), gbcO);
		gbcO.gridx = 3;
		painelOcorrencia.add(txtValorSinistro, gbcO);

		// Linha 2: Usuário do Registro
		gbcO.gridx = 0; gbcO.gridy = 2;
		painelOcorrencia.add(new JLabel("Usuário do Registro:"), gbcO);
		gbcO.gridx = 1; gbcO.gridwidth = 3;
		painelOcorrencia.add(txtUsuarioRegistro, gbcO);

		gbc.gridx = 0; gbc.gridy = 1;
		painelCentro.add(painelOcorrencia, gbc);

		// Seção 3: Dados Gerados pelo Sistema (Somente Leitura)
		JPanel painelGerados = new JPanel(new GridBagLayout());
		painelGerados.setBorder(BorderFactory.createTitledBorder("Metadados de Registro (Gerados Automaticamente)"));
		GridBagConstraints gbcG = new GridBagConstraints();
		gbcG.insets = new Insets(5, 5, 5, 5);
		gbcG.fill = GridBagConstraints.HORIZONTAL;

		txtNumeroApolice.setEditable(false);
		txtSequencial.setEditable(false);
		txtDataHoraRegistro.setEditable(false);

		gbcG.gridx = 0; gbcG.gridy = 0;
		painelGerados.add(new JLabel("Apólice de Cobertura:"), gbcG);
		gbcG.gridx = 1;
		painelGerados.add(txtNumeroApolice, gbcG);

		gbcG.gridx = 2;
		painelGerados.add(new JLabel("Sequencial:"), gbcG);
		gbcG.gridx = 3;
		painelGerados.add(txtSequencial, gbcG);

		gbcG.gridx = 0; gbcG.gridy = 1;
		painelGerados.add(new JLabel("Data/Hora Registro:"), gbcG);
		gbcG.gridx = 1; gbcG.gridwidth = 3;
		painelGerados.add(txtDataHoraRegistro, gbcG);

		gbc.gridx = 0; gbc.gridy = 2;
		painelCentro.add(painelGerados, gbc);

		painelPrincipal.add(painelCentro, BorderLayout.CENTER);

		// Rodapé: Botões de Ação
		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
		btnIncluir.setFont(new Font("SansSerif", Font.BOLD, 12));
		painelBotoes.add(btnIncluir);
		painelBotoes.add(btnExcluir);
		painelBotoes.add(btnLimpar);

		painelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

		setContentPane(painelPrincipal);
	}

	private void configurarAcoes() {
		btnBuscar.addActionListener(e -> executarBuscar());
		btnIncluir.addActionListener(e -> executarIncluir());
		btnExcluir.addActionListener(e -> executarExcluir());
		btnLimpar.addActionListener(e -> limparFormulario());
		btnVerificarVeiculo.addActionListener(e -> verificarVeiculo());
	}

	private void executarBuscar() {
		String numero = txtNumero.getText().trim();
		if (StringUtils.ehNuloOuBranco(numero)) {
			JOptionPane.showMessageDialog(this, "Informe o número do sinistro para realizar a busca.", "Atenção", JOptionPane.WARNING_MESSAGE);
			return;
		}

		Sinistro sin = sinistroDAO.buscar(numero);
		if (sin == null) {
			JOptionPane.showMessageDialog(this, "Nenhum sinistro encontrado com o número informado.", "Não Encontrado", JOptionPane.INFORMATION_MESSAGE);
			btnExcluir.setEnabled(false);
			btnIncluir.setEnabled(true);
		} else {
			preencherCampos(sin);
			btnExcluir.setEnabled(true);
			btnIncluir.setEnabled(false);
			JOptionPane.showMessageDialog(this, "Sinistro localizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void executarIncluir() {
		String placa = txtPlacaVeiculo.getText().trim();

		LocalDateTime dataHoraSinistro = null;
		String dataStr = txtDataHoraSinistro.getText().trim();
		if (!StringUtils.ehNuloOuBranco(dataStr)) {
			try {
				dataHoraSinistro = LocalDateTime.parse(dataStr, DATE_TIME_FORMATTER);
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this,
						"Data/Hora do Sinistro inválida. Utilize o formato dd/MM/yyyy HH:mm (Ex: 28/11/2026 10:30).",
						"Formato Inválido", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}

		double valorSinistro = 0.0;
		String valorStr = txtValorSinistro.getText().trim().replace(",", ".");
		if (!StringUtils.ehNuloOuBranco(valorStr)) {
			try {
				valorSinistro = Double.parseDouble(valorStr);
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this,
						"Valor do sinistro inválido. Digite um número decimal válido.",
						"Formato Inválido", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}

		String usuario = txtUsuarioRegistro.getText().trim();
		TipoSinistro tipoSelecionado = (TipoSinistro) cbTipo.getSelectedItem();
		int codigoTipo = tipoSelecionado != null ? tipoSelecionado.getCodigo() : 0;

		DadosSinistro dados = new DadosSinistro(placa, dataHoraSinistro, usuario, valorSinistro, codigoTipo);

		try {
			String numeroGerado = sinistroMediator.incluirSinistro(dados, LocalDateTime.now());
			Sinistro sinistroGravado = sinistroDAO.buscar(numeroGerado);
			if (sinistroGravado != null) {
				preencherCampos(sinistroGravado);
				btnExcluir.setEnabled(true);
				btnIncluir.setEnabled(false);
			}
			JOptionPane.showMessageDialog(this,
					"Sinistro incluído com sucesso!\nNúmero gerado: " + numeroGerado,
					"Sucesso", JOptionPane.INFORMATION_MESSAGE);
		} catch (ExcecaoValidacaoDados ex) {
			List<String> erros = ex.getMensagens();
			StringBuilder sb = new StringBuilder("Foram encontrados os seguintes erros de validação:\n");
			for (String msg : erros) {
				sb.append("• ").append(msg).append("\n");
			}
			JOptionPane.showMessageDialog(this, sb.toString(), "Erro de Validação", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void executarExcluir() {
		String numero = txtNumero.getText().trim();
		if (StringUtils.ehNuloOuBranco(numero)) {
			JOptionPane.showMessageDialog(this, "Informe o número do sinistro a ser excluído.", "Atenção", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(this,
				"Deseja realmente excluir o sinistro número " + numero + "?",
				"Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

		if (confirm == JOptionPane.YES_OPTION) {
			boolean sucesso = sinistroDAO.excluir(numero);
			if (!sucesso) {
				JOptionPane.showMessageDialog(this, "Sinistro não encontrado para exclusão.", "Erro", JOptionPane.ERROR_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Sinistro excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
				limparFormulario();
			}
		}
	}

	private Veiculo verificarVeiculo() {
		String placa = txtPlacaVeiculo.getText().trim();
		if (StringUtils.ehNuloOuBranco(placa)) {
			lblDadosVeiculo.setText("Informe a placa do veículo.");
			lblDadosVeiculo.setForeground(Color.RED);
			return null;
		}

		Veiculo v = veiculoDAO.buscar(placa);
		if (v != null) {
			String prop = "";
			if (v.getProprietario() != null) {
				String tipoProp = v.getProprietario().isEmpresa() ? "PJ" : "PF";
				prop = "Proprietário (" + tipoProp + "): " + v.getProprietario().getNome();
			}
			String cat = v.getCategoria() != null ? v.getCategoria().getNome() : "";
			lblDadosVeiculo.setText(String.format("Veículo: Ano %d | Categoria: %s | %s", v.getAno(), cat, prop));
			lblDadosVeiculo.setForeground(new Color(22, 101, 52));
			return v;
		} else {
			lblDadosVeiculo.setText("Veículo não encontrado com a placa informada.");
			lblDadosVeiculo.setForeground(Color.RED);
			return null;
		}
	}

	private void preencherCampos(Sinistro sin) {
		txtNumero.setText(sin.getNumero() != null ? sin.getNumero() : "");
		if (sin.getVeiculo() != null) {
			txtPlacaVeiculo.setText(sin.getVeiculo().getPlaca());
			verificarVeiculo();
		} else {
			txtPlacaVeiculo.setText("");
			lblDadosVeiculo.setText("Nenhum veículo associado.");
			lblDadosVeiculo.setForeground(Color.DARK_GRAY);
		}

		if (sin.getTipo() != null) {
			cbTipo.setSelectedItem(sin.getTipo());
		}

		txtDataHoraSinistro.setText(sin.getDataHoraSinistro() != null ? sin.getDataHoraSinistro().format(DATE_TIME_FORMATTER) : "");
		txtValorSinistro.setText(sin.getValorSinistro() != null ? sin.getValorSinistro().toPlainString() : "0.00");
		txtUsuarioRegistro.setText(sin.getUsuarioRegistro() != null ? sin.getUsuarioRegistro() : "");

		txtNumeroApolice.setText(sin.getNumeroApolice() != null ? sin.getNumeroApolice() : "");
		txtSequencial.setText(sin.getSequencial() > 0 ? String.valueOf(sin.getSequencial()) : "");
		txtDataHoraRegistro.setText(sin.getDataHoraRegistro() != null ? sin.getDataHoraRegistro().format(DATE_TIME_FORMATTER) : "");
	}

	private void limparFormulario() {
		txtNumero.setText("");
		txtPlacaVeiculo.setText("");
		lblDadosVeiculo.setText("Nenhum veículo verificado");
		lblDadosVeiculo.setForeground(new Color(51, 65, 85));

		cbTipo.setSelectedItem(TipoSinistro.COLISAO);
		txtDataHoraSinistro.setText(LocalDateTime.now().minusMinutes(5).format(DATE_TIME_FORMATTER));
		txtValorSinistro.setText("0.00");
		txtUsuarioRegistro.setText(System.getProperty("user.name", "operador"));

		txtNumeroApolice.setText("");
		txtSequencial.setText("");
		txtDataHoraRegistro.setText("");

		btnIncluir.setEnabled(true);
		btnExcluir.setEnabled(false);
		txtPlacaVeiculo.requestFocus();
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored) {
			}
			new TelaSinistro().setVisible(true);
		});
	}
}
