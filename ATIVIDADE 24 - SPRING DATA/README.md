# Atividade 24 - Lombok e Log no projeto

Branch: `feature/atividade-24-spring-data`. A branch e esta pasta usam o nome que o enunciado pede, "SPRING DATA", mesmo que o tema desta atividade seja Lombok e Log.

## Task 01 - Dependência e IDE
- `pom.xml`: `org.projectlombok:lombok` 1.18.38 (a mesma versão que o Spring Boot 3.5.0 gerencia) com `<scope>provided</scope>`. Ela só existe na compilação e não vai para o jar.
- O processamento de anotações foi ligado de forma explícita no `maven-compiler-plugin` (`annotationProcessorPaths`), porque nos JDKs mais novos o Lombok não roda só por estar no classpath. No NetBeans, o projeto Maven usa essa configuração.
- Conferência: os getters de `Produto` e `Categoria` deixaram de existir no código-fonte, e os services, as telas e os testes continuam chamando `getNome()`, `getPreco()` etc. O projeto compila e os testes passam (prints 1 e 2).

## Task 02 - Entidades enxutas
`Produto` e `Categoria`, e também a superclasse `PersistenceEntity`, agora usam:
- `@Getter` e `@Setter` em cada atributo, e não no topo da classe;
- `@NoArgsConstructor` e `@AllArgsConstructor`. O construtor de 4 argumentos de `Produto` (`nome, fornecedor, preco, estoque`), usado pela tela e pelos testes, continua existindo e agora só repassa para o `@AllArgsConstructor`;
- `@ToString` e `@EqualsAndHashCode`;
- nenhuma `@Entity` usa `@Data`.

Adaptações ao projeto:
- **Não existe atributo `senha`.** O projeto não tem entidade `Usuario`; as entidades são `Produto` e `Categoria`. O campo que precisa ficar fora do `toString`/`equals` aqui é `Produto.categoria`, que é `LAZY`: tocar nele fora da sessão do Hibernate lança `LazyInitializationException`. Por isso ficou `@ToString(exclude = "categoria")` e `@EqualsAndHashCode(exclude = "categoria")`.
- **O `id` entra no `equals` (`callSuper = true`).** Um `equals` só com os campos faria dois produtos diferentes com o mesmo nome, preço e estoque serem considerados "iguais", e os Fakes dos testes usam `indexOf`/`remove`, que dependem do `equals`.
- **O `id` continua com setter.** O enunciado pede só `@Getter` no `id`, mas as telas (editar/excluir pela linha selecionada) e os Fakes dos testes chamam `setId(...)`. Tirar o setter obrigaria a mudar os testes, o que a Task 03 proíbe.

`git diff --stat` das entidades (print `1-git-diff-stat.png`):

```
 .../infrastructure/entity/PersistenceEntity.java   | 20 ++++-----
 .../java/br/com/ifba/produto/entity/Categoria.java | 24 +++++------
 .../java/br/com/ifba/produto/entity/Produto.java   | 47 ++++++++++------------
 3 files changed, 44 insertions(+), 47 deletions(-)
```

**47 linhas apagadas nas entidades** (getters, setters, construtores e o `id` escrito à mão). O código encolheu mesmo com as entidades ganhando `toString`, `equals` e `hashCode`, que antes não existiam. Na atividade inteira foram 96 linhas apagadas: as entidades e os 4 construtores dos services e controllers.

## Task 03 - A suíte não muda
`mvn test`: **49 testes, 0 falhas, 0 erros** (print `2-testes-barra-verde.png`). O `git diff --stat main -- src/test` sai vazio: nenhuma classe de teste foi alterada.

Nenhum teste quebrou. O risco previsto no enunciado, um `equals` que passa a comparar campos que não devia, foi tratado na Task 02: o `equals` inclui o `id` e deixa a `categoria` LAZY de fora.

## Task 04 - @RequiredArgsConstructor
`ProdutoService`, `CategoriaService`, `ProdutoController` e `CategoriaController` perderam o construtor escrito à mão e ganharam `@RequiredArgsConstructor`. Os atributos injetados já eram `final`. As telas (`TelaProdutos`, `TelaCategorias`) continuam com o construtor, porque ele também monta a tela (`montarTela()`), e isso não é só injeção.

A aplicação sobe normalmente pelo Spring (print `3-tela-abrindo.png`).

## Task 05 - Aposente o println
O projeto não tinha `System.out.println`. Quem imprimia no console eram as telas, com `java.util.logging`. Elas passaram a usar `@Slf4j`, e os services ganharam log nos quatro níveis, sempre com `{}` e nunca com concatenação:

| Nível | Onde |
|---|---|
| INFO | salvar, editar e excluir produto/categoria |
| DEBUG | dados validados e termo de busca |
| WARN | regra de negócio recusada (ex.: "Informe o nome do produto.") e aviso mostrado ao usuário |
| ERROR | falha no banco, com a causa em uma linha (ex.: excluir categoria em uso) |

No `application.properties`: o log vai também para `logs/app.log` (pasta no `.gitignore`), num formato curto. O pacote `br.com.ifba` mostra até DEBUG. Hibernate, Hikari e Flyway só aparecem em aviso ou erro, e o `SqlExceptionHelper` do Hibernate foi desligado, porque repetia o erro que o service já registra.

Senha: o projeto não tem campo de senha, e nenhum log grava dados pessoais.

`logs/app.log` depois de usar a tela:

```
09:03:42 DEBUG ProdutoService : Produto valido: preco=49.90, estoque=3
09:03:42 INFO  ProdutoService : Salvando produto: Mouse sem fio
09:03:42 INFO  ProdutoService : Produto cadastrado: id=3
09:03:49 WARN  ProdutoService : Produto recusado: Informe o nome do produto.
09:03:54 DEBUG ProdutoService : Buscando produtos por nome: mouse
09:04:02 INFO  CategoriaService : Excluindo categoria: id=1
09:04:02 ERROR CategoriaService : Falha ao excluir a categoria: Referential integrity constraint violation: "FK_PRODUTO_CATEGORIA: ..."
09:04:02 WARN  TelaCategorias : Usuario avisado na tela: nao foi possivel excluir a categoria (verifique se ela não está em uso por algum produto)
```

Quatro níveis, nenhum `println`, nenhuma senha.

## Prints
- `1-git-diff-stat.png`: `git diff --stat` das entidades e da atividade inteira
- `2-testes-barra-verde.png`: suíte completa, 49/49, e o diff vazio em `src/test`
- `3-tela-abrindo.png`: a aplicação aberta pelo Spring, depois de cadastrar um produto pela tela
- `4-console-log.png`: console e `logs/app.log` com as mensagens do projeto, sem o ruído do Hibernate
- `5-erro-registrado-no-log.png`: o erro (excluir categoria em uso) que gerou a linha ERROR do log

Os prints foram tirados de uma execução real do projeto num ambiente Linux com tela virtual, e não no NetBeans.
