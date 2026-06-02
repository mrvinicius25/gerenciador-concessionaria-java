package telas;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipal extends JFrame {

    public MenuPrincipal() {
        setTitle("Sistema de Concessionária e Locação");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 1, 10, 10));

        JButton btnClientes = new JButton("Gerenciar Clientes");
        JButton btnVeiculos = new JButton("Gerenciar Veículos");
        JButton btnAluguel = new JButton("Módulo de Locação (Aluguel)");

        add(btnClientes);
        add(btnVeiculos);
        add(btnAluguel);

        // Eventos para abrir as telas mantendo a mesma memória viva
        btnClientes.addActionListener(e -> {
            CadastrarCliente tela = new CadastrarCliente();
            tela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Não fecha o sistema todo ao fechar a janela
            tela.setVisible(true);
        });

        btnVeiculos.addActionListener(e -> {
            CadastrarVeiculo tela = new CadastrarVeiculo();
            tela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            tela.setVisible(true);
        });

        btnAluguel.addActionListener(e -> {
            EfetuarAluguel tela = new EfetuarAluguel();
            tela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            tela.setVisible(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MenuPrincipal().setVisible(true));
    }
}