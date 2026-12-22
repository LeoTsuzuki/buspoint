# Como rodar o BusPoint

Este guia leva do zero até o sistema funcionando no seu computador.

## Sumário

1. [Pré-requisitos](#1-pré-requisitos)
2. [Baixar o projeto](#2-baixar-o-projeto)
3. [Banco de dados](#3-banco-de-dados)
4. [Variáveis de ambiente](#4-variáveis-de-ambiente)
5. [Subir a API](#5-subir-a-api)
6. [Primeiro acesso: criar o administrador](#primeiro-acesso-criar-o-administrador)
7. [Subir o frontend](#7-subir-o-frontend)
8. [Problemas comuns](#8-problemas-comuns)

## 1. Pré-requisitos

| Ferramenta | Versão | Como conferir |
|---|---|---|
| Git | qualquer | `git --version` |
| Java (JDK) | 17 ou superior | `java -version` |
| PostgreSQL | 14+ (ou uma conta gratuita no [Supabase](https://supabase.com)) | — |
| Navegador | Chrome, Edge ou Firefox atualizados | — |
| Postman (opcional) | qualquer | para testar a API |

O Maven não precisa ser instalado: o projeto traz o Maven Wrapper (`mvnw`).

## 2. Baixar o projeto

```bash
git clone https://github.com/LeoTsuzuki/buspoint.git
cd buspoint
```

## 3. Banco de dados

A API usa o schema `app`. O script `database/buspoint-banco.sql` cria o schema `app` e todas as tabelas. Execute-o **uma vez, em um banco vazio**; para recomeçar, rode antes `DROP SCHEMA app CASCADE;`.

**Opção A: Supabase**
1. Crie um projeto em [supabase.com](https://supabase.com) e guarde a senha do banco.
2. Abra **SQL Editor**, cole o conteúdo de `database/buspoint-banco.sql` e clique em **Run**.
3. Em **Project Settings → Database**, copie o *host*, a *porta*, o *usuário* e o nome do banco (use a **Session pooler**: a conexão direta do Supabase usa IPv6 e falha em muitas redes). No pooler, o usuário tem a forma `postgres.<id-do-projeto>`, e não apenas `postgres`.

**Opção B: PostgreSQL local**
```bash
createdb -U postgres buspoint
psql -U postgres -d buspoint -f database/buspoint-banco.sql
```

## 4. Variáveis de ambiente

As credenciais **não ficam no código**. Copie o modelo e preencha:

```bash
cp .env.example .env      # no Windows: copy .env.example .env
```

Edite o `.env` e preencha as variáveis:

| Variável | O que é | Exemplo |
|---|---|---|
| `DB_URL` | Endereço JDBC do banco | `jdbc:postgresql://localhost:5432/buspoint` |
| `DB_USER` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | *(a sua)* |
| `JWT_SECRET` | Chave que assina os tokens de login | *(texto aleatório, **mínimo 32 caracteres**)* |
| `SHOW_SQL` | Mostra as consultas SQL no console (opcional) | `false` |

Para gerar uma `JWT_SECRET` aleatória: `openssl rand -base64 48`. No Supabase, copie a URL de conexão em **Project Settings → Database** e converta para o formato JDBC (`jdbc:postgresql://HOST:PORTA/postgres`).

O arquivo pode ficar na **raiz do repositório** ou dentro de `BusPointAPI/`; a API procura nos dois lugares.

> O arquivo `.env` está no `.gitignore`: ele nunca vai para o GitHub.

## 5. Subir a API

```bash
cd BusPointAPI
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Na primeira vez o Maven baixa as dependências (alguns minutos). A API está pronta quando o console mostra uma linha como `Started BuspointApplication in … seconds`. Ela responde em `http://localhost:8080`.

## Primeiro acesso: criar o administrador

O banco começa **sem nenhum usuário**, e só um administrador consegue cadastrar os demais. Crie o primeiro direto no banco, com a senha já protegida (BCrypt). Troque o e-mail e a senha antes de executar.

**Supabase** (as funções do `pgcrypto` ficam no schema `extensions`):
```sql
WITH u AS (
  INSERT INTO app.usuario (nome_usuario, email_usuario, telefone_usuario, login_usuario, senha_usuario, status_usuario)
  VALUES ('Administrador', 'admin@seudominio.com', '17991234567', 'ADMINISTRADOR',
          extensions.crypt('TROQUE-ESTA-SENHA', extensions.gen_salt('bf', 10)), 'ATIVO')
  RETURNING id_usuario
)
INSERT INTO app.administrador (id_usuario) SELECT id_usuario FROM u;
```

**PostgreSQL local:**
```sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

WITH u AS (
  INSERT INTO app.usuario (nome_usuario, email_usuario, telefone_usuario, login_usuario, senha_usuario, status_usuario)
  VALUES ('Administrador', 'admin@seudominio.com', '17991234567', 'ADMINISTRADOR',
          crypt('TROQUE-ESTA-SENHA', gen_salt('bf', 10)), 'ATIVO')
  RETURNING id_usuario
)
INSERT INTO app.administrador (id_usuario) SELECT id_usuario FROM u;
```

Depois, entre no sistema com esse **e-mail** e a senha escolhida. Os alunos, motoristas e demais administradores são cadastrados pelo próprio sistema.

## 7. Subir o frontend

O frontend é estático (HTML, CSS e JavaScript), sem etapa de build. Sirva a pasta `frontend/` por HTTP:

| Opção | Como |
|---|---|
| VS Code | Instale a extensão **Live Server**, clique com o botão direito em `frontend/login.html` e escolha **Open with Live Server** |
| Python | `cd frontend` e depois `python -m http.server 5500` |
| Node | `cd frontend` e depois `npx serve -l 5500` |

Abra `http://localhost:5500/login.html`. O endereço da API é definido em `frontend/assets/config.js`:

```js
window.BP_API = 'http://localhost:8080';
```

Mude esse valor se a API estiver em outro endereço ou porta.

## 8. Problemas comuns

| Sintoma | Causa provável | Solução |
|---|---|---|
| "Não foi possível conectar à API…" no sistema | A API não está no ar, ou o `BP_API` aponta para o lugar errado | Confira o console da API (`Started BuspointApplication`) e o `config.js` |
| A API não sobe: `Could not resolve placeholder 'JWT_SECRET'` (ou outra variável) | Falta preencher o `.env`, ou ele está fora da pasta esperada | Confirme que o `.env` está na raiz do repositório (ou em `BusPointAPI/`) e tem as variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD` e `JWT_SECRET` |
| A API não sobe: `Port 8080 was already in use` | Outra cópia da API (ou outro programa) usa a porta | Pare a outra instância ou mude `server.port` |
| A API não sobe: `Connection … refused`, `timeout` ou `password authentication failed` | Dados do banco errados, ou o banco está pausado/inacessível | Revise as variáveis de banco do `.env` e se o projeto do Supabase está ativo |
| A API não sobe: `wrong column type`, `missing column` ou `Schema-validation` | O banco não foi criado com o script atual do repositório | Recrie o schema `app` e execute de novo `database/buspoint-banco.sql` |
| Login com "e-mail ou senha incorretos" | Administrador não foi criado, ou cadastro ainda *aguardando aprovação* | Crie o administrador (seção acima) ou ative o usuário pelo painel |
| `403` ao usar uma tela | O perfil logado não tem permissão para a ação | Veja a coluna *Quem pode* em [`api.md`](api.md) |
| A tela não reflete uma atualização | O navegador guardou o arquivo antigo | `Ctrl + F5` |
| CORS no navegador | Frontend servido em um endereço que a API não aceita | O `CorsConfig` libera qualquer origem por padrão; confira se não foi alterado |
