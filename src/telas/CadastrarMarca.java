package telas;

import entidades.Marca;
import daos.MarcaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CadastrarMarca extends JFrame {

    // Instância do seu CRUD focado em Marca
    private MarcaDAO marcaDAO = new MarcaDAO();

    // Componentes da Tela
    private JTextField txtId, txtNome;
    private JButton btnAdicionar, btnPesquisar, btnAlterar, btnDeletar, btnLimpar;
    private JTable tabelaMarcas;
    private DefaultTableModel modeloTabela;

    public CadastrarMarca() {
        // Configurações básicas da Janela
        setTitle("Cadastro de Marcas");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(10, 10));

        // 1. PAINEL DE FORMULÁRIO (Campos de Digitação - 2 linhas desta vez)
        JPanel painelFormulario = new JPanel(new GridLayout(2, 2, 5, 10));
        painelFormulario.setBorder(BorderFactory.createTitledBorder("Dados da Marca"));

        painelFormulario.add(new JLabel(" ID:"));
        txtId = new JTextField();
        painelFormulario.add(txtId);

        painelFormulario.add(new JLabel(" Nome da Marca:"));
        txtNome = new JTextField();
        painelFormulario.add(txtNome);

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

        // 3. PAINEL DA TABELA (No final do formulário)
        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Nome da Marca"}, 0);
        tabelaMarcas = new JTable(modeloTabela);
        JScrollPane scrollTabela = new JScrollPane(tabelaMarcas);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Marcas Cadastradas"));
        add(scrollTabela, BorderLayout.CENTER);

        // Inicializa os Eventos
        configurarEventos();
        
        atualizarTabela();
    }

    private void configurarEventos() {
        // Botão ADICIONAR
        btnAdicionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    
                    if (marcaDAO.buscarPorId(id) != null) {
                        JOptionPane.showMessageDialog(null, "Este ID de marca já existe!");
                        return;
                    }
                    
                    String nome = txtNome.getText();

                    Marca m = new Marca(id, nome);
                    marcaDAO.salvar(m);
                    
                    atualizarTabela();
                    limparCampos();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Preencha o campo ID corretamente com um número.");
                }
            }
        });

        // Botão PESQUISAR
        btnPesquisar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    Marca m = marcaDAO.buscarPorId(id);
                    if (m != null) {
                        txtNome.setText(m.getNome());
                    } else {
                        JOptionPane.showMessageDialog(null, "Marca não encontrada.");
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

                    Marca marcaAtualizada = new Marca(id, nome);
                    boolean sucesso = marcaDAO.atualizar(id, marcaAtualizada);

                    if (sucesso) {
                        atualizarTabela();
                        limparCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Não foi possível atualizar. Marca inexistente.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Verifique o ID informado.");
                }
            }
        });

        // Botão DELETAR
        btnDeletar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    boolean sucesso = marcaDAO.deletar(id);

                    if (sucesso) {
                        atualizarTabela();
                        limparCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Marca não encontrada.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Insira um ID válido.");
                }
            }
        });

        // Botão LIMPAR CAMPOS
        btnLimpar.addActionListener(e -> limparCampos());

        // Evento de CLIQUE NA TABELA
        tabelaMarcas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linhaSelecionada = tabelaMarcas.getSelectedRow();
                if (linhaSelecionada >= 0) {
                    txtId.setText(modeloTabela.getValueAt(linhaSelecionada, 0).toString());
                    txtNome.setText(modeloTabela.getValueAt(linhaSelecionada, 1).toString());
                }
            }
        });
    }

    // Atualiza a JTable com os dados do DAO de Marcas
    private void atualizarTabela() {
        modeloTabela.setRowCount(0); 
        for (Marca m : marcaDAO.listarTodas()) {
            modeloTabela.addRow(new Object[]{m.getId(), m.getNome()});
        }
    }

    private void limparCampos() {
        txtId.setText("");
        txtNome.setText("");
        txtId.requestFocus();
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CadastrarMarca().setVisible(true);
        });
    }
}