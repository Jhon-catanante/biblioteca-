# Biblioteca Escolar | API de Empréstimos

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-H2-4479A1?logo=mysql&logoColor=white)

API REST para controlar o acervo da biblioteca de uma escola: empréstimos, devoluções, prazos,
estoque de exemplares e regras de negócio ajustáveis pela administração.

## Sobre

Desenvolvi esta API a partir de um problema que acompanho de perto como professor: o controle de
empréstimos da biblioteca escolar feito em caderno ou planilha, sem saber quem está com qual livro
nem quem está em atraso.

O ponto central do projeto é que as regras não ficam fixas no código. Prazo de devolução, limite de
empréstimos por leitor, número de prorrogações e bloqueio por atraso são parâmetros guardados no
banco, que o administrador altera sem precisar de um novo deploy.

## Stack

- Java 17 e Spring Boot 3.3
- Spring Web, Spring Data JPA, Bean Validation
- Spring Security com autenticação JWT
- H2 em memória para desenvolvimento e MySQL via profile
- Maven

## Execução local

```bash
mvn spring-boot:run                                   # H2 em memória
mvn spring-boot:run -Dspring-boot.run.profiles=mysql  # MySQL
```

O profile `mysql` lê `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD`. Na primeira
execução, a aplicação cria um administrador inicial (credenciais em `application.yml`, que devem
ser trocadas fora do ambiente de desenvolvimento) e as regras de negócio padrão. Exemplos de
requisição estão em [`requests.http`](requests.http).

## Modelo

| Entidade      | Papel |
|---------------|-------|
| `Usuario`     | quem opera o sistema (ADMIN ou FUNCIONARIO) |
| `Leitor`      | aluno ou professor que pega livros emprestados |
| `Livro`       | título do acervo, com `quantidadeTotal` e `quantidadeDisponivel` |
| `Emprestimo`  | vínculo livro + leitor, com datas e status |
| `Configuracao`| parâmetro de regra de negócio (chave/valor) editável pelo ADMIN |

Status do empréstimo: `EMPRESTADO`, `DEVOLVIDO`, `ATRASADO`
(um job diário às 00:05 marca os vencidos como `ATRASADO`).

## Permissões

| Ação                                   | FUNCIONARIO | ADMIN |
|----------------------------------------|:-----------:|:-----:|
| Login                                  | ✅ | ✅ |
| Consultar livros / leitores / empréstimos | ✅ | ✅ |
| Cadastrar/editar livro e leitor        | ✅ | ✅ |
| Registrar empréstimo e devolução       | ✅ | ✅ |
| **Prorrogar prazo de devolução**       | ❌ | ✅ |
| Remover livro / leitor                 | ❌ | ✅ |
| Cadastrar/editar usuários do sistema   | ❌ | ✅ |
| **Alterar regras de negócio**          | ❌ | ✅ |

## Endpoints

### Auth
- `POST /api/auth/login` : retorna o token JWT
- `POST /api/auth/register`: cria usuário (ADMIN)

### Usuários (ADMIN)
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

### Empréstimos
- `GET /api/emprestimos?status=EMPRESTADO&leitorId=`
- `GET /api/emprestimos/atrasados`
- `GET /api/emprestimos/{id}`
- `POST /api/emprestimos` - body `{ "livroId", "leitorId", "dataPrevistaDevolucao?", "observacao?" }`
- `POST /api/emprestimos/{id}/devolucao` - body opcional `{ "dataDevolucao?", "observacao?" }`
- `POST /api/emprestimos/{id}/prorrogacao` (ADMIN) - body `{ "diasAdicionais" } ou { "novaData" }`

### Configurações (regras de negócio)
- `GET /api/configuracoes` | `GET /api/configuracoes/{chave}`
- `PUT /api/configuracoes/{chave}` (ADMIN) - body `{ "valor": "..." }`

## Regras de negócio parametrizáveis

| Chave                        | Padrão | Efeito |
|------------------------------|:------:|--------|
| `DIAS_PRAZO_DEVOLUCAO`       | 14     | prazo aplicado ao registrar empréstimo sem data |
| `MAX_EMPRESTIMOS_POR_LEITOR` | 3      | limite de empréstimos em aberto por leitor |
| `MAX_PRORROGACOES`           | 2      | quantas vezes um empréstimo pode ser prorrogado |
| `DIAS_MAX_POR_PRORROGACAO`   | 7      | dias máximos adicionados por prorrogação |
| `BLOQUEAR_LEITOR_COM_ATRASO` | true   | impede novo empréstimo para quem está em atraso |

Validações ao emprestar: o livro precisa ter exemplar disponível; leitor ativo, dentro do
limite de empréstimos e sem atraso (se a regra estiver ligada). Estoque (`quantidadeDisponivel`)
é ajustado automaticamente no empréstimo e na devolução, com trava de concorrência otimista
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
└── service/      regras de negócio
```

## Próximos passos

- Documentação da API com OpenAPI/Swagger
- Versionamento do schema com Flyway no lugar de `ddl-auto=update`
- Refresh token e access token de curta duração
- Multa por atraso e histórico de eventos do empréstimo
- Testes de integração dos controllers

## Autor

**João Victor Catanante**: [GitHub](https://github.com/Jhon-catanante)
