# Sistema para Clínica

Sistema em Java (Swing + JDBC + SQLite) — Etapa 3, Atividade Integradora.
Permite **inserir**, **consultar** e **excluir** pacientes, médicos e consultas, com dashboard,
calendário para datas e relógio digital para horários. Funciona em Linux e Windows.

## Como executar

Requisito: **JDK 17 ou superior** no PATH. As bibliotecas já estão em `lib/`; o banco (SQLite) é só o arquivo `clinica.db`, criado na primeira execução.

| Sistema | Comando |
|---|---|
| Linux / macOS | `./run.sh` (se necessário: `chmod +x *.sh`) |
| Windows | `run.bat` |

`build.sh` / `build.bat` apenas compilam (saída em `out/`).

## Funcionalidades

- **Dashboard:** totais, gráfico (por especialidade, 7 ou 14 dias) e próximas consultas.
- **Pacientes e Médicos:** cadastro, busca e exclusão.
- **Consultas:** agendamento (paciente, médico, data no calendário, horário digital), busca e exclusão; não permite dois agendamentos do mesmo médico no mesmo horário.
- Validações, mensagens de erro claras e consultas SQL sempre parametrizadas (sem SQL injection).

## Estrutura

```
src/clinica/   Main, db/ (conexão), model/ (dados e validação), dao/ (SQL), ui/ (telas)
lib/           bibliotecas .jar
tools/         CargaDemo.java — teste de volume
(PDFs)        publicados nas Releases do GitHub
```

## Documentação

- **[Documentacao_Sistema_Clinica.pdf](https://github.com/PDSjunior17/sistema-clinica/releases/latest)** (baixar em Releases) — documentação técnica completa (arquitetura, banco, manual com capturas de tela, todo o código explicado, segurança, testes).
- [Apresentacao_Versao_Moderna.pdf](https://github.com/PDSjunior17/sistema-clinica/releases/latest) (baixar em Releases) — apresentação passo a passo com capturas de tela.

## Teste de volume

`./carga_demo.sh [pacientes] [medicos] [consultas]` (ou `carga_demo.bat`) preenche um banco **de teste**
em `teste_carga/clinica.db` com dados fictícios (padrão: 1000 pacientes, 30 médicos, 3000 consultas) e imprime os tempos.
O banco real não é tocado. Os dados usam sempre a mesma semente: para recomeçar, apague a pasta `teste_carga/`.
Os tempos dependem muito do disco (cada gravação abre e fecha o banco).
