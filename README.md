# Sistema de Almoxarifado Industrial - API REST

API REST desenvolvida com Spring Boot 3 para gestão e controle de estoque de almoxarifado industrial (Indústria de Bebidas).

---

##  o que ja ta pronto
Banco de Dados & Infraestrutura: Tabelas MySQL e application.properties.

Camada Model (model): 5 entidades mapeadas com JPA, BigDecimal e FetchType.LAZY.

Camada Repository (repository): 5 interfaces com consultas customizadas (findByAtivoTrue, buscarEstoqueAbaixoDoMinimo, etc.).

Camada Service (service): Regras de negócio, validações de duplicidade, Soft Delete e cálculo auditável de estoque nas 5 classes.

##  oq falta fazer

Camada DTO (dto): Criar classes (ou records) de entrada (RequestDTO) e saída (ResponseDTO) com anotações de validação (@NotNull, @NotBlank, @Positive).
Ponto de atenção: Como mapeamos os relacionamentos com FetchType.LAZY no model, se o Controller devolver a entidade pura direto no JSON, o Jackson (conversor JSON do Spring) vai estourar erro de serialização. Os DTOs evitam esse erro e impedem que a senha do usuário vaze nas respostas.
Camada Controller (controller) — Em andamento: Concluir os endpoints REST (GET, POST, PUT, PATCH/DELETE) para os 5 recursos, recebendo e devolvendo os DTOs e delegando as ações para os Services.

Tratamento Global de Exceções (exception): Criar uma classe com @RestControllerAdvice para interceptar as exceções que já colocamos nos Services (IllegalArgumentException e IllegalStateException) e devolver um JSON limpo com status HTTP 400 ou 422 em vez de um erro 500 genérico.

Segurança (security): Configurar o Spring Security com autenticação via token JWT, liberar a rota de login e ativar a criptografia de senhas (BCryptPasswordEncoder) naquela linha que deixamos marcada no UsuarioService.

Testes End-to-End: Validar o fluxo completo no Postman ou Insomnia (cadastro de usuário  login/token  cadastro de fornecedor, setor e insumo  entrada de estoque  saída e teste de bloqueio de saldo negativo).


---

## IMPORTANTE, COMO RODAR O ARQUIVO NA SUA MAQUINA

1. Certifique-se de ter o **Java 17** e o **MySQL Server** instalados.
2. Execute o script de criação do banco de dados MySQL na sua máquina local.
3. Configure o seu usuário e senha local do MySQL no arquivo `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/industria_bebidas
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
