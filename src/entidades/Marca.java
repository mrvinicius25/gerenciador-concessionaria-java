package entidades;

public class Marca {
	
	private Integer id;
	private String nome;
	
	public Marca() {
		super();
	}
	
	public Marca(Integer id, String nome) {
		super();
		this.id = id;
		this.nome = nome;
	}

	// NOVO CONSTRUTOR: Permite criar uma Marca a partir do Enum
	public Marca(Integer id, MarcaEnum marcaEnum) {
		super();
		this.id = id;
		this.nome = marcaEnum.getNomeFormatado();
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

	// O Swing usa o toString para exibir o nome no ComboBox da tela de Veículos
	@Override
	public String toString() {
		return nome; 
	}
}