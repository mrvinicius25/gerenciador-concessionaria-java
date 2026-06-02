package daos;

import entidades.Aluguel;
import java.util.ArrayList;
import java.util.List;

public class AluguelDAO {
    private static AluguelDAO instance;
    private List<Aluguel> listaAlugueis = new ArrayList<>();

    private AluguelDAO() {}

    public static synchronized AluguelDAO getInstance() {
        if (instance == null) {
            instance = new AluguelDAO();
        }
        return instance;
    }
    
    // 1. CREATE (Efetuar/Salvar Aluguel)
    public void salvar(Aluguel aluguel) {
        // Dispara a regra de negócio da própria classe Aluguel (calcula valor e muda status do veículo)
        aluguel.alugar(); 
        
        listaAlugueis.add(aluguel);
        System.out.println("Aluguel do veículo " + aluguel.getVei().getModelo() + 
                           " para o cliente " + aluguel.getCli().getNome() + " registrado com sucesso!");
    }

    // 2. READ (Listar Todos os Aluguéis)
    public List<Aluguel> listarTodos() {
        return new ArrayList<>(listaAlugueis); // Retorna uma cópia por segurança
    }

    // 2. READ (Buscar por Cliente e Veículo - Identificador Único do Aluguel)
    public Aluguel buscarPorChave(Integer idCliente, Integer idVeiculo) {
        for (Aluguel a : listaAlugueis) {
            if (a.getCli().getId().equals(idCliente) && a.getVei().getId().equals(idVeiculo)) {
                return a;
            }
        }
        return null; // Retorna null se não encontrar o contrato de aluguel
    }

    // 2. READ (Buscar todos os aluguéis de um cliente específico)
    public List<Aluguel> listarPorCliente(Integer idCliente) {
        List<Aluguel> filtrados = new ArrayList<>();
        for (Aluguel a : listaAlugueis) {
            if (a.getCli().getId().equals(idCliente)) {
                filtrados.add(a);
            }
        }
        return filtrados;
    }

    // 3. UPDATE (Atualizar quantidade de dias e recalcular)
    public boolean atualizarDias(Integer idCliente, Integer idVeiculo, Integer novosDias) {
        Aluguel aluguelExistente = buscarPorChave(idCliente, idVeiculo);
        
        if (aluguelExistente != null) {
            aluguelExistente.setQtDias(novosDias);
            // Executa a regra novamente para atualizar o valor total baseado nos novos dias
            aluguelExistente.alugar(); 
            System.out.println("Contrato de aluguel atualizado com sucesso!");
            return true;
        }
        
        System.out.println("Aluguel não encontrado para atualização.");
        return false;
    }

    // 4. DELETE (Finalizar Aluguel / Registrar Devolução)
    public boolean devolverVeiculo(Integer idCliente, Integer idVeiculo) {
        Aluguel aluguel = buscarPorChave(idCliente, idVeiculo);
        
        if (aluguel != null) {
            // Dispara a regra de negócio para voltar o status do veículo para "Disponível"
            aluguel.devolver(); 
            
            // Remove o aluguel da lista ativa (ou simula a baixa no contrato)
            listaAlugueis.remove(aluguel);
            System.out.println("Devolução concluída. Veículo liberado!");
            return true;
        }
        
        System.out.println("Contrato de aluguel não encontrado para devolução.");
        return false;
    }
}