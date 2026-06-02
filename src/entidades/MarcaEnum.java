package entidades;

public enum MarcaEnum {
    BYD("BYD"),
    HONDA("Honda"),
    GAC("GAC"),
    TOYOTA("Toyota");

    private final String nomeFormatado;

    MarcaEnum(String nomeFormatado) {
        this.nomeFormatado = nomeFormatado;
    }

    public String getNomeFormatado() {
        return nomeFormatado;
    }
}