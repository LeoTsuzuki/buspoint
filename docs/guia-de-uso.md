# Guia de uso

Como usar o BusPoint, perfil por perfil, e as regras que o sistema aplica.

## Sumário

- [Visão geral dos perfis](#visão-geral-dos-perfis)
- [Administrador](#administrador)
- [Motorista](#motorista)
- [Aluno](#aluno)
- [Regras de negócio](#regras-de-negócio)
- [Dúvidas frequentes](#dúvidas-frequentes)

## Visão geral dos perfis

| Perfil | O que faz | Onde usa |
|---|---|---|
| **Administrador** | Cadastra e organiza tudo: ônibus, pontos, rotas, pessoas e viagens | Computador |
| **Motorista** | Inicia e encerra viagens e registra quem embarcou e desembarcou | Celular |
| **Aluno** | Acompanha a viagem do dia e confirma o próprio embarque | Celular |

Todos entram pela tela de login com **e-mail e senha**. O sistema abre a área do perfil de cada pessoa.

## Administrador

### Preparar a operação (uma vez)

1. **Ônibus.** Em *Ônibus → Novo ônibus*, informe a placa e a capacidade.
2. **Pontos de parada.** Em *Pontos de parada → Novo ponto*, informe nome, endereço, latitude e longitude. Use **Pesquisar no Google Maps** para achar o local: no mapa, clique com o botão direito, copie as coordenadas e cole no campo *Latitude* (os dois campos são preenchidos).
3. **Rota.** Em *Rotas → Nova rota*, informe nome, tipo e horários. Depois, nos detalhes da rota, use **Gerenciar pontos e alunos** para:
   - adicionar os **pontos de parada** na ordem do percurso;
   - **vincular os alunos** que usam essa rota.

### Aprovar cadastros

Alunos e motoristas que se cadastram sozinhos ficam *aguardando aprovação* e **não conseguem entrar** até serem ativados. Em *Alunos* ou *Motoristas*, localize quem está aguardando e **ative** o cadastro. O painel mostra quantos cadastros esperam aprovação.

Para cadastrar uma pessoa diretamente, use *Novo aluno*, *Novo motorista* ou *Novo administrador* e defina uma senha inicial. Telefone e CNH têm máscara e validação.

### Agendar viagens

Em *Viagens → Agendar viagens*, escolha a rota, o motorista, o ônibus e o horário. Depois defina o **período** (*De* e *Até*) e os **dias da semana**. O sistema mostra quantas viagens serão criadas e **ignora as datas que já têm viagem** nessa rota e horário. O limite é de 120 viagens por vez.

### Acompanhar

- **Visão geral:** viagens do dia, pendências e gráficos.
- **Viagens:** lista completa e detalhes; viagens pendentes ou não realizadas podem ser excluídas.
- **Embarques e Desembarques:** registros de cada viagem; é possível **invalidar** um registro feito por engano, com justificativa.
- **Histórico:** viagens finalizadas e viagens não realizadas.

### Inativar e ativar

Ônibus, rotas, alunos e motoristas **não são apagados**: são inativados e podem ser reativados depois, preservando o histórico.

## Motorista

1. **Início.** Mostra a viagem de hoje, com o ônibus e a contagem de alunos a bordo. O botão principal muda conforme a situação:
   - *Iniciar viagem* (viagem do dia, ainda não iniciada);
   - *Controlar embarques* (viagem em andamento);
   - *Ver resumo* (viagem finalizada).
   Abaixo ficam os **pontos de parada** da rota; o botão com o ícone de localização abre cada ponto no **Google Maps**.
2. **Iniciar.** A viagem só pode ser iniciada **na data agendada**, até 60 minutos depois do horário previsto. Passado esse prazo ela vira **Não realizada**.
3. **Viagem atual.** Para cada aluno aparece o botão certo: **Embarcou** (quem ainda não está a bordo) ou **Desembarcou** (quem já embarcou). Quem não embarcou nos primeiros 10 minutos aparece como **Ausente**, e o motorista ainda pode registrar o embarque dele.
4. **Encerrar.** Se ainda houver alunos a bordo, o sistema pede uma **observação** e desembarca todos automaticamente.

## Aluno

1. **Cadastrar-se.** Na tela de login, toque em **Cadastre-se** e preencha os dados. A conta fica *aguardando aprovação* até a administração ativá-la.
2. **Início.** Mostra a **viagem de hoje**: horário, rota, ônibus e motorista. A próxima viagem só aparece quando não há viagem hoje, ou depois que a de hoje termina.
3. **Embarcar.** Se a viagem não foi iniciada a tempo, o cartão mostra **Não realizada**. Quando o motorista inicia a viagem, aparece **Embarcar** com uma contagem regressiva de 10 minutos.
4. **Desembarcar.** Depois de embarcar, aparece só **Desembarcar**.
5. **Outras telas:** matrícula, rota (com os pontos e o link para o Google Maps), horários, ônibus e histórico.

## Regras de negócio

| Regra | Como funciona |
|---|---|
| Cadastro público | Todo cadastro feito pela tela nasce **pendente** e só entra depois de ativado pela administração |
| Início da viagem | O motorista só inicia a viagem **na data agendada** e até **60 minutos** depois do horário previsto |
| Viagem não realizada | A viagem pendente que passa desse prazo é marcada automaticamente como **Não realizada** (verificação a cada minuto). Ela não pode mais ser iniciada; o administrador pode excluí-la. O prazo é configurável em `buspoint.viagem.tolerancia-inicio-minutos` |
| Embarque do aluno | O aluno tem **10 minutos**, contados do início real da viagem, para embarcar sozinho. Depois, só o motorista registra |
| Ausente | Quem não embarcou depois dos 10 minutos (ou até o fim da viagem) é mostrado como **Ausente** |
| Embarque válido | O aluno precisa estar ativo, ter matrícula na rota da viagem e a viagem precisa estar em andamento |
| Desembarque | Só é possível se houver embarque registrado |
| Lotação | O embarque é recusado quando o ônibus atinge a capacidade |
| Encerramento | Com alunos a bordo, exige observação e desembarca todos automaticamente |
| Registros | Um registro feito por engano é **invalidado** com justificativa (não é apagado) |
| Agendamento em lote | Datas que já têm viagem na mesma rota e horário são ignoradas |

## Dúvidas frequentes

**Esqueci minha senha.** Procure a administração, que define uma nova senha.

**Me cadastrei e não consigo entrar.** O cadastro precisa ser aprovado pela administração.

**O botão Embarcar não aparece.** A viagem precisa estar *em andamento* (iniciada pelo motorista) e você precisa estar matriculado na rota. Se passaram 10 minutos, fale com o motorista.

**O motorista não consegue iniciar a viagem.** Ela só pode ser iniciada na data agendada e dentro do prazo de 60 minutos após o horário previsto; depois disso fica como *Não realizada* e o administrador precisa agendar outra.
