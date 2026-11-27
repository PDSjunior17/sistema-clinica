package clinica;

import clinica.db.Conexao;

public class Main {
    public static void main(String[] args) throws Exception {
        Conexao.criarTabelas();
        System.out.println("Banco de dados inicializado.");
    }
}
