# Atividade 23 - Spring Data no projeto

Branch: `feature/atividade-23-spring-data`

## Task 01 - Dependência e configuração
- `pom.xml`: `spring-boot-starter-data-jpa`. Para as versões do Spring Data, do Hibernate, do Flyway, do H2 e do JUnit ficarem compatíveis entre si, o projeto passou a importar o `spring-boot-dependencies` 3.5.0.
- O Spring Boot agora cria o DataSource a partir do `application.properties`, roda as migrations do Flyway e sobe o JPA. A linha que evita a briga com as migrations é `spring.jpa.hibernate.ddl-auto=validate`: o schema é das migrations, e o Hibernate só confere.

## Task 02 - O que ficou sem dono
Foram apagados `GenericDao`, `GenericIDao`, `ProdutoDao`, `CategoriaDao` e `JPAUtil`. Junto com eles saíram a `MigracaoBanco` e a `ConfiguracaoBanco` (o Spring Boot faz o trabalho delas) e os dois `persistence.xml`.

No lugar entraram `ProdutoRepository` e `CategoriaRepository`, do Spring Data. Os services continuam recebendo `ProdutoIDao` e `CategoriaIDao` pelo construtor, mas agora quem implementa essas interfaces é o repositório.

`git diff --stat` do commit `7d73cd9`:

```
 pom.xml                                            |  45 +++---
 src/main/java/br/com/ifba/ProjetoApplication.java  |   5 -
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 155 --------------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  31 ----
 .../infrastructure/util/ConfiguracaoBanco.java     |  82 -----------
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  45 ------
 .../ifba/infrastructure/util/MigracaoBanco.java    |  28 ----
 .../java/br/com/ifba/produto/dao/CategoriaDao.java |  27 ----
 .../br/com/ifba/produto/dao/CategoriaIDao.java     |  30 +++-
 .../java/br/com/ifba/produto/dao/ProdutoDao.java   |  41 ------
 .../java/br/com/ifba/produto/dao/ProdutoIDao.java  |  28 +++-
 .../produto/repository/CategoriaRepository.java    |  50 +++++++
 .../ifba/produto/repository/ProdutoRepository.java |  72 ++++++++++
 .../com/ifba/produto/service/CategoriaService.java |  36 +++--
 .../com/ifba/produto/service/ProdutoIService.java  |   2 +
 .../com/ifba/produto/service/ProdutoService.java   |  40 +++++-
 src/main/resources/META-INF/persistence.xml        |  15 --
 src/main/resources/application.properties          |   4 +-
 .../br/com/ifba/produto/dao/CategoriaDaoTest.java  |  66 ---------
 .../br/com/ifba/produto/dao/ProdutoDaoTest.java    | 153 --------------------
 .../repository/CategoriaRepositoryTest.java        |  72 ++++++++++
 .../produto/repository/ProdutoRepositoryTest.java  | 158 +++++++++++++++++++++
 .../produto/service/CategoriaNomeUnicoTest.java    |  58 ++++++++
 .../com/ifba/produto/service/FakeCategoriaDao.java |  11 +-
 .../com/ifba/produto/service/FakeProdutoDao.java   |   9 ++
 .../service/ProdutoServiceErroDeBancoTest.java     |  30 ++++
 src/test/resources/META-INF/persistence.xml        |  16 ---
 src/test/resources/application.properties          |   4 +-
 28 files changed, 594 insertions(+), 719 deletions(-)
```

**719 linhas removidas no total.** Só os arquivos apagados de `src/main` somam 440 linhas (GenericDao 155, ConfiguracaoBanco 82, JPAUtil 45, ProdutoDao 41, GenericIDao 31, MigracaoBanco 28, CategoriaDao 27 e persistence.xml 15). Os repositórios que entraram no lugar têm 122 linhas.

## Task 03 - A suíte não muda
`ProdutoServiceTest`, `CategoriaServiceTest` e `ValidadorUsuarioTest` não foram alterados e continuam passando com o FakeDao, sem subir o Spring.

O `ProdutoDaoTest` e o `CategoriaDaoTest` testavam exatamente as classes que esta atividade manda apagar. Por isso, os mesmos casos foram para `ProdutoRepositoryTest` e `CategoriaRepositoryTest`, com `@DataJpaTest` e H2 em memória. Os dois Fakes ganharam os métodos novos das interfaces.

Resultado: 49 testes, 100% verdes (`1-testes-barra-verde.jpg`).

## Task 04 - Consulta derivada
O projeto não tem `UsuarioRepository`, então a regra equivalente é o nome único da categoria. Antes, a `CategoriaService` buscava a categoria inteira por nome e comparava o id. Agora ela pergunta ao banco só se o nome existe:
- `existsByNomeIgnoreCase(nome)`, ao cadastrar;
- `existsByNomeIgnoreCaseAndIdNot(nome, id)`, ao editar, sem contar a própria categoria.

Os testes estão em `CategoriaNomeUnicoTest` (regra no service) e `CategoriaRepositoryTest` (as consultas no banco).

## Task 05 - Consulta com @Query
`ProdutoRepository.findReposicaoDoFornecedor(fornecedor, limite)` traz os produtos do fornecedor (sem diferenciar maiúsculas) com estoque abaixo do limite, ordenados por estoque e depois por nome. Pelo nome derivado, seria `findByFornecedorIgnoreCaseAndEstoqueLessThanOrderByEstoqueAscNomeAsc`. O teste está em `ProdutoRepositoryTest`.

## Prints
- `1-testes-barra-verde.jpg`: suíte completa no NetBeans
- `2-tela-abrindo.jpg`: a aplicação subindo com o Spring Data (HikariPool e JPA no log) e um produto cadastrado pela tela
