# BusPoint

Sistema web de gestão do **transporte escolar**. Ele conecta **alunos**, **motoristas** e **administradores**: a administração organiza ônibus, rotas, pontos de parada e viagens; o motorista conduz a viagem e registra quem embarcou e desembarcou; o aluno acompanha a viagem do dia e confirma o próprio embarque.

![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Supabase-336791)
![JWT](https://img.shields.io/badge/Autentica%C3%A7%C3%A3o-JWT-black)

<p align="center">
  <img src="docs/img/admin-painel.png" alt="Painel do administrador do BusPoint" width="900">
</p>

## Sumário

- [Capturas de tela: como o sistema é utilizado](#capturas-de-tela-como-o-sistema-é-utilizado)
- [Funcionalidades](#funcionalidades)
- [Do cadastro à viagem: o fluxo completo](#do-cadastro-à-viagem-o-fluxo-completo)
- [Tecnologias](#tecnologias)
- [Como rodar](#como-rodar)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Documentação](#documentação)
- [Segurança](#segurança)

## Capturas de tela: como o sistema é utilizado

### Acesso

A página inicial apresenta o sistema e leva ao login ou ao cadastro de aluno.

<p align="center">
  <img src="docs/img/pagina-inicial.png" alt="Página inicial do BusPoint" width="900">
</p>

Quem já tem conta entra com **e-mail e senha**. O **aluno** pode criar a própria conta em **Cadastre-se**; o cadastro fica *aguardando aprovação* até a administração ativá-lo.

<p align="center">
  <img src="docs/img/login.png" alt="Tela de login" width="49%">
  <img src="docs/img/cadastro.png" alt="Tela de cadastro de aluno" width="49%">
</p>

### Administrador

**Painel.** Mostra as viagens do dia (com o ônibus avançando conforme o andamento e quantos alunos estão a bordo), o que precisa de atenção (cadastros aguardando aprovação, viagens de amanhã) e gráficos de pizza com o resumo do dia, dos alunos e das rotas.

**Aprovar cadastros.** Em **Alunos** e **Motoristas**, quem acabou de se cadastrar aparece como *aguardando aprovação*. A administração ativa quem pode usar o sistema.

<p align="center">
  <img src="docs/img/admin-aprovar-cadastros.png" alt="Lista de alunos com cadastro aguardando aprovação" width="900">
</p>

**Rotas, pontos e alunos.** Em **Rotas**, a administração cria e ativa ou inativa as rotas. Em **Gerenciar pontos e alunos**, define os pontos de parada na ordem do percurso e vincula os alunos à rota.

<p align="center">
  <img src="docs/img/admin-rotas.png" alt="Lista de rotas do administrador" width="900">
</p>

**Pontos de parada com o Google Maps.** Ao cadastrar um ponto, o botão **Pesquisar no Google Maps** abre o mapa com o endereço. Basta copiar as coordenadas do local e colar no campo *Latitude*: latitude e longitude são preenchidas juntas.

<p align="center">
  <img src="docs/img/admin-ponto-mapa.png" alt="Cadastro de ponto de parada com o botão do Google Maps" width="700">
</p>

**Agendar viagens de uma vez.** Em vez de criar viagem por viagem, o administrador escolhe a rota, o motorista, o ônibus, o horário, o período e os dias da semana. O sistema mostra quantas viagens serão criadas e ignora datas que já existem.

<p align="center">
  <img src="docs/img/admin-agendar-viagens.png" alt="Agendamento de várias viagens de uma só vez" width="700">
</p>

### Motorista (feito para o celular)

**Início.** O ônibus mostra, em tempo real, os alunos que vão embarcando. O botão muda conforme a viagem: *Iniciar viagem*, *Controlar embarques* ou *Ver resumo*. Abaixo ficam os pontos de parada, cada um com um botão para abrir o local no Google Maps.

**Viagem atual.** Para cada aluno, o motorista registra **Embarcou** e depois **Desembarcou**. Ao encerrar a viagem, quem ainda estiver a bordo é desembarcado automaticamente.

<p align="center">
  <img src="docs/img/motorista-inicio.png" alt="Início do motorista com o ônibus enchendo de alunos" width="32%">
  <img src="docs/img/motorista-viagem.png" alt="Controle de passageiros da viagem atual" width="32%">
</p>

### Aluno (feito para o celular)

O **Início** é a **viagem de hoje**: horário, rota, ônibus e motorista. Quando o motorista inicia a viagem, o aluno tem **10 minutos** para tocar em **Embarcar**; depois disso só o motorista pode registrar. Já a bordo, aparece apenas o botão **Desembarcar**.

<p align="center">
  <img src="docs/img/aluno-inicio.png" alt="Início do aluno com a viagem de hoje e o botão de embarcar" width="32%">
</p>

### Tema claro e escuro

O sistema acompanha a preferência do usuário e pode ser alternado pelo botão da lua, na barra superior (a página inicial já aparece no tema escuro).

## Funcionalidades

**Aluno**
- Cadastro próprio, com aprovação da administração
- Viagem de hoje em destaque, com o status em tempo real
- Embarque e desembarque pelo próprio celular (embarque em até 10 minutos após o início da viagem)
- Rota, pontos de parada (com link para o Google Maps), horários, ônibus e histórico de transporte

**Motorista**
- Viagem do dia e próximas viagens
- Iniciar a viagem (somente na data agendada e até 60 minutos após o horário previsto)
- Controle de passageiros: embarcou, desembarcou e ausentes
- Ônibus animado que enche conforme os alunos embarcam
- Encerrar a viagem com observação; quem estiver a bordo é desembarcado automaticamente
- Pontos de parada da rota com atalho para o Google Maps

**Administrador**
- Painel com viagens do dia, pendências e gráficos
- Cadastro, edição, ativação e inativação de alunos, motoristas, administradores, ônibus, pontos de parada e rotas
- Aprovação de cadastros e vínculo de alunos às rotas
- Agendamento de viagens em lote (período + dias da semana)
- Viagens que passam do prazo sem serem iniciadas são marcadas automaticamente como **Não realizadas**
- Acompanhamento de embarques, desembarques e histórico; invalidação de registros com justificativa
- Máscaras e validação de telefone e CNH

## Do cadastro à viagem: o fluxo completo

1. O **administrador** cadastra os **ônibus** e os **pontos de parada** (com a ajuda do Google Maps).
2. Cria a **rota** e adiciona os pontos na ordem do percurso.
3. Alunos e motoristas se cadastram; o administrador **aprova** os cadastros.
4. O administrador **vincula os alunos à rota**.
5. **Agenda as viagens** (rota, motorista, ônibus, horário, período e dias da semana).
6. No dia, o **motorista inicia** a viagem; os **alunos embarcam** (até 10 minutos) e o motorista acompanha a lotação.
7. O motorista **encerra** a viagem; o histórico fica disponível para a administração e para cada aluno.

Se ninguém iniciar a viagem em até 60 minutos do horário previsto, ela vira **Não realizada** e não pode mais ser iniciada.

O passo a passo detalhado de cada perfil está em [`docs/guia-de-uso.md`](docs/guia-de-uso.md).

## Tecnologias

| Camada | Tecnologias |
|---|---|
| Backend | Java 17, Spring Boot, Spring Security (JWT), Spring Data JPA / Hibernate, Bean Validation, tarefa agendada (`@Scheduled`) |
| Banco de dados | PostgreSQL (Supabase) |
| Frontend | HTML, CSS e JavaScript puro, sem framework e sem etapa de build |
| Ferramentas | Maven Wrapper, Git |

## Como rodar

> Guia completo, com solução dos problemas mais comuns: [`docs/como-rodar.md`](docs/como-rodar.md).

**Pré-requisitos:** Git, Java 17+, um banco PostgreSQL (o projeto usa o Supabase) e um servidor estático para o frontend (por exemplo, a extensão *Live Server* do VS Code).

```bash
# 1. Baixar o projeto
git clone https://github.com/LeoTsuzuki/buspoint.git
cd buspoint

# 2. Banco: execute database/buspoint-banco.sql no seu PostgreSQL

# 3. Variáveis de ambiente
cp .env.example .env        # e preencha os valores (banco e JWT_SECRET)

# 4. API (http://localhost:8080)
cd BusPointAPI
./mvnw spring-boot:run      # no Windows: mvnw.cmd spring-boot:run
```

5. **Crie o primeiro administrador** com o SQL da seção *Primeiro acesso* em [`docs/como-rodar.md`](docs/como-rodar.md#primeiro-acesso-criar-o-administrador).
6. **Frontend:** abra a pasta `frontend/` com um servidor estático (por exemplo, `python -m http.server 5500` dentro dela) e acesse `http://localhost:5500`. O endereço da API fica em `frontend/assets/config.js`.

## Estrutura do repositório

```
BusPoint/
├── BusPointAPI/   # Backend: Java 17 + Spring Boot (JPA, Security, JWT)
├── frontend/      # Frontend estático: HTML, CSS e JavaScript
├── database/      # Script SQL do banco (PostgreSQL / Supabase)
├── docs/          # Documentação e imagens do README
└── .env.example   # Modelo das variáveis de ambiente
```

## Documentação

| Documento | Conteúdo |
|---|---|
| [`docs/como-rodar.md`](docs/como-rodar.md) | Instalação, configuração, primeiro acesso e solução de problemas |
| [`docs/guia-de-uso.md`](docs/guia-de-uso.md) | Como usar o sistema, perfil por perfil, e as regras de negócio |
| [`docs/api.md`](docs/api.md) | Todos os endpoints da API e quem pode usar cada um |

## Segurança

- Nunca faça commit do arquivo `.env` (já está no `.gitignore`).
- O CORS da API está liberado para qualquer origem (`CorsConfig`). Restrinja ao domínio do frontend antes de colocar em produção.
- As senhas são guardadas com BCrypt e a autenticação usa token JWT.
- Use uma `JWT_SECRET` longa e aleatória (mínimo de 32 caracteres) e diferente em cada ambiente.
