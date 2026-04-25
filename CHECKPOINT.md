# Checkpoint do sistema (visao para novo integrante)

## Contexto atual

Projeto de agendamento odontologico evoluiu de console para API REST com painel web administrativo.
O ponto de entrada principal em producao/desenvolvimento web e `AgendamentoApplication` (Spring Boot), enquanto `App.java` permanece como legado para console/demo.

## Stack em uso

- Java 17
- Spring Boot 3
- MySQL
- Front-end estatico (`static/admin`) com HTML/CSS/JS

## O que ja foi implementado

- Login administrativo com sessao (cookie de sessao).
- Controle de acesso por perfil:
  - `CEO`: acesso total.
  - `GERENTE`: acesso total, exceto exclusao/inativacao de membros da equipe.
  - `ATENDENTE`: pode adicionar servicos, exportar PDF, e possui acesso completo a agenda e indisponibilidades.
- Dashboard com metricas principais.
- Agenda com filtros, inclusive filtro para listar todos os compromissos.
- CRUD de profissionais, servicos e bloqueios de horario.
- Relatorio diario na tela **Visao geral** com:
  - total de consultas do dia;
  - tabela de consultas do dia.
- Exportacao do relatorio para PDF via impressao do navegador, com layout profissional.

## Correcao tecnica aplicada apos reinicio do ambiente

- Ao reiniciar e compilar, ocorreu erro de construtor em `App.java` porque `AdminService` passou a exigir `JavaMailSender`.
- Correcao aplicada: `App.java` foi atualizado para instanciar `JavaMailSenderImpl` e repassar no construtor.
- Resultado esperado: compilacao volta a funcionar sem erro de assinatura de construtor.
- Em seguida, no `spring-boot:run`, surgiu erro de inicializacao por ausencia de bean `JavaMailSender`.
- Correcao aplicada: criado bean fallback em `AppConfig` com `@ConditionalOnMissingBean(JavaMailSender.class)`.
- Resultado esperado: aplicacao sobe mesmo sem SMTP configurado; envio de e-mail continua retornando erro amigavel ate configurar `spring.mail.*`.
- Em nova tentativa de `spring-boot:run`, ocorreu falha por `Port 8080 was already in use`.
- Correcao aplicada: `server.port` passou a ser configuravel por variavel de ambiente com fallback seguro: `server.port=${SERVER_PORT:8081}`.
- Resultado esperado: app sobe por padrao na porta `8081` e pode usar outra porta via `SERVER_PORT`.

## Endpoints principais

- `GET /api/admin/dashboard`
- `GET /api/admin/dashboard/relatorio-diario`
- `GET /api/admin/usuarios`
- `POST /api/admin/usuarios`
- `GET|POST|PATCH /api/agendamentos`
- `GET|POST|DELETE /api/admin/bloqueios`

## Arquivos principais alterados nesta etapa

- `src/main/java/br/com/agendamento/service/AdminService.java`
- `src/main/java/br/com/agendamento/api/AdminRestController.java`
- `src/main/java/br/com/agendamento/controller/AdminController.java`
- `src/main/java/br/com/agendamento/dao/UsuarioDao.java`
- `src/main/java/br/com/agendamento/config/AppConfig.java`
- `src/main/java/br/com/agendamento/api/RestExceptionHandler.java`
- `src/main/resources/static/admin/index.html`
- `src/main/resources/static/admin/assets/js/app.js`
- `src/main/resources/static/admin/assets/css/admin.css`
- `pom.xml`

## Decisao de produto (simplificacao)

- Funcionalidade de envio de relatorio por e-mail foi removida para reduzir complexidade operacional.
- O fluxo da **Visao geral** permanece com foco em consulta do dia e exportacao para PDF.
- Foram removidos botao/painel de envio no front e endpoint/servico correspondente no back.
- Dependencia `spring-boot-starter-mail` foi retirada do `pom.xml`.
- Configuracao SMTP e credenciais locais deixam de ser necessarias para o sistema funcionar.

## Cadastro de usuarios e regras de exibicao

- Nova tela de **Usuarios** no painel web para listar e cadastrar contas.
- Menu/tela de cadastro de usuarios aparece somente para logins `CEO` e `GERENTE`.
- Regra adicional: somente `CEO` pode cadastrar outro usuario `CEO`.
- Validacoes no cadastro: nome, e-mail, senha e perfil obrigatorios; e-mail unico; bloqueio de segundo CEO.

## Migracao de banco para novos perfis

- `schema.sql` foi atualizado para `tipo ENUM('ceo','gerente','atendente')`.
- Script de migracao criado: `MIGRACAO_PERFIS_USUARIO.sql`.
- O script converte dados legados:
  - `admin` -> `ceo`
  - `user` -> `atendente`

## Proximos passos recomendados

- Validar o layout do PDF em navegadores diferentes (Chrome/Edge) e em impressoras reais.
- Criar perfis de permissao adicionais (ex.: `GESTOR`, `OPERADOR`) para reduzir uso de `ADMIN`.
- Adicionar trilha de auditoria para exportacoes relevantes (quem gerou, quando).
