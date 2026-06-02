package telas;

import entidades.Cliente;
import daos.ClienteDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CadastrarCliente extends JFrame {

	// DE: private ClienteDAO clienteDAO = new ClienteDAO();
	// PARA:
	private ClienteDAO clienteDAO = ClienteDAO.getInstance();

    // Componentes da Tela
    private JTextField txtId, txtNome, txtRenda;
    private JButton btnAdicionar, btnPesquisar, btnAlterar, btnDeletar, btnLimpar;
    private JTable tabelaClientes;
    private DefaultTableModel modeloTabela;

    public CadastrarCliente() {
        // Configurações básicas da Janela
        setTitle("Cadastro de Clientes");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(10, 10));

        // 1. PAINEL DE FORMULÁRIO (Campos de Digitação)
        JPanel painelFormulario = new JPanel(new GridLayout(3, 2, 5, 10));
        painelFormulario.setBorder(BorderFactory.createTitledBorder("Dados do Cliente"));

        painelFormulario.add(new JLabel(" ID:"));
        txtId = new JTextField();
        painelFormulario.add(txtId);

        painelFormulario.add(new JLabel(" Nome:"));
        txtNome = new JTextField();
        painelFormulario.add(txtNome);

        painelFormulario.add(new JLabel(" Renda:"));
        txtRenda = new JTextField();
        painelFormulario.add(txtRenda);

        // 2. PAINEL DE BOTÕES
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnAdicionar = new JButton("Adicionar");
        btnPesquisar = new JButton("Pesquisar por ID");
        btnAlterar = new JButton("Alterar");
        btnDeletar = new JButton("Deletar");
        btnLimpar = new JButton("Limpar Campos");

        painelBotoes.add(btnAdicionar);
        painelBotoes.add(btnPesquisar);
        painelBotoes.add(btnAlterar);
        painelBotoes.add(btnDeletar);
        painelBotoes.add(btnLimpar);

        // Agrupa Formulário + Botões no topo
        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.add(painelFormulario, BorderLayout.CENTER);
        painelSuperior.add(painelBotoes, BorderLayout.SOUTH);
        add(painelSuperior, BorderLayout.NORTH);

        // 3. PAINEL DA TABELA (Posicionado no final do formulário)
        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Nome", "Renda (R$)"}, 0);
        tabelaClientes = new JTable(modeloTabela);
        JScrollPane scrollTabela = new JScrollPane(tabelaClientes);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Clientes Cadastrados"));
        add(scrollTabela, BorderLayout.CENTER);

        // Inicializa os Eventos
        configurarEventos();
        
        // Carga inicial de dados fictícios para teste
        dadosIniciais();
        atualizarTabela();
    }

    private void configurarEventos() {
        // Botão ADICIONAR
        btnAdicionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    
                    if (clienteDAO.buscarPorId(id) != null) {
                        JOptionPane.showMessageDialog(null, "Este ID já existe!");
                        return;
                    }
                    
                    String nome = txtNome.getText();
                    Double renda = Double.parseDouble(txtRenda.getText());

                    Cliente c = new Cliente(id, nome, renda);
                    clienteDAO.salvar(c);
                    
                    atualizarTabela();
                    limparCampos();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Preencha os campos corretamente (ID e Renda precisam ser números).");
                }
            }
        });

        // Botão PESQUISAR
        btnPesquisar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    Cliente c = clienteDAO.buscarPorId(id);
                    if (c != null) {
                        txtNome.setText(c.getNome());
                        txtRenda.setText(c.getRenda().toString());
                    } else {
                        JOptionPane.showMessageDialog(null, "Cliente não encontrado.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Digite um ID válido para pesquisar.");
                }
            }
        });

        // Botão ALTERAR
        btnAlterar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    String nome = txtNome.getText();
                    Double renda = Double.parseDouble(txtRenda.getText());

                    Cliente clienteAtualizado = new Cliente(id, nome, renda);
                    boolean sucesso = clienteDAO.atualizar(id, clienteAtualizado);

                    if (sucesso) {
                        atualizarTabela();
                        limparCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Não foi possível atualizar. Cliente inexistente.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Verifique os dados informados.");
                }
            }
        });

        // Botão DELETAR
        btnDeletar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    boolean sucesso = clienteDAO.deletar(id);

                    if (sucesso) {
                        atualizarTabela();
                        limparCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Cliente não encontrado.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Insira um ID válido.");
                }
            }
        });

        // Botão LIMPAR CAMPOS
        btnLimpar.addActionListener(e -> limparCampos());

        // Evento de CLIQUE NA TABELA (Preenche os inputs ao clicar em uma linha)
        tabelaClientes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linhaSelecionada = tabelaClientes.getSelectedRow();
                if (linhaSelecionada >= 0) {
                    txtId.setText(modeloTabela.getValueAt(linhaSelecionada, 0).toString());
                    txtNome.setText(modeloTabela.getValueAt(linhaSelecionada, 1).toString());
                    txtRenda.setText(modeloTabela.getValueAt(linhaSelecionada, 2).toString());
                }
            }
        });
    }

    // Atualiza a JTable com os dados do DAO
    private void atualizarTabela() {
        modeloTabela.setRowCount(0); 
        for (Cliente c : clienteDAO.listarTodos()) {
            modeloTabela.addRow(new Object[]{c.getId(), c.getNome(), c.getRenda()});
        }
    }

    private void limparCampos() {
        txtId.setText("");
        txtNome.setText("");
        txtRenda.setText("");
        txtId.requestFocus();
    }

    private void dadosIniciais() {
        clienteDAO.salvar(new Cliente(1, "Ana Costa", 2500.0));
        clienteDAO.salvar(new Cliente(2, "Carlos Oliveira", 4800.50));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CadastrarCliente().setVisible(true);
        });
    }
}