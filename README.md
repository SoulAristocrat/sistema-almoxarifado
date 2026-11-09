# Sistema de Almoxarifado Industrial - API REST

API REST desenvolvida com Spring Boot 3 para gestão e controle de estoque de almoxarifado industrial (Indústria de Bebidas).

---

##  o que ja ta pronto

### 1. Banco de Dados & Infraestrutura
- **Banco de Dados Relacional (MySQL):** Script SQL executado contendo a estrutura base de tabelas do sistema.
- **Configuração da Aplicação:** Setup do projeto Java 17 (LTS), Spring Boot 3, Maven e conexão MySQL via `application.properties`.

### 2. Camada Model (`com.industria.sistema_almoxarifado.model`)
Mapeamento Objeto-Relacional (ORM) com JPA/Hibernate das 5 entidades principais:
- **`Usuario`:** Armazena operadores e gestores do sistema.
- **`Setor`:** Setores industriais destinatários dos insumos (ex: Envasamento, Fermentação).
- **`Fornecedor`:** Cadastro das empresas fornecedoras (CNPJ único).
- **`Insumo`:** Registro das matérias-primas em estoque, limite mínimo (`estoqueMinimo`) e relacionamento com fornecedor (usando `BigDecimal` e `FetchType.LAZY`).
- **`Movimentacao`:** Histórico auditável e imutável de entradas e saídas de estoque, contendo saldos anteriores/atuais, lote, validade, datas (`OffsetDateTime`), setor e usuário responsável.

### 3. Camada Repository (`com.industria.sistema_almoxarifado.repository`)
Interfaces de persistência que herdam do `JpaRepository`, prontas para abstrair operações no MySQL:
- **`UsuarioRepository`:** Métodos de CRUD e buscas por login (`findByLogin`, `existsByLogin`).
- **`SetorRepository`:** Métodos de CRUD e validação por nome (`findByNome`, `existsByNome`).
- **`FornecedorRepository`:** Métodos de CRUD e validação por CNPJ (`findByCnpj`, `existsByCnpj`).
- **`InsumoRepository`:** Métodos de CRUD e listagem de ativos (`findByAtivoTrue`).
- **`MovimentacaoRepository`:** Métodos de CRUD e busca de histórico de movimentação por insumo (`findByInsumoId`).

---

##  oq falta fazer

1. **Camada DTO (`dto`):** Criar objetos de transferência de dados para entrada/saída das requisições e aplicar validações de formulário (`@NotNull`, `@NotBlank`, etc.).
2. **Camada Service (`service`):** Implementar as regras de negócio do estoque (cálculo automático de saldos, impedimento de estoque negativo e validação de movimentações).
3. **Segurança (`security`):** Configurar o Spring Security com tokens JWT para autenticação das rotas e criptografia de senhas (`BCryptPasswordEncoder`).
4. **Camada Controller (`controller`):** Expor os endpoints REST HTTP (`GET`, `POST`, `PUT`, `DELETE`) para consumo da aplicação.
5. **Tratamento de Exceções (`exception`):** Criar um manipulador global de erros (`@ControllerAdvice`) para retornar respostas HTTP padronizadas em JSON (400, 404, 422).
6. **Testes do Sistema:** Testar as rotas da API em conjunto usando Postman ou Insomnia.

---

## IMPORTANTE, COMO RODAR O ARQUIVO NA SUA MAQUINA

1. Certifique-se de ter o **Java 17** e o **MySQL Server** instalados.
2. Execute o script de criação do banco de dados MySQL na sua máquina local.
3. Configure o seu usuário e senha local do MySQL no arquivo `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/industria_bebidas
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha