package entidades;

public class Veiculo {
	
	private Integer id;
	private String modelo;
	private String status;
	private Double valor;
	private Marca marca;
	
	public Veiculo() {
		super();
	}
	
	public Veiculo(String modelo, Double valor, Marca marca) {
		super();
		this.modelo = modelo;
		this.valor = valor;
		this.marca = marca;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getModelo() {
		return modelo;
	}

	public void setModelo(String modelo) {
		this.modelo = modelo;
	}

	public Double getValor() {
		return valor;
	}

	public void setValor(Double valor) {
		this.valor = valor;
	}

	public Marca getMarca() {
		return marca;
	}

	public void setMarca(Marca marca) {
		this.marca = marca;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
	    return this.modelo + " (" + this.status + ")"; // Mostra o carro e o status no Combo
	}
	
	
}
