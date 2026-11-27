package clinica.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Validação centralizada dos dados. É chamada pelos DAOs antes de qualquer gravação,
 * de modo que a regra vale mesmo que a interface seja contornada (defesa em profundidade).
 * Lança {@link IllegalArgumentException} com mensagem pronta para o usuário.
 */
public final class Validacao {

    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    public static final int MAX_NOME = 100;
    public static final int MAX_TEXTO = 200;
    public static final int MAX_OBS = 500;

    private Validacao() {
    }

    /** Remove espaços nas pontas e rejeita caracteres de controle ou texto longo demais. */
    public static String texto(String valor, String campo, int max, boolean obrigatorio) {
        String v = valor == null ? "" : valor.trim();
        if (obrigatorio && v.isEmpty()) {
            throw new IllegalArgumentException("Informe: " + campo + ".");
        }
        if (v.length() > max) {
            throw new IllegalArgumentException(campo + " deve ter no máximo " + max + " caracteres.");
        }
        for (int i = 0; i < v.length(); i++) {
            if (Character.isISOControl(v.charAt(i))) {
                throw new IllegalArgumentException(campo + " contém caracteres inválidos.");
            }
        }
        return v;
    }

    public static String cpf(String valor) {
        String v = valor == null ? "" : valor.replaceAll("\\D", "");
        if (v.length() != 11) {
            throw new IllegalArgumentException("O CPF deve ter 11 dígitos.");
        }
        return v;
    }

    /** Data de nascimento: vazia ou dd/mm/aaaa, não futura. */
    public static String dataNascimento(String valor) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) {
            return v;
        }
        try {
            if (LocalDate.parse(v, DATA).isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("A data de nascimento não pode ser futura.");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data de nascimento inválida. Use dd/mm/aaaa.");
        }
        return v;
    }

    /** Data/hora da consulta no formato dd/mm/aaaa hh:mm. */
    public static String dataHora(String valor) {
        String v = valor == null ? "" : valor.trim();
        try {
            LocalDateTime.parse(v, DATA_HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data/hora inválida. Use dd/mm/aaaa hh:mm.");
        }
        return v;
    }

    public static Paciente validar(Paciente p) {
        p.setNome(texto(p.getNome(), "nome do paciente", MAX_NOME, true));
        p.setCpf(cpf(p.getCpf()));
        p.setDataNascimento(dataNascimento(p.getDataNascimento()));
        p.setTelefone(texto(p.getTelefone(), "telefone", 30, false));
        return p;
    }

    public static Medico validar(Medico m) {
        m.setNome(texto(m.getNome(), "nome do médico", MAX_NOME, true));
        m.setCrm(texto(m.getCrm(), "CRM", 30, true));
        m.setEspecialidade(texto(m.getEspecialidade(), "especialidade", MAX_NOME, true));
        return m;
    }

    public static Consulta validar(Consulta c) {
        c.setDataHora(dataHora(c.getDataHora()));
        c.setObservacoes(texto(c.getObservacoes(), "observações", MAX_OBS, false));
        return c;
    }
}
