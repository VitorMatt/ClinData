package br.edu.ifsc.fln.model;

public enum Status {

    AGENDADO("Agendado"),
    CONFIRMADO("Confirmado"),
    CONCLUIDO("Concluído"),
    CANCELADO("Cancelado");

    private final String descricao;

    Status(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static Status deDescricao(String texto) {
        for (Status status : values()) {
            if (status.descricao.equalsIgnoreCase(texto)) {
                return status;
            }
        }
        return AGENDADO;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
