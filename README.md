# Livraria Estante do Saber

E-commerce de livros desenvolvido na disciplina de Laboratório de Engenharia de Software
— FATEC Mogi das Cruzes, 2º semestre de 2026.

Gustavo Vinícius Bonifácio — RA 1840482423023 · Prof. Rodrigo Rocha Silva

**Stack:** Java 21 · Spring Boot 4.1.0 · Thymeleaf · Bootstrap 5 (local, sem CDN) ·
SQLite 3.50.3 via JdbcTemplate, sem ORM · Cypress · Maven Wrapper

---

## Pré-requisitos

| Ferramenta | Versão | Conferir com |
|---|---|---|
| Git | qualquer | `git --version` |
| JDK | **21** | `java -version` |
| Node.js | LTS (20 ou superior) | `node -v` |
| Google Chrome | atual | — (usado pelo Cypress) |

Maven **não** precisa ser instalado: o projeto inclui o Maven Wrapper (`mvnw`).

## Instalação (uma vez, com internet)

```bash
git clone https://github.com/Guvbonifacio/livraria.git
cd livraria
npm install
```

O `npm install` baixa o Cypress (~200 MB) — leva alguns minutos.

## Configurar a IA do chatbot

O chatbot funciona com **três provedores possíveis**, escolhidos por
`livraria.ia.principal` em `src/main/resources/application.properties`:

| Valor | Provedor | Precisa de |
|---|---|---|
| `claude` | Anthropic `claude-opus-5-5` | variável de ambiente `ANTHROPIC_API_KEY` e internet |
| `ollama` | Ollama local `qwen2.5:7b` | Ollama instalado, sem internet e sem custo |
| `falso` | Dublê determinístico | nada — é o usado pelos testes |

### Chave da API

A chave **nunca entra em arquivo do projeto**. O cliente Java a lê do ambiente do
processo (`AnthropicOkHttpClient.fromEnv()`). Veja `.env.example` para os nomes das
variáveis.

No Windows, defina a variável de usuário e **abra um terminal novo** — processos já
em execução não herdam variáveis criadas depois:

```powershell
setx ANTHROPIC_API_KEY "sua-chave-aqui"
```

Conferir sem exibir o valor:

```powershell
"$($env:ANTHROPIC_API_KEY.Length) caracteres, começa com $($env:ANTHROPIC_API_KEY.Substring(0,7))"
```

Sem a chave, a aplicação sobe normalmente: só o chat responde com erro explicado.

### Reserva local com Ollama

