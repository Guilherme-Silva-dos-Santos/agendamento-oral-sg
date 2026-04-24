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
- Dashboard com metricas da agenda
- Listagem de compromissos com filtros
- Filtro de periodo para ver apenas uma data ou todos os compromissos
- Atualizacao de status (`PENDENTE`, `CONFIRMADO`, `CANCELADO`, `CONCLUIDO`)
- CRUD de profissionais
- CRUD de servicos
- Gestao de horarios bloqueados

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
server.port=8080
```

## Como executar

No Windows, na raiz do projeto:

- PowerShell: `.\run.ps1 spring-boot:run`
- CMD: `run.bat spring-boot:run`
- Maven instalado: `mvn spring-boot:run`

Acesse:

- `http://localhost:8080/`
- `http://localhost:8080/admin/index.html`

## Credenciais iniciais (seed)

- Email: `admin@clinica.com`
- Senha: `admin123`

## API principal

- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `GET /api/admin/dashboard`
- `GET /api/agendamentos`
- `PATCH /api/agendamentos/{id}/status`

## Testes manuais

Use o roteiro em `GUIA_TESTES.txt`.

## Publicacao segura (Git/GitHub)

- Nao commitar senhas reais, tokens ou chaves.
- `application.properties` deve conter valores locais do ambiente.
- Arquivos de build (`target/`) e configuracoes locais de IDE devem ficar fora do commit.
