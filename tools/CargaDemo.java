import clinica.dao.ConsultaDAO;
import clinica.dao.MedicoDAO;
import clinica.dao.PacienteDAO;
import clinica.db.Conexao;
import clinica.model.Consulta;
import clinica.model.Medico;
import clinica.model.Paciente;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * Ferramenta de teste de volume: preenche o banco com dados fictícios e mede tempos.
 * Uso: java CargaDemo [pacientes] [medicos] [consultas]   (padrão: 1000 30 3000)
 * Grava em clinica.db na pasta atual; use o script carga_demo.sh / carga_demo.bat, que roda em teste_carga/.
 */
public class CargaDemo {

    private static final String[] NOMES = {"Ana", "Bruno", "Carla", "Daniel", "Eduarda", "Felipe", "Gabriela", "Henrique",
            "Isabela", "João", "Karina", "Lucas", "Mariana", "Nicolas", "Olívia", "Paulo", "Rafaela", "Samuel", "Tatiane", "Vitor"};
    private static final String[] SOBRENOMES = {"Silva", "Souza", "Oliveira", "Santos", "Pereira", "Lima", "Costa", "Ribeiro",
            "Almeida", "Carvalho", "Gomes", "Martins", "Araújo", "Barbosa", "Rocha", "Dias", "Moreira", "Cardoso", "Teixeira"};
    private static final String[] ESPECIALIDADES = {"Cardiologia", "Pediatria", "Dermatologia", "Ortopedia", "Ginecologia",
            "Neurologia", "Oftalmologia", "Clínica Geral", "Psiquiatria", "Endocrinologia", "Urologia"};

    public static void main(String[] args) throws Exception {
        int nPac = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        int nMed = args.length > 1 ? Integer.parseInt(args[1]) : 30;
        int nCon = args.length > 2 ? Integer.parseInt(args[2]) : 3000;
        Random r = new Random(42);
        DateTimeFormatter dh = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        DateTimeFormatter d = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Conexao.criarTabelas();
        PacienteDAO pd = new PacienteDAO();
        MedicoDAO md = new MedicoDAO();
        ConsultaDAO cd = new ConsultaDAO();

        long t0 = System.nanoTime();
        int okPac = 0, okMed = 0, okCon = 0;
        for (int i = 0; i < nPac; i++) {
            String nome = NOMES[r.nextInt(NOMES.length)] + " " + SOBRENOMES[r.nextInt(SOBRENOMES.length)]
                    + " " + SOBRENOMES[r.nextInt(SOBRENOMES.length)];
            String cpf = String.format("%011d", 30_000_000_000L + (r.nextLong() & Long.MAX_VALUE) % 60_000_000_000L);
            String nasc = LocalDate.of(1940 + r.nextInt(75), 1 + r.nextInt(12), 1 + r.nextInt(28)).format(d);
            try {
                pd.inserir(new Paciente(nome, cpf, nasc, "(11) 9" + String.format("%04d-%04d", r.nextInt(10000), r.nextInt(10000))));
                okPac++;
            } catch (SQLException e) { /* CPF repetido: ignora e segue */ }
        }
        for (int i = 0; i < nMed; i++) {
            String nome = (r.nextBoolean() ? "Dr. " : "Dra. ") + NOMES[r.nextInt(NOMES.length)] + " " + SOBRENOMES[r.nextInt(SOBRENOMES.length)];
            try {
                md.inserir(new Medico(nome, "CRM-SP " + (100000 + r.nextInt(900000)), ESPECIALIDADES[r.nextInt(ESPECIALIDADES.length)]));
                okMed++;
            } catch (SQLException e) { /* CRM repetido: ignora e segue */ }
        }
        List<Paciente> ps = pd.buscar("");
        List<Medico> ms = md.buscar("");
        for (int i = 0; i < nCon && !ps.isEmpty() && !ms.isEmpty(); i++) {
            Paciente p = ps.get(r.nextInt(ps.size()));
            Medico m = ms.get(r.nextInt(ms.size()));
            String quando = LocalDateTime.now().toLocalDate().plusDays(r.nextInt(120) - 20)
                    .atTime(8 + r.nextInt(10), r.nextBoolean() ? 0 : 30).format(dh);
            try {
                cd.inserir(new Consulta(p.getId(), m.getId(), quando, ""));
                okCon++;
            } catch (SQLException e) { /* médico já ocupado nesse horário: ignora */ }
        }
        long tIns = (System.nanoTime() - t0) / 1_000_000;

        long t1 = System.nanoTime();
        int achados = pd.buscar("Silva").size();
        long tBuscaP = (System.nanoTime() - t1) / 1_000_000;
        t1 = System.nanoTime();
        int totalCon = cd.buscar("").size();
        long tListaC = (System.nanoTime() - t1) / 1_000_000;

        System.out.printf("Inseridos: %d pacientes, %d médicos, %d consultas em %d ms%n", okPac, okMed, okCon, tIns);
        System.out.printf("Busca de pacientes por \"Silva\" (%d resultados): %d ms%n", achados, tBuscaP);
        System.out.printf("Listagem de todas as consultas (%d linhas): %d ms%n", totalCon, tListaC);
    }
}
