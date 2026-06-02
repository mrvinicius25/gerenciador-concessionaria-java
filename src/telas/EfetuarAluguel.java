package telas;

import entidades.Aluguel;
import entidades.Cliente;
import entidades.Veiculo;
import entidades.Marca;
import entidades.MarcaEnum;
import daos.AluguelDAO;
import daos.ClienteDAO;
import daos.VeiculoDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class EfetuarAluguel extends JFrame {

	private AluguelDAO aluguelDAO = AluguelDAO.getInstance();
	private ClienteDAO clienteDAO = ClienteDAO.getInstance();
	private VeiculoDAO veiculoDAO = VeiculoDAO.getInstance();
	
    // Componentes da Tela
    private JComboBox<Cliente> comboClientes;
    private JComboBox<Veiculo> comboVeiculos;
    private JTextField txtDias;
    private JButton btnAlugar, btnDevolver, btnLimpar;
    private JTable tabelaAlugueis;
    private DefaultTableModel modeloTabela;

    public EfetuarAluguel() {
        setTitle("Módulo de Locação de Veículos");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Carga inicial de dados para o simulador rodar com registros associados
        dadosIniciais();

        // 1. PAINEL DE FORMULÁRIO (Campos de Seleção e Entrada)
        JPanel painelFormulario = new JPanel(new GridLayout(3, 2, 5, 10));
        painelFormulario.setBorder(BorderFactory.createTitledBorder("Dados da Locação"));

        painelFormulario.add(new JLabel(" Selecione o Cliente:"));
        comboClientes = new JComboBox<>();
        carregarComboClientes();
        painelFormulario.add(comboClientes);

        painelFormulario.add(new JLabel(" Selecione o Veículo Disponível:"));
        comboVeiculos = new JComboBox<>();
        carregarComboVeiculosDisponiveis(); // Filtra apenas carros que podem ser alugados
        painelFormulario.add(comboVeiculos);

        painelFormulario.add(new JLabel(" Quantidade de Dias:"));
        txtDias = new JTextField();
        painelFormulario.add(txtDias);

        // 2. PAINEL DE BOTÕES
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnAlugar = new JButton("Registrar Aluguel");
        btnDevolver = new JButton("Dar Baixa / Devolver");
        btnLimpar = new JButton("Limpar / Atualizar");

        painelBotoes.add(btnAlugar);
        painelBotoes.add(btnDevolver);
        painelBotoes.add(btnLimpar);

        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.add(painelFormulario, BorderLayout.CENTER);
        painelSuperior.add(painelBotoes, BorderLayout.SOUTH);
        add(painelSuperior, BorderLayout.NORTH);

        // 3. PAINEL DA TABELA (Lista os contratos de aluguel ativos)
        modeloTabela = new DefaultTableModel(new Object[]{"Cliente", "Veículo", "Dias", "Valor Total (R$)", "Status do Carro"}, 0);
        tabelaAlugueis = new JTable(modeloTabela);
        JScrollPane scrollTabela = new JScrollPane(tabelaAlugueis);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Contratos de Aluguel Ativos"));
        add(scrollTabela, BorderLayout.CENTER);

        configurarEventos();
        atualizarTabela();
    }

    // Carrega todos os clientes no ComboBox
    private void carregarComboClientes() {
        comboClientes.removeAllItems();
        for (Cliente c : clienteDAO.listarTodos()) {
            comboClientes.addItem(c);
        }
    }

    // Carrega APENAS os veículos com status "Disponível"
    private void carregarComboVeiculosDisponiveis() {
        comboVeiculos.removeAllItems();
        for (Veiculo v : veiculoDAO.listarTodos()) {
            if ("Disponível".equalsIgnoreCase(v.getStatus())) {
                comboVeiculos.addItem(v);
            }
        }
    }

    private void configurarEventos() {
        // Botão REGISTRAR ALUGUEL
        btnAlugar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Cliente clienteSel = (Cliente) comboClientes.getSelectedItem();
                    Veiculo veiculoSel = (Veiculo) comboVeiculos.getSelectedItem();
                    
                    if (clienteSel == null || veiculoSel == null) {
                        JOptionPane.showMessageDialog(null, "Certifique-se de que há clientes e veículos disponíveis selecionados.");
                        return;
                    }

                    Integer dias = Integer.parseInt(txtDias.getText());
                    if (dias <= 0) {
                        JOptionPane.showMessageDialog(null, "A quantidade de dias deve ser maior que zero.");
                        return;
                    }

                    // Cria o objeto Aluguel. O método 'salvar' do DAO chamará internamente o método 'alugar()'
                    Aluguel novoAluguel = new Aluguel(clienteSel, veiculoSel, dias, 0.0);
                    aluguelDAO.salvar(novoAluguel);

                    // Atualiza a tabela e recarrega o combo de veículos (já que o carro alugado agora sumirá da lista de disponíveis)
                    atualizarTabela();
                    carregarComboVeiculosDisponiveis();
                    limparCampos();

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Digite um número inteiro válido para a quantidade de dias.");
                }
            }
        });

        // Botão DAR BAIXA / DEVOLVER
        btnDevolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Cliente clienteSel = (Cliente) comboClientes.getSelectedItem();
                Veiculo veiculoSel = (Veiculo) comboVeiculos.getSelectedItem();

                if (clienteSel == null || veiculoSel == null) {
                    JOptionPane.showMessageDialog(null, "Selecione o Cliente e o Veículo correspondentes ao contrato na tabela.");
                    return;
                }

                // Executa a devolução através da chave composta (ID Cliente + ID Veículo)
                boolean sucesso = aluguelDAO.devolverVeiculo(clienteSel.getId(), veiculoSel.getId());

                if (sucesso) {
                    JOptionPane.showMessageDialog(null, "Devolução registrada! Veículo está disponível novamente.");
                    atualizarTabela();
                    carregarComboVeiculosDisponiveis();
                    limparCampos();
                } else {
                    JOptionPane.showMessageDialog(null, "Não foi encontrado nenhum contrato ativo para este cliente com este veículo.");
                }
            }
        });

        // Botão LIMPAR / ATUALIZAR
        btnLimpar.addActionListener(e -> {
            limparCampos();
            carregarComboClientes();
            carregarComboVeiculosDisponiveis();
            atualizarTabela();
        });

        // Clique na tabela para resgatar o contrato e preencher os combos
        tabelaAlugueis.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linhaSel = tabelaAlugueis.getSelectedRow();
                if (linhaSel >= 0) {
                    // Como guardamos os objetos na lista, podemos buscar as referências textuais da tabela
                    String nomeCliente = modeloTabela.getValueAt(linhaSel, 0).toString();
                    String modeloVeiculo = modeloTabela.getValueAt(linhaSel, 1).toString();
                    txtDias.setText(modeloTabela.getValueAt(linhaSel, 2).toString());

                    // Força o ComboBox de Cliente a selecionar o cliente da linha clicada
                    for (int i = 0; i < comboClientes.getItemCount(); i++) {
                        if (comboClientes.getItemAt(i).getNome().equals(nomeCliente)) {
                            comboClientes.setSelectedIndex(i);
                            break;
                        }
                    }

                    // Como o veículo alugado NÃO está mais no combo de "Disponíveis", nós o adicionamos
                    // temporariamente no combo apenas para permitir que o usuário veja ou faça a devolução.
                    for (Aluguel a : aluguelDAO.listarTodos()) {
                        if (a.getVei().getModelo().equals(modeloVeiculo)) {
                            comboVeiculos.addItem(a.getVei()); // Adiciona temporariamente se não existir
                            comboVeiculos.setSelectedItem(a.getVei());
                            break;
                        }
                    }
                }
            }
        });
    }

    // Atualiza a JTable com os aluguéis em andamento
    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (Aluguel a : aluguelDAO.listarTodos()) {
            modeloTabela.addRow(new Object[]{
                a.getCli().getNome(),
                a.getVei().getModelo(),
                a.getQtDias(),
                a.getAluvalor(),
                a.getVei().getStatus()
            });
        }
    }

    private void limparCampos() {
        txtDias.setText("");
        if (comboClientes.getItemCount() > 0) comboClientes.setSelectedIndex(0);
        if (comboVeiculos.getItemCount() > 0) comboVeiculos.setSelectedIndex(0);
    }

    // Povoa os DAOs secundários para que a tela já abra pronta para uso técnico
    private void dadosIniciais() {
        // 1. Criando Clientes
        clienteDAO.salvar(new Cliente(1, "Rodrigo Faro", 8000.0));
        clienteDAO.salvar(new Cliente(2, "Maria Penha", 4500.0));

        // 2. Criando uma Marca baseada no nosso Enum para o teste
        Marca marcaByd = new Marca(1, MarcaEnum.BYD);

        // 3. Criando Veículos ("Disponíveis")
        Veiculo v1 = new Veiculo("Dolphin Mini", 115.0, marcaByd); // Ex: valor diária fictício ou base
        v1.setId(1); v1.setStatus("Disponível");
        
        Veiculo v2 = new Veiculo("Song Plus", 230.0, marcaByd);
        v2.setId(2); v2.setStatus("Disponível");

        veiculoDAO.salvar(v1);
        veiculoDAO.salvar(v2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new EfetuarAluguel().setVisible(true);
        });
    }
}