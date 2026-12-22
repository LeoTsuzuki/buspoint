# Referência da API

Gerada a partir dos controllers do projeto. Os caminhos são relativos ao endereço da API (por padrão `http://localhost:8080`).

**Autenticação.** Faça `POST /api/auth/login` com `{ "email": "...", "senha": "..." }`. A resposta traz `token` e `tipoLogin` (`ADMINISTRADOR`, `MOTORISTA` ou `ALUNO`). Nas demais chamadas envie o cabeçalho `Authorization: Bearer <token>`.

**Permissões.** A coluna *Quem pode* vem das anotações `@PreAuthorize` de cada endpoint. Quem não tem o perfil recebe `403`. Sem token, a API responde `401` ou `403`.

**Erros.** Dados inválidos voltam como `400` com os campos recusados em `campos`. Regras de negócio violadas voltam como `400` ou `409` com uma `mensagem`.

## Autenticação

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/auth/login` | Público (sem login) |
| `PATCH` | `/api/auth/alterar-senha` | Qualquer usuário autenticado |

## Alunos

| Método | Caminho | Quem pode |
|---|---|---|
| `GET` | `/api/alunos/listar` | Administrador |
| `GET` | `/api/alunos/listarPorId/{id}` | Administrador ou o próprio usuário |
| `POST` | `/api/alunos/cadastrar` | Público (sem login) |
| `PUT` | `/api/alunos/atualizar/{id}` | Administrador ou o próprio usuário |
| `PATCH` | `/api/alunos/desativar/{id}` | Administrador ou o próprio usuário |

## Motoristas

| Método | Caminho | Quem pode |
|---|---|---|
| `GET` | `/api/motoristas/listar` | Administrador |
| `GET` | `/api/motoristas/listarPorId/{id}` | Administrador ou o próprio usuário |
| `POST` | `/api/motoristas/cadastrar` | Público (sem login) |
| `PUT` | `/api/motoristas/atualizar/{id}` | Administrador ou o próprio usuário |
| `PATCH` | `/api/motoristas/desativar/{id}` | Administrador ou o próprio usuário |

## Administradores

| Método | Caminho | Quem pode |
|---|---|---|
| `GET` | `/api/administradores/listar` | Administrador |
| `GET` | `/api/administradores/listarPorId/{id}` | Administrador |
| `POST` | `/api/administradores/cadastrar` | Qualquer usuário autenticado |
| `PUT` | `/api/administradores/atualizar/{id}` | Administrador |
| `PATCH` | `/api/administradores/desativar/{id}` | Administrador |
| `PUT` | `/api/administradores/alterar-status/{id}` | Administrador |
| `PATCH` | `/api/administradores/resetar-senha/{id}` | Administrador |

## Ônibus

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/onibus/cadastrar` | Administrador ou Motorista |
| `GET` | `/api/onibus/listar` | Administrador ou Motorista |
| `GET` | `/api/onibus/ativos` | Administrador ou Motorista |
| `GET` | `/api/onibus/{id}` | Administrador, Motorista ou Aluno |
| `PUT` | `/api/onibus/atualizar/{id}` | Administrador |
| `PATCH` | `/api/onibus/{id}/desativar` | Administrador |
| `PATCH` | `/api/onibus/{id}/ativar` | Administrador |

## Rotas

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/rotas` | Administrador |
| `GET` | `/api/rotas/listar` | Administrador |
| `GET` | `/api/rotas/ativas` | Administrador, Motorista ou Aluno |
| `GET` | `/api/rotas/{id}` | Administrador, Motorista ou Aluno |
| `PUT` | `/api/rotas/alterar/{id}` | Administrador |
| `PATCH` | `/api/rotas/{id}/desativar` | Administrador |
| `PATCH` | `/api/rotas/{id}/ativar` | Administrador |

## Pontos de parada

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/pontos-parada/cadastrar` | Administrador, Motorista ou Aluno |
| `GET` | `/api/pontos-parada/listar` | Administrador ou Motorista |
| `GET` | `/api/pontos-parada/{id}` | Administrador |
| `PUT` | `/api/pontos-parada/{id}` | Administrador |
| `DELETE` | `/api/pontos-parada/{id}` | Administrador |

## Pontos de uma rota

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/rotas/{idRota}/pontos/cadastrar` | Administrador ou Motorista |
| `GET` | `/api/rotas/{idRota}/pontos/listar` | Administrador, Motorista ou Aluno |
| `DELETE` | `/api/rotas/{idRota}/pontos/{idPonto}` | Administrador ou Motorista |

## Matrículas (aluno em uma rota)

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/matriculas` | Administrador ou Aluno (somente para si) |
| `GET` | `/api/matriculas/listar` | Administrador |
| `GET` | `/api/matriculas/{idMatricula}` | Administrador |
| `GET` | `/api/matriculas/rota/{idRota}` | Administrador ou Motorista |
| `GET` | `/api/matriculas/aluno/{idAluno}` | Administrador ou o próprio usuário |
| `DELETE` | `/api/matriculas/{idMatricula}` | Administrador ou Aluno |

## Viagens

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/viagens/cadastrar` | Administrador ou Motorista |
| `GET` | `/api/viagens/listar` | Administrador ou Motorista |
| `GET` | `/api/viagens/minhas` | Administrador, Motorista ou Aluno |
| `GET` | `/api/viagens/{idViagem}` | Administrador |
| `PATCH` | `/api/viagens/{idViagem}/iniciar` | Motorista |
| `PUT` | `/api/viagens/{idViagem}/finalizar` | Motorista |
| `DELETE` | `/api/viagens/{idViagem}` | Administrador |

## Embarques e desembarques

| Método | Caminho | Quem pode |
|---|---|---|
| `POST` | `/api/registros-transporte/cadastrar` | Motorista ou Aluno (somente para si) |
| `PATCH` | `/api/registros-transporte/{idAluno}/{idViagem}/{tipoRegistro}/invalidar` | Administrador ou Motorista |
| `GET` | `/api/registros-transporte` | Administrador |
| `GET` | `/api/registros-transporte/aluno/{idAluno}` | Administrador ou o próprio usuário |
| `GET` | `/api/registros-transporte/viagem/{idViagem}` | Administrador ou Motorista |
