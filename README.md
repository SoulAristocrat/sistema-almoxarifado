# Sistema de Almoxarifado Industrial - API REST

API REST desenvolvida com Spring Boot 3 para gestão e controle de estoque de almoxarifado industrial (Indústria de Bebidas).

---

##  o que ja ta pronto
Banco de Dados & Infraestrutura: Tabelas MySQL e application.properties.

Camada Model (model): 5 entidades mapeadas com JPA, BigDecimal e FetchType.LAZY.

Camada Repository (repository): 5 interfaces com consultas customizadas (findByAtivoTrue, buscarEstoqueAbaixoDoMinimo, etc.).

Camada Service (service): Regras de negócio, validações de duplicidade, Soft Delete e cálculo auditável de estoque nas 5 classes.

##  oq falta fazer

## 🚧 O que falta fazer (Roadmap)

- **Finalização dos Controllers (`controller`):** Concluir os endpoints REST restantes (`GET`, `POST`, `PUT`, `PATCH`/`DELETE`) para os 5 recursos (`Fornecedor`, `Insumo`, `Setor`, `Usuario` e `Movimentacao`).
- **Segurança (`security`):** Configurar o Spring Security com autenticação via token JWT, liberar a rota de login e ativar a criptografia de senhas (`BCryptPasswordEncoder`) no `UsuarioService`.
- **Testes End-to-End:** Validar o fluxo completo no Postman ou Insomnia (cadastro de usuário, login/token, cadastro de fornecedor, setor e insumo, entrada de estoque, saída e teste de bloqueio de saldo negativo).


---

## IMPORTANTE, COMO RODAR O ARQUIVO NA SUA MAQUINA

1. Certifique-se de ter o **Java 17** e o **MySQL Server** instalados.
2. Execute o script de criação do banco de dados MySQL na sua máquina local.
3. Configure o seu usuário e senha local do MySQL no arquivo `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/industria_bebidas
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
