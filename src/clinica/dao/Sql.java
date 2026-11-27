package clinica.dao;

/** Utilitários SQL compartilhados pelos DAOs. */
final class Sql {

    private Sql() {
    }

    /**
     * Monta o padrão de um LIKE "contém", escapando %, _ e \ digitados pelo usuário
     * para que sejam tratados como texto comum (use com ESCAPE '\').
     */
    static String like(String filtro) {
        String f = filtro == null ? "" : filtro;
        f = f.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + f + "%";
    }
}
