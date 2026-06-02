package entidades;

public class Aluguel {
	
	private Cliente cli;
	private Veiculo vei;
	private Integer qtDias;
	private Double aluvalor;
	
	public Aluguel() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Cliente getCli() {
		return cli;
	}

	public void setCli(Cliente cli) {
		this.cli = cli;
	}

	public Veiculo getVei() {
		return vei;
	}

	public void setVei(Veiculo vei) {
		this.vei = vei;
	}

	public Integer getQtDias() {
		return qtDias;
	}

	public void setQtDias(Integer qtDias) {
		this.qtDias = qtDias;
	}

	public Double getAluvalor() {
		return aluvalor;
	}

	public void setAluvalor(Double aluvalor) {
		this.aluvalor = aluvalor;
	}
	
	public void alugar() {
		aluvalor = qtDias * vei.getValor();
		vei.setStatus("Alugado");
	}
	
	public void devolver() {
		vei.setStatus("Disponível");
	}

	public Aluguel(Cliente cli, Veiculo vei, Integer qtDias, Double valor) {
		super();
		this.cli = cli;
		this.vei = vei;
		this.qtDias = qtDias;
		this.aluvalor = valor;
	}
	
}
