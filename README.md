# Sistema de Almoxarifado — Indústria de Bebidas (API REST)

API REST desenvolvida em **Java 17** e **Spring Boot** para o gerenciamento de estoque, cadastros auxiliares, rastreabilidade de movimentações e alertas de estoque crítico de uma indústria de bebidas.

---

## O que foi usado???

- **Linguagem:** Java 17
- **Framework:** Spring Boot (Web MVC, Data JPA, Validation, Security)
- **Banco de Dados:** MySQL (`industria_bebidas`)
- **Autenticação e Segurança:** JWT (*Stateless* com assinatura `HMAC-SHA256`) e criptografia de senhas com `BCrypt`
- **Build:** Maven

---

## Arquitetura do Projeto

O projeto segue o padrão de arquitetura em camadas para separação de responsabilidades e isolamento do modelo de domínio:

```text
src/main/java/com/industria/sistema_almoxarifado/
├── config/          # Inicialização de dados padrão (DataInitializer)
├── controller/      # Endpoints REST e tratamento de requisições HTTP
├── dto/             # Contratos imutáveis (Java Records) de entrada e saída
├── enums/           # Enumerações de domínio (TipoMovimentacao)
├── exception/       # Tratamento global de exceções (GlobalExceptionHandler)
├── model/           # Entidades JPA mapeadas para o MySQL
├── repository/      # Interfaces Spring Data JPA e consultas customizadas
├── security/        # Configuração do Spring Security, CORS, Filtro e Serviço JWT
└── service/         # Regras de negócio, validações e controle transacional
```

---

## Funcionalidades e Regras de Negócio

- **Autenticação Stateless (JWT):**
  - Endpoint público de login (`POST /api/auth/login`) com expiração configurável (`3600s` por padrão).
  - Criação automática do administrador inicial (`admin` / `admin123`) caso a tabela de usuários esteja vazia.
  - Identificação automática do usuário responsável ao registrar movimentações a partir do token enviado no header `Authorization: Bearer <token>`.
- **Controle de Estoque e Concorrência:**
  - Bloqueio pessimista (`PESSIMISTIC_WRITE`) no banco de dados durante movimentações para evitar condições de corrida e saldo negativo.
  - Precisão decimal com `BigDecimal`: insumos em `UN` aceitam apenas valores inteiros; insumos em `KG` ou `L` aceitam até 3 casas decimais.
  - Exigência de setor de destino ativo para saídas e bloqueio de saída superior ao saldo disponível (`409 Conflict`).
  - Lote e validade permitidos apenas em movimentações de `ENTRADA`.
- **Exclusão Híbrida (Integridade Referencial):**
  - Registros de `Setor`, `Fornecedor` e `Insumo` que já possuem histórico vinculado são inativados logicamente (`ativo = false`); registros sem vínculos são removidos fisicamente do banco.
- **Alertas de Estoque Crítico:**
  - Listagem automática de insumos ativos com `quantidadeAtual <= estoqueMinimo`.
- **Respostas de Erro Padronizadas:**
  - Todas as falhas retornam JSON estruturado (`status`, `mensagem`, `timestamp`) com os códigos semânticos `400`, `401`, `404`, `409` e `500`.

---

## Como Executar o Projeto

### 1. Pré-requisitos
- **Java JDK 17+**
- **Maven 3.8+**
- **MySQL 8+** rodando localmente na porta `3306`

### 2. Banco de Dados
Crie o banco de dados `industria_bebidas` no MySQL e execute o script DDL das tabelas (`usuario`, `setor`, `fornecedor`, `insumo`, `movimentacao`).

### 3. Variáveis de Ambiente
Configure as variáveis de ambiente na sua IDE (IntelliJ) ou terminal antes de iniciar a aplicação:

| Variável | Descrição | Valor Padrão |
| :--- | :--- | :--- |
| `DB_PASSWORD` | Senha do usuário `root` do MySQL | *É vazia* |
| `JWT_SECRET` | Chave secreta usada para assinar tokens JWT | `chave-secreta-almoxarifado-industria-bebidas-2026` |

### 4. Executando a Aplicação
Pelo terminal, na raiz do projeto:

```bash
./mvnw spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

### 5. Credenciais Iniciais
Ao iniciar com o banco vazio, o sistema cria automaticamente:
- **Login:** `gabriel`
- **Senha:** `admin123`

---

Lembrando que, esse sistema é so o back-end, então vai ter que testar usando o POSTMAN por exemplo.

---

## Documentação dos Endpoints

> Com exceção de `POST /api/auth/login`, todas as rotas exigem o cabeçalho:  
> `Authorization: Bearer <seu_token_jwt>`

### Autenticação
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Autentica o usuário e retorna o token JWT |

### Usuários
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/usuarios/me` | Retorna os dados do usuário autenticado |
| `GET` | `/api/usuarios` | Lista usuários (`?ativo=true\|false\|todos`) |
| `GET` | `/api/usuarios/{id}` | Busca usuário por ID |
| `POST` | `/api/usuarios` | Cadastra novo usuário (senha com mínimo de 8 caracteres) |
| `PUT` | `/api/usuarios/{id}` | Atualiza nome, login e status do usuário |
| `DELETE` | `/api/usuarios/{id}` | Inativa o usuário |

### Setores
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/setores` | Lista setores (`?ativo=true\|false\|todos`) |
| `GET` | `/api/setores/{id}` | Busca setor por ID |
| `POST` | `/api/setores` | Cadastra novo setor |
| `PUT` | `/api/setores/{id}` | Atualiza dados e status do setor |
| `DELETE` | `/api/setores/{id}` | Exclui ou inativa o setor conforme histórico |

### Fornecedores
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/fornecedores` | Lista fornecedores (`?ativo=true\|false\|todos`) |
| `GET` | `/api/fornecedores/{id}` | Busca fornecedor por ID |
| `POST` | `/api/fornecedores` | Cadastra novo fornecedor (normaliza CNPJ para 14 dígitos) |
| `PUT` | `/api/fornecedores/{id}` | Atualiza dados e status do fornecedor |
| `DELETE` | `/api/fornecedores/{id}` | Exclui ou inativa o fornecedor conforme vínculo com insumos |

### Insumos
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/insumos` | Lista insumos (`?ativo=true\|false\|todos&nome=...`) |
| `GET` | `/api/insumos/{id}` | Busca insumo por ID |
| `POST` | `/api/insumos` | Cadastra novo insumo (`UN`, `KG` ou `L`) |
| `PUT` | `/api/insumos/{id}` | Atualiza dados e status do insumo |
| `DELETE` | `/api/insumos/{id}` | Exclui ou inativa o insumo conforme movimentações |

### Movimentações e Alertas
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/movimentacoes` | Histórico com filtros (`insumoId`, `setorId`, `usuarioId`, `tipo`, `dataInicio`, `dataFim`) |
| `GET` | `/api/movimentacoes/{id}` | Detalha uma movimentação por ID |
| `POST` | `/api/movimentacoes` | Registra `ENTRADA` ou `SAIDA` e atualiza o saldo do insumo |
| `GET` | `/api/alertas/estoque` | Lista insumos ativos com estoque atual menor ou igual ao mínimo |
