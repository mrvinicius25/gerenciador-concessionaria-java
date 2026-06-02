package daos;

import entidades.Marca;
import java.util.ArrayList;
import java.util.List;

public class MarcaDAO {
    private static MarcaDAO instance;
    private List<Marca> listaMarcas = new ArrayList<>();

    private MarcaDAO() {}

    public static synchronized MarcaDAO getInstance() {
        if (instance == null) {
            instance = new MarcaDAO();
        }
        return instance;
    }
    // ... (Mantenha o restante dos métodos iguais)

    // 1. CREATE (Salvar Marca)
    public void salvar(Marca marca) {
        listaMarcas.add(marca);
        System.out.println("Marca \"" + marca.getNome() + "\" salva com sucesso!");
    }

    // 2. READ (Listar Todas)
    public List<Marca> listarTodas() {
        return new ArrayList<>(listaMarcas); // Retorna uma cópia da lista
    }

    // 2. READ (Buscar por ID)
    public Marca buscarPorId(Integer id) {
        for (Marca m : listaMarcas) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null; // Retorna null se não encontrar
    }

    // 3. UPDATE (Alterar)
    public boolean atualizar(Integer id, Marca marcaAtualizada) {
        Marca marcaExistente = buscarPorId(id);
        
        if (marcaExistente != null) {
            marcaExistente.setNome(marcaAtualizada.getNome());
            System.out.println("Marca com ID " + id + " atualizada com sucesso!");
            return true;
        }
        
        System.out.println("Marca com ID " + id + " não encontrada para atualização.");
        return false;
    }

    // 4. DELETE (Deletar)
    public boolean deletar(Integer id) {
        Marca marca = buscarPorId(id);
        
        if (marca != null) {
            listaMarcas.remove(marca);
            System.out.println("Marca com ID " + id + " removida com sucesso!");
            return true;
        }
        
        System.out.println("Marca com ID " + id + " não encontrada para remoção.");
        return false;
    }
}