package entidades;

public class Cliente {
	
	private Integer id;
	private String nome;
	private Double renda;
	
	public Cliente() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Cliente(Integer id, String nome, Double renda) {
		super();
		this.id = id;
		this.nome = nome;
		this.renda = renda;
	}
	
	public Integer getId() {
		return id;
	}
	
	public void setId(Integer id) {
		this.id = id;
	}
	
	public String getNome() {
		return nome;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public Double getRenda() {
		return renda;
	}
	
	public void setRenda(Double renda) {
		this.renda = renda;
	}

	@Override
	public String toString() {
	    return this.nome; // Faz o ComboBox mostrar apenas o nome do cliente
	}
	
	
}
