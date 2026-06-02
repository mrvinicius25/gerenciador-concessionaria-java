package daos;

import entidades.Veiculo;
import java.util.ArrayList;
import java.util.List;

public class VeiculoDAO {
    private static VeiculoDAO instance;
    private List<Veiculo> listaVeiculos = new ArrayList<>();

    private VeiculoDAO() {}

    public static synchronized VeiculoDAO getInstance() {
        if (instance == null) {
            instance = new VeiculoDAO();
        }
        return instance;
    }
    // ... (Mantenha o restante dos métodos iguais)

    // 1. CREATE (Salvar Veículo)
    public void salvar(Veiculo veiculo) {
        listaVeiculos.add(veiculo);
        System.out.println("Veículo \"" + veiculo.getModelo() + "\" cadastrado com sucesso!");
    }

    // 2. READ (Listar Todos)
    public List<Veiculo> listarTodos() {
        return new ArrayList<>(listaVeiculos); // Retorna uma cópia para segurança
    }

    // 2. READ (Buscar por ID)
    public Veiculo buscarPorId(Integer id) {
        for (Veiculo v : listaVeiculos) {
            if (v.getId().equals(id)) {
                return v;
            }
        }
        return null; // Retorna null se não encontrar
    }

    // ⭐ MÉTODO SOLICITADO: Pesquisar veículos por Marca (Filtro por nome da marca)
    public List<Veiculo> buscarPorMarca(String nomeMarca) {
        List<Veiculo> filtrados = new ArrayList<>();
        
        for (Veiculo v : listaVeiculos) {
            // Verifica se o veículo tem uma marca vinculada e faz a comparação (ignorando maiúsculas/minúsculas)
            if (v.getMarca() != null && v.getMarca().getNome().equalsIgnoreCase(nomeMarca)) {
                filtrados.add(v);
            }
        }
        
        return filtrados;
    }

    // 3. UPDATE (Alterar)
    public boolean atualizar(Integer id, Veiculo veiculoAtualizado) {
        Veiculo veiculoExistente = buscarPorId(id);
        
        if (veiculoExistente != null) {
            veiculoExistente.setModelo(veiculoAtualizado.getModelo());
            veiculoExistente.setStatus(veiculoAtualizado.getStatus());
            veiculoExistente.setValor(veiculoAtualizado.getValor());
            veiculoExistente.setMarca(veiculoAtualizado.getMarca()); // Atualiza o vínculo da marca
            
            System.out.println("Veículo com ID " + id + " atualizado com sucesso!");
            return true;
        }
        
        System.out.println("Veículo com ID " + id + " não encontrado para atualização.");
        return false;
    }

    // 4. DELETE (Deletar)
    public boolean deletar(Integer id) {
        Veiculo veiculo = buscarPorId(id);
        
        if (veiculo != null) {
            listaVeiculos.remove(veiculo);
            System.out.println("Veículo com ID " + id + " removido com sucesso!");
            return true;
        }
        
        System.out.println("Veículo com ID " + id + " não encontrado para remoção.");
        return false;
    }
}