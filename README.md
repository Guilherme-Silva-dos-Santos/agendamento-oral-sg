# Sistema de Agendamento para Clinica Odontologica - Java + MySQL

Aplicacao Java com arquitetura MVC para gerenciamento de agendamentos, profissionais, servicos e horarios bloqueados.

## Objetivo

Oferecer uma base de sistema real para clinicas e negocios de atendimento com:

- fluxo de agendamento para clientes;
- controle administrativo completo;
- validacoes de disponibilidade;
- persistencia em MySQL com JDBC.

## Stack Tecnologica

- Java 17+
- JDBC
- MySQL
- Maven

## Estrutura do Projeto

```text
src/
├── main/java/br/com/agendamento
│   ├── model
│   ├── dao
│   ├── connection
│   ├── service
│   ├── controller
│   └── view
└── main/resources
    ├── application.properties
    └── schema.sql
```

## Banco de Dados

O arquivo `src/main/resources/schema.sql` cria:

- tabelas `usuarios`, `profissionais`, `servicos`, `agendamentos`, `horarios_bloqueados`;
- chaves estrangeiras de integridade;
- dados iniciais para teste (admin, profissionais, servicos e bloqueios).

## Como Executar

1. Garanta que o MySQL Server esteja rodando.
2. Execute o script `src/main/resources/schema.sql` no MySQL Workbench.
3. Configure credenciais em `src/main/resources/application.properties`.
4. Abra e execute a classe `br.com.agendamento.App`.

Exemplo de `application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/agendamento_odontologico
db.user=root
db.password=sua_senha
```

## Funcionalidades Implementadas

### Area do Cliente (console)

- novo agendamento com validacao de entrada;
- validacao de dados do cliente (nome, email, telefone);
- bloqueio de conflito de horario ocupado;
- bloqueio de horario indisponivel.

### Area Administrativa (console)

- login administrativo;
- dashboard com total de agendamentos e agendamentos do dia;
- listagem de agendamentos com filtros por data, profissional e status;
- atualizacao de status do agendamento (confirmado, cancelado, concluido);
- CRUD de profissionais (cadastrar, listar, atualizar, inativar);
- CRUD de servicos (cadastrar, listar, atualizar, inativar);
- gerenciamento de horarios bloqueados (cadastrar, listar, remover).

## Credenciais e Dados Iniciais

- Admin: `admin@clinica.com`
- Senha: `admin123`

IDs iniciais para testes:

- Profissionais: `1`, `2`, `3`
- Servicos: `1`, `2`, `3`, `4`, `5`

## Guia de Testes

Para um roteiro completo de validacao, consulte `GUIA_TESTES.txt`.

## Proximos Passos Recomendados

- adicionar testes automatizados (service/dao);
- aplicar hash de senha (ex.: BCrypt);
- evoluir de console para API REST (Spring Boot) mantendo a regra de negocio atual.
