package daos;

import entidades.Cliente;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    // Instância única na memória
    private static ClienteDAO instance;
    private List<Cliente> listaClientes = new ArrayList<>();

    // Construtor privado impede que usem "new ClienteDAO()" fora daqui
    private ClienteDAO() {}

    // Método global para pegar a instância única
    public static synchronized ClienteDAO getInstance() {
        if (instance == null) {
            instance = new ClienteDAO();
        }
        return instance;
    }

    // 1. CREATE (Criar/Inserir Cliente)
    public void salvar(Cliente cliente) {
        listaClientes.add(cliente);
        System.out.println("Cliente " + cliente.getNome() + " salvo com sucesso!");
    }

    // 2. READ (Ler/Buscar Todos)
    public List<Cliente> listarTodos() {
        return new ArrayList<>(listaClientes); // Retorna uma cópia para proteger a lista original
    }

    // 2. READ (Buscar por ID)
    public Cliente buscarPorId(Integer id) {
        for (Cliente c : listaClientes) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null; // Retorna null se não encontrar o cliente
    }

    // 3. UPDATE (Atualizar)
    public boolean atualizar(Integer id, Cliente clienteAtualizado) {
        Cliente clienteExistente = buscarPorId(id);
        
        if (clienteExistente != null) {
            clienteExistente.setNome(clienteAtualizado.getNome());
            clienteExistente.setRenda(clienteAtualizado.getRenda());
            System.out.println("Cliente com ID " + id + " atualizado com sucesso!");
            return true;
        }
        
        System.out.println("Cliente com ID " + id + " não encontrado para atualização.");
        return false;
    }

    // 4. DELETE (Deletar)
    public boolean deletar(Integer id) {
        Cliente cliente = buscarPorId(id);
        
        if (cliente != null) {
            listaClientes.remove(cliente);
            System.out.println("Cliente com ID " + id + " removido com sucesso!");
            return true;
        }
        
        System.out.println("Cliente com ID " + id + " não encontrado para remoção.");
        return false;
    }
}
