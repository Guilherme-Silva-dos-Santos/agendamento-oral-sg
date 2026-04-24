# Sistema de Agendamento Odontologico

Aplicacao Java para gerenciamento de agenda de clinica odontologica, com API REST e painel web administrativo.

## Tecnologias

- Java 17+
- Spring Boot 3
- Maven
- MySQL
- HTML/CSS/JavaScript (painel em `static/admin`)

## Funcionalidades

- Login administrativo com sessao (`JSESSIONID`)
- Controle de acesso por perfil:
  - `CEO`: acesso total ao sistema
  - `GERENTE`: acesso total, exceto exclusao/inativacao de membros da equipe
  - `ATENDENTE`: agenda e indisponibilidades completas, cadastro de servicos e exportacao de relatorio em PDF
- Dashboard com metricas da agenda
- Listagem de compromissos com filtros
- Filtro de periodo para ver apenas uma data ou todos os compromissos
- Atualizacao de status (`PENDENTE`, `CONFIRMADO`, `CANCELADO`, `CONCLUIDO`)
- CRUD de profissionais
- CRUD de servicos
- Gestao de horarios bloqueados
- Cadastro de usuarios (somente para `CEO` e `GERENTE`)
- Exportacao de relatorio diario com layout profissional em PDF

## Estrutura principal

```text
src/main/java/br/com/agendamento/
├── AgendamentoApplication.java
├── api/
├── config/
├── controller/
├── dao/
├── model/
└── service/

src/main/resources/
├── application.properties
├── schema.sql
└── static/admin/
```

## Preparacao do banco

1. Inicie o MySQL localmente.
2. Execute `src/main/resources/schema.sql`.
3. Crie `src/main/resources/application.properties` a partir de `src/main/resources/application.properties.example` e preencha com os dados do seu ambiente.

Exemplo:

```properties
db.url=jdbc:mysql://localhost:3306/agendamento_odontologico
db.user=root
db.password=SUA_SENHA
server.port=${SERVER_PORT:8081}
```

### Migracao de perfis (obrigatorio para base antiga)

Se seu banco ainda estiver com tipos antigos (`admin`/`user`), execute:

- `MIGRACAO_PERFIS_USUARIO.sql`

O script converte:
- `admin -> ceo`
- `user -> atendente`

## Como executar

No Windows, na raiz do projeto:

- PowerShell: `.\run.ps1 -q -DskipTests spring-boot:run`
- CMD: `run.bat -q -DskipTests spring-boot:run`
- Maven instalado: `mvn spring-boot:run`

Acesse:

- `http://localhost:8081/`
- `http://localhost:8081/admin/index.html`

## Credenciais iniciais (seed)

- Email: `admin@clinica.com`
- Senha: `admin123`
- Perfil inicial: `ceo`

## API principal

- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `GET /api/admin/dashboard`
- `GET /api/admin/dashboard/relatorio-diario`
- `GET /api/admin/usuarios`
- `POST /api/admin/usuarios`
- `GET /api/admin/profissionais`
- `POST /api/admin/profissionais`
- `DELETE /api/admin/profissionais/{id}`
- `GET /api/admin/servicos`
- `POST /api/admin/servicos`
- `DELETE /api/admin/servicos/{id}`
- `GET /api/admin/bloqueios`
- `POST /api/admin/bloqueios`
- `DELETE /api/admin/bloqueios/{id}`
- `GET /api/agendamentos`
- `POST /api/agendamentos`
- `PATCH /api/agendamentos/{id}/status`

## Testes manuais

Use o roteiro em `GUIA_TESTES.txt`.

## Publicacao segura (Git/GitHub)

- Nao commitar senhas reais, tokens ou chaves.
- `application.properties` deve conter valores locais do ambiente.
- Arquivos de build (`target/`) e configuracoes locais de IDE devem ficar fora do commit.
