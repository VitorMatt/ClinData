package br.edu.ifsc.fln.model;

public enum StatusProcedimento {

    PENDENTE("Pendente"),
    EM_ANDAMENTO("Em andamento"),
    CONCLUIDO("Concluído");

    private final String descricao;

    StatusProcedimento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static StatusProcedimento deDescricao(String texto) {
        for (StatusProcedimento status : values()) {
            if (status.descricao.equalsIgnoreCase(texto)) {
                return status;
            }
        }
        return PENDENTE;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