Para rodar o chatbot **sem internet e sem custo**, instale o
[Ollama](https://ollama.com), baixe o modelo e troque o provedor:

```powershell
ollama pull qwen2.5:7b
```

Depois ajuste `livraria.ia.principal=ollama`. O endereço padrão
(`http://localhost:11434`) e o tempo limite ficam no mesmo arquivo.

## Os dois ambientes

O projeto tem dois ambientes, e eles nunca se misturam:

| Ambiente | Porta | Banco | Para quê |
|---|---|---|---|
| Desenvolvimento | 8080 | `livraria.db` | navegar na aplicação manualmente |
| **Teste** | **8081** | **`e2e.db`** | **rodar o Cypress — é o padrão do projeto** |

A separação é obrigatória porque a rotina de preparação dos testes de vendas **apaga
todas as tabelas** antes de montar o cenário. Se apontasse para `livraria.db`, cada
execução destruiria os dados de desenvolvimento.

Por isso `cypress.config.js` tem `baseUrl: http://localhost:8081` como padrão, e a
rotina recusa rodar contra qualquer outro endereço.

## Executar a aplicação

**Desenvolvimento** (porta 8080, `livraria.db`):
```bash
npm run app
```

**Ambiente de teste** (porta 8081, `e2e.db`):
```bash
npm run app:test
```

Na primeira execução o Maven baixa as dependências do Spring (alguns minutos).
A aplicação está no ar quando o terminal mostrar `Started LivrariaApplication`.

Os dois scripts chamam o Maven Wrapper — Maven **não** precisa estar instalado. Quem
preferir o comando completo pode usar `.\mvnw.cmd spring-boot:run` (PowerShell) ou
`./mvnw spring-boot:run` (Git Bash), acrescentando
`-Dspring-boot.run.arguments="--server.port=8081 --spring.datasource.url=jdbc:sqlite:e2e.db"`
para o ambiente de teste.

Cada banco é criado automaticamente na primeira execução a partir de
`src/main/resources/schema.sql`, e `src/main/resources/data.sql` carrega a massa de
demonstração (categorias, livros, estoque, bandeiras e cupons promocionais). Para
recomeçar com o banco vazio, pare a aplicação, apague o arquivo `.db` e suba novamente.

> Sempre que o `schema.sql` mudar, apague **os dois** bancos. O Spring não altera
> tabelas que já existem.

## Executar os testes automatizados (Cypress)

**1. Suba a aplicação no ambiente de teste** (em um terminal):

```bash
npm run app:test
```

**2. Abra o Cypress** (em outro terminal):

```bash
npm run e2e
```

Escolha **E2E Testing** → **Chrome** → clique em um arquivo de teste.

Para rodar todos de uma vez, sem interface:

```bash
npm run e2e:run
```

Nenhum dos dois precisa de flag: a `baseUrl` já aponta para o ambiente de teste.

Para recomeçar do zero, apague o `e2e.db` antes de subir a aplicação.

> ⚠️ Se aparecer *"Os testes de vendas exigem baseUrl=http://localhost:8081"*, o Cypress
> está apontando para outro endereço — provavelmente por uma flag `--config baseUrl=...`
> na linha de comando. Rode sem ela.

### Quais cenários existem

São **48 arquivos e 62 cenários**, um arquivo por requisito, nomeados `rfXXXX-` ou
`rnfXXXX-`. A lista completa — com o cenário, o objetivo e o requisito do DRS de cada
um — está em [`docs/casos-de-teste.md`](docs/casos-de-teste.md).

A suíte JUnit tem outros **129 testes**, que cobrem as regras em nível de Service:

```powershell
.\mvnw.cmd test
```

### Ver o navegador durante a execução

`npm run e2e:run` roda sem interface. Para acompanhar o navegador:

```powershell
npx cypress run --headed --browser chrome
```

## Estrutura

```
src/main/java/com/fatec/livraria/
├── controller/   recebe as requisições e escolhe a tela
├── service/      regras de negócio e validações
├── repository/   acesso ao banco (SQL via JdbcTemplate)
└── model/        classes de domínio
src/main/resources/
├── templates/    telas Thymeleaf
├── static/       css, js e imagens
└── schema.sql    criação das tabelas
cypress/e2e/      testes automatizados de interface
docs/             diagramas, roteiros e documentação
```

## Deploy

A aplicação é um JAR executável com servidor embutido (Tomcat) e banco em arquivo.
Não precisa de servidor de aplicação nem de servidor de banco instalado.

### 1. Gerar o pacote

```powershell
.\mvnw.cmd clean package -DskipTests
```

O resultado é `target/livraria-0.0.1-SNAPSHOT.jar`, com todas as dependências dentro.

### 2. Preparar o servidor

É preciso apenas o **JDK 21** (ou JRE 21). Copie para o servidor o JAR gerado — e nada
mais: o `schema.sql` e o `data.sql` vão dentro dele e são executados automaticamente
na primeira subida.

### 3. Configurar as variáveis

```powershell
$env:ANTHROPIC_API_KEY = "sua-chave-aqui"
```

Sem a chave a aplicação sobe igual; apenas o chat responde com erro explicado. Para
publicar sem depender de API paga, use `livraria.ia.principal=ollama` ou `falso`.

### 4. Subir

```powershell
java -jar livraria-0.0.1-SNAPSHOT.jar --server.port=8080
```

A aplicação fica em `http://localhost:8080`. Para outra porta ou outro arquivo de
banco, passe os parâmetros na linha de comando:

```powershell
java -jar livraria-0.0.1-SNAPSHOT.jar --server.port=9090 --spring.datasource.url=jdbc:sqlite:/var/dados/livraria.db
```

### 5. Persistência do banco — a parte que dá errado

O SQLite é **um arquivo no disco**, criado por padrão no diretório de onde o JAR foi
executado. Duas consequências que precisam ser tratadas:

- **Em hospedagem com disco efêmero** (Render, Railway, Heroku e similares no plano
  gratuito), o arquivo some a cada redeploy ou reinício, e com ele todos os pedidos,
  clientes e o modelo treinado. Para publicar nessas plataformas, monte um **volume
  persistente** e aponte `spring.datasource.url` para um caminho dentro dele.
- **O backup é copiar o arquivo.** Com a aplicação parada, copiar o `.db` é um backup
  completo e íntegro.

### 6. Conferir que subiu

| Verificação | Como |
|---|---|
| Aplicação no ar | abrir `http://SERVIDOR:8080` e ver o catálogo com 15 livros |
| Banco populado | o catálogo listar livros; se vier vazio, o `data.sql` não rodou |
| Área administrativa | trocar o perfil para Administrador na barra superior |
| Gráfico | `/admin/analise`, período de 10/11/2025 a 15/03/2026 |
| Chatbot | abrir o chat e conferir o provedor exibido no rodapé da resposta |

### Teste de qualidade destas instruções

O PDF da entrega exige que **uma pessoa que nunca viu o projeto** consiga subir o
sistema apenas lendo este arquivo. Para validar, peça que alguém execute, nesta ordem
e sem nenhuma ajuda sua: Pré-requisitos, Instalação, Executar a aplicação. Se a pessoa
travar em algum passo, o passo precisa ser reescrito — não explicado verbalmente.
