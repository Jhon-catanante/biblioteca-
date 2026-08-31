# Biblioteca Escola - API de controle de emprestimos

Base de projeto **Spring Boot + JPA + SQL** para controlar o acervo da biblioteca da
escola: quem pegou qual livro, ate quando tem que devolver, controle de estoque de
exemplares, cadastro de usuarios (ADMIN e FUNCIONARIO) e regras de negocio
parametrizaveis (o ADMIN pode, por exemplo, aumentar o prazo de devolucao).

## Stack

- Java 17+ , Spring Boot 3.3
- Spring Web, Spring Data JPA, Spring Security + JWT, Bean Validation
- Banco: **H2 em memoria** por padrao (nao precisa instalar nada) e **MySQL** via profile
- Maven

## Como rodar

Pre-requisitos: JDK 17 e Maven 3.8+ (ou abra a pasta no IntelliJ / VS Code com as
extensoes de Java, que ja trazem o Maven).

```bash
# banco H2 em memoria (padrao)
mvn spring-boot:run

# ou empacotar e rodar o jar
mvn clean package
java -jar target/biblioteca-escola-0.0.1-SNAPSHOT.jar
```

A API sobe em `http://localhost:8080`.

Console do H2 (dev): `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:biblioteca`
- User: `sa` / sem senha

### Usando MySQL

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Variaveis (com valores padrao): `DB_HOST=localhost`, `DB_PORT=3306`,
`DB_NAME=biblioteca_escola`, `DB_USER=root`, `DB_PASSWORD=root`.
O schema e criado automaticamente (`ddl-auto=update`).

## Primeiro acesso

No primeiro start o sistema cria:

- **Admin inicial**: `admin@biblioteca.com` / `admin123` (mude em `application.yml`)
- As **regras de negocio padrao** na tabela `configuracao`

Faca login em `POST /api/auth/login` e use o token retornado no header
`Authorization: Bearer <token>` nas demais chamadas. Veja exemplos prontos em
[`requests.http`](requests.http).

## Modelo

| Entidade      | Papel |
|---------------|-------|
| `Usuario`     | quem opera o sistema (ADMIN ou FUNCIONARIO) |
| `Leitor`      | aluno/professor que pega livros emprestados |
| `Livro`       | titulo do acervo, com `quantidadeTotal` e `quantidadeDisponivel` |
| `Emprestimo`  | vinculo livro + leitor, com datas e status |
| `Configuracao`| parametro de regra de negocio (chave/valor) editavel pelo ADMIN |

Status do emprestimo: `EMPRESTADO`, `DEVOLVIDO`, `ATRASADO`
(um job diario as 00:05 marca os vencidos como `ATRASADO`).

## Permissoes

| Acao                                   | FUNCIONARIO | ADMIN |
|----------------------------------------|:-----------:|:-----:|
| Login                                  | ✅ | ✅ |
| Consultar livros / leitores / emprestimos | ✅ | ✅ |
| Cadastrar/editar livro e leitor        | ✅ | ✅ |
| Registrar emprestimo e devolucao       | ✅ | ✅ |
| **Prorrogar prazo de devolucao**       | ❌ | ✅ |
| Remover livro / leitor                 | ❌ | ✅ |
| Cadastrar/editar usuarios do sistema   | ❌ | ✅ |
| **Alterar regras de negocio**          | ❌ | ✅ |

## Endpoints

### Auth
- `POST /api/auth/login` - retorna JWT
- `POST /api/auth/register` - cria usuario (ADMIN)

### Usuarios (ADMIN)
- `GET /api/usuarios` | `GET /api/usuarios/{id}`
- `POST /api/usuarios` | `PUT /api/usuarios/{id}`
- `PATCH /api/usuarios/{id}/senha` | `PATCH /api/usuarios/{id}/ativo?valor=true|false`
- `DELETE /api/usuarios/{id}`

### Livros
- `GET /api/livros?busca=&page=&size=&sort=` | `GET /api/livros/{id}`
- `POST /api/livros` | `PUT /api/livros/{id}`
- `DELETE /api/livros/{id}` (ADMIN)

### Leitores
- `GET /api/leitores?busca=` | `GET /api/leitores/{id}`
- `POST /api/leitores` | `PUT /api/leitores/{id}`
- `PATCH /api/leitores/{id}/ativo?valor=` | `DELETE /api/leitores/{id}` (ADMIN)

### Emprestimos
- `GET /api/emprestimos?status=EMPRESTADO&leitorId=`
- `GET /api/emprestimos/atrasados`
- `GET /api/emprestimos/{id}`
- `POST /api/emprestimos` - body `{ "livroId", "leitorId", "dataPrevistaDevolucao?", "observacao?" }`
- `POST /api/emprestimos/{id}/devolucao` - body opcional `{ "dataDevolucao?", "observacao?" }`
- `POST /api/emprestimos/{id}/prorrogacao` (ADMIN) - body `{ "diasAdicionais" } ou { "novaData" }`

### Configuracoes (regras de negocio)
- `GET /api/configuracoes` | `GET /api/configuracoes/{chave}`
- `PUT /api/configuracoes/{chave}` (ADMIN) - body `{ "valor": "..." }`

## Regras de negocio parametrizaveis

| Chave                        | Padrao | Efeito |
|------------------------------|:------:|--------|
| `DIAS_PRAZO_DEVOLUCAO`       | 14     | prazo aplicado ao registrar emprestimo sem data |
| `MAX_EMPRESTIMOS_POR_LEITOR` | 3      | teto de emprestimos em aberto por leitor |
| `MAX_PRORROGACOES`           | 2      | quantas vezes um emprestimo pode ser prorrogado |
| `DIAS_MAX_POR_PRORROGACAO`   | 7      | dias maximos adicionados por prorrogacao |
| `BLOQUEAR_LEITOR_COM_ATRASO` | true   | impede novo emprestimo para quem esta em atraso |

Validacoes ao emprestar: livro precisa ter exemplar disponivel; leitor ativo, dentro do
limite de emprestimos e sem atraso (se a regra estiver ligada). Estoque (`quantidadeDisponivel`)
e ajustado automaticamente no emprestimo e na devolucao, com trava de concorrencia otimista
(`@Version`) no `Livro`.

## Estrutura

```
src/main/java/com/biblioteca/escola/
├── config/       SecurityConfig, DataInitializer (seed)
├── controller/   REST controllers
├── domain/       entidades JPA + enums
├── dto/          records de request/response
├── exception/    tratamento global de erros (ApiError)
├── repository/   Spring Data repositories
├── security/     JWT (service, filtro, UserDetails)
└── service/      regras de negocio
```

## Proximos passos sugeridos

- Swagger/OpenAPI (`springdoc-openapi-starter-webmvc-ui`)
- Flyway/Liquibase para versionar o schema em vez de `ddl-auto=update`
- Refresh token e expiracao curta do access token
- Multas por atraso e historico de eventos do emprestimo
- Testes de integracao dos controllers (`@SpringBootTest` + MockMvc)
