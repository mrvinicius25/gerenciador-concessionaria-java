package telas;

import entidades.Veiculo;
import entidades.Marca;
import entidades.MarcaEnum; // Importando o Enum coexistente
import daos.VeiculoDAO;
import daos.MarcaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CadastrarVeiculo extends JFrame {
	
	private VeiculoDAO veiculoDAO = VeiculoDAO.getInstance();
	private MarcaDAO marcaDAO = MarcaDAO.getInstance();
    // Componentes da Tela
    private JTextField txtId, txtModelo, txtStatus, txtValor;
    private JComboBox<Marca> comboMarcas; // Continua recebendo a classe Marca
    private JButton btnAdicionar, btnPesquisar, btnAlterar, btnDeletar, btnLimpar, btnPesquisarMarca;
    private JTable tabelaVeiculos;
    private DefaultTableModel modeloTabela;

    public CadastrarVeiculo() {
        setTitle("Cadastro de Veículos (Marcas Dinâmicas + Enum)");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(10, 10));

        // 1. CARGA INICIAL: Povoa o DAO automaticamente usando o Enum e gera veículos de teste
        dadosIniciais();

        // 2. PAINEL DE FORMULÁRIO
        JPanel painelFormulario = new JPanel(new GridLayout(5, 2, 5, 10));
        painelFormulario.setBorder(BorderFactory.createTitledBorder("Dados do Veículo"));

        painelFormulario.add(new JLabel(" ID:"));
        txtId = new JTextField();
        painelFormulario.add(txtId);

        painelFormulario.add(new JLabel(" Modelo:"));
        txtModelo = new JTextField();
        painelFormulario.add(txtModelo);

        painelFormulario.add(new JLabel(" Status:"));
        txtStatus = new JTextField();
        painelFormulario.add(txtStatus);

        painelFormulario.add(new JLabel(" Valor (R$):"));
        txtValor = new JTextField();
        painelFormulario.add(txtValor);

        painelFormulario.add(new JLabel(" Marca vinculada:"));
        
        // Inicializa o combo vazio e chama o método para carregar as marcas do DAO
        comboMarcas = new JComboBox<>();
        carregarComboMarcas(); 
        painelFormulario.add(comboMarcas);

        // 3. PAINEL DE BOTÕES
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnAdicionar = new JButton("Adicionar");
        btnPesquisar = new JButton("Pesquisar por ID");
        btnAlterar = new JButton("Alterar");
        btnDeletar = new JButton("Deletar");
        btnPesquisarMarca = new JButton("Filtrar por Marca");
        btnLimpar = new JButton("Limpar/Atualizar");

        painelBotoes.add(btnAdicionar);
        painelBotoes.add(btnPesquisar);
        painelBotoes.add(btnAlterar);
        painelBotoes.add(btnDeletar);
        painelBotoes.add(btnPesquisarMarca);
        painelBotoes.add(btnLimpar);

        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.add(painelFormulario, BorderLayout.CENTER);
        painelSuperior.add(painelBotoes, BorderLayout.SOUTH);
        add(painelSuperior, BorderLayout.NORTH);

        // 4. PAINEL DA TABELA
        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Modelo", "Status", "Valor (R$)", "Marca"}, 0);
        tabelaVeiculos = new JTable(modeloTabela);
        JScrollPane scrollTabela = new JScrollPane(tabelaVeiculos);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Veículos Cadastrados"));
        add(scrollTabela, BorderLayout.CENTER);

        configurarEventos();
        atualizarTabela(veiculoDAO.listarTodos());
    }

    // ✨ MÉTODO QUE ATUALIZA O JCOMBOBOX AUTOMATICAMENTE
    private void carregarComboMarcas() {
        comboMarcas.removeAllItems();
        // Busca todas as marcas salvas no DAO (tanto as vindas do Enum quanto as manuais)
        for (Marca m : marcaDAO.listarTodas()) {
            comboMarcas.addItem(m);
        }
    }

    private void configurarEventos() {
        // Botão ADICIONAR
        btnAdicionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    if (veiculoDAO.buscarPorId(id) != null) {
                        JOptionPane.showMessageDialog(null, "Este ID de veículo já existe!");
                        return;
                    }
                    
                    String modelo = txtModelo.getText();
                    String status = txtStatus.getText();
                    Double valor = Double.parseDouble(txtValor.getText());
                    Marca marcaSelecionada = (Marca) comboMarcas.getSelectedItem();

                    if (marcaSelecionada == null) {
                        JOptionPane.showMessageDialog(null, "Selecione uma marca válida.");
                        return;
                    }

                    Veiculo v = new Veiculo(modelo, valor, marcaSelecionada);
                    v.setId(id);
                    v.setStatus(status);

                    veiculoDAO.salvar(v);
                    atualizarTabela(veiculoDAO.listarTodos());
                    limparCampos();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Preencha os campos numéricos corretamente.");
                }
            }
        });

        // Botão PESQUISAR POR ID
        btnPesquisar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    Veiculo v = veiculoDAO.buscarPorId(id);
                    if (v != null) {
                        txtModelo.setText(v.getModelo());
                        txtStatus.setText(v.getStatus());
                        txtValor.setText(v.getValor().toString());
                        
                        // Sincroniza o combo box comparando os IDs das marcas
                        for (int i = 0; i < comboMarcas.getItemCount(); i++) {
                            if (comboMarcas.getItemAt(i).getId().equals(v.getMarca().getId())) {
                                comboMarcas.setSelectedIndex(i);
                                break;
                            }
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Veículo não encontrado.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Digite um ID válido.");
                }
            }
        });

        // Botão ALTERAR
        btnAlterar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer id = Integer.parseInt(txtId.getText());
                    String modelo = txtModelo.getText();
                    String status = txtStatus.getText();
                    Double valor = Double.parseDouble(txtValor.getText());
                    Marca marcaSelecionada = (Marca) comboMarcas.getSelectedItem();

                    Veiculo veiculoAtualizado = new Veiculo(modelo, valor, marcaSelecionada);
                    veiculoAtualizado.setId(id);
                    veiculoAtualizado.setStatus(status);

                    if (veiculoDAO.atualizar(id, veiculoAtualizado)) {
                        atualizarTabela(veiculoDAO.listarTodos());
                        limparCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Veículo não encontrado.");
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
                    if (veiculoDAO.deletar(id)) {
                        atualizarTabela(veiculoDAO.listarTodos());
                        limparCampos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Veículo não encontrado.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Insira um ID válido.");
                }
            }
        });

        // Botão FILTRAR POR MARCA
        btnPesquisarMarca.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nomeMarca = JOptionPane.showInputDialog("Digite a marca para filtrar:");
                if (nomeMarca != null && !nomeMarca.trim().isEmpty()) {
                    List<Veiculo> filtrados = veiculoDAO.buscarPorMarca(nomeMarca);
                    atualizarTabela(filtrados);
                }
            }
        });

        // Botão LIMPAR E REATUALIZAR TUDO (útil se você cadastrar uma nova marca em outra tela)
        btnLimpar.addActionListener(e -> {
            limparCampos();
            carregarComboMarcas(); // Recarrega o ComboBox caso o MarcaDAO tenha recebido novos itens
            atualizarTabela(veiculoDAO.listarTodos());
        });

        // Clique na tabela
        tabelaVeiculos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linhaSelecionada = tabelaVeiculos.getSelectedRow();
                if (linhaSelecionada >= 0) {
                    txtId.setText(modeloTabela.getValueAt(linhaSelecionada, 0).toString());
                    txtModelo.setText(modeloTabela.getValueAt(linhaSelecionada, 1).toString());
                    txtStatus.setText(modeloTabela.getValueAt(linhaSelecionada, 2).toString());
                    txtValor.setText(modeloTabela.getValueAt(linhaSelecionada, 3).toString());
                    
                    String nomeMarcaTabela = modeloTabela.getValueAt(linhaSelecionada, 4).toString();
                    for (int i = 0; i < comboMarcas.getItemCount(); i++) {
                        if (comboMarcas.getItemAt(i).getNome().equals(nomeMarcaTabela)) {
                            comboMarcas.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });
    }

    private void atualizarTabela(List<Veiculo> lista) {
        modeloTabela.setRowCount(0); 
        for (Veiculo v : lista) {
            String nomeMarca = (v.getMarca() != null) ? v.getMarca().getNome() : "Sem Marca";
            modeloTabela.addRow(new Object[]{v.getId(), v.getModelo(), v.getStatus(), v.getValor(), nomeMarca});
        }
    }

    private void limparCampos() {
        txtId.setText("");
        txtModelo.setText("");
        txtStatus.setText("");
        txtValor.setText("");
        if (comboMarcas.getItemCount() > 0) comboMarcas.setSelectedIndex(0);
        txtId.requestFocus();
    }

    // ✨ MUDANÇA ESSENCIAL AQUI: Povoamento automático usando o loop do Enum
    private void dadosIniciais() {
        int idContador = 1;

        // 1. Varre o MarcaEnum automaticamente e insere os valores dentro do MarcaDAO como objetos classe Marca
        for (MarcaEnum enumMarca : MarcaEnum.values()) {
            Marca m = new Marca(idContador, enumMarca);
            marcaDAO.salvar(m);
            idContador++;
        }

        // 2. Adiciona uma marca customizada para provar que a coexistência funciona
        Marca marcaCustom = new Marca(idContador, "Chevrolet");
        marcaDAO.salvar(marcaCustom);

        // 3. Cadastra veículos de teste vinculados às marcas criadas acima
        Marca toyota = marcaDAO.buscarPorId(4); // ID gerado pelo loop para o TOYOTA
        Veiculo v1 = new Veiculo("Corolla", 145000.0, toyota);
        v1.setId(1); v1.setStatus("Disponível");

        Veiculo v2 = new Veiculo("Onix Turbo", 98000.0, marcaCustom);
        v2.setId(2); v2.setStatus("Disponível");

        veiculoDAO.salvar(v1);
        veiculoDAO.salvar(v2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CadastrarVeiculo().setVisible(true);
        });
    }
}