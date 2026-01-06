# Sistema de Farmácia - API REST

Sistema backend desenvolvido em **Java 17** com **Spring Boot** para gerenciamento completo de uma farmácia, incluindo controle de medicamentos, estoque, categorias, vendas, clientes e alertas.

## 📋 Descrição do Projeto

Este sistema oferece uma API REST completa para gerenciamento farmacêutico com as seguintes funcionalidades:

- **Medicamentos**: CRUD completo com validações de estoque, validade e status
- **Categorias**: Organização de medicamentos por categorias
- **Clientes**: Cadastro com validação de CPF e idade
- **Vendas**: Processamento de vendas com validações automáticas
- **Estoque**: Controle de entrada/saída com histórico completo
- **Alertas**: Notificações de estoque baixo e validade próxima
- **Autenticação**: Sistema de autenticação JWT com roles (ADMIN, GERENTE, USER)
- **Auditoria**: Registro completo de todas as operações realizadas

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security** (JWT)
- **PostgreSQL**
- **Swagger/OpenAPI 3**
- **Maven**
- **Bucket4j** (Rate Limiting)

## 📦 Pré-requisitos

- **Java 17+** instalado
- **Maven 3.6+** instalado
- **PostgreSQL 12+** instalado e rodando
- **Git** (opcional, para clonar o repositório)

## 🔧 Instalação e Configuração

### 1. Clonar o Repositório

```bash
git clone <url-do-repositorio>
cd ProjetoBackJava
```

### 2. Configurar o Banco de Dados

#### Criar o Banco de Dados

Execute o seguinte comando no PostgreSQL:

```sql
CREATE DATABASE farmacia_db;
```

Ou use pgAdmin para criar o banco de dados `farmacia_db`.

#### Configurar Variáveis de Ambiente (Opcional)

Crie um arquivo `.env` na raiz do projeto (ou configure as variáveis de ambiente do sistema):

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=farmacia_db
DB_USERNAME=postgres
DB_PASSWORD=sua_senha
JWT_SECRET=suaChaveSecretaSuperSeguraComPeloMenos256BitsParaHS256AlgorithmMudeEmProducao
JWT_EXPIRATION=86400000
```

**Nota**: Se não configurar as variáveis de ambiente, o sistema usará os valores padrão definidos em `application.yml`.

### 3. Ajustar Credenciais do Banco (se necessário)

Edite o arquivo `src/main/resources/application.yml` se precisar ajustar as credenciais:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:farmacia_db}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:sua_senha}
```

### 4. Compilar o Projeto

```bash
mvn clean install
```

### 5. Executar o Projeto

#### Opção 1: Executar com Maven

```bash
mvn spring-boot:run
```

#### Opção 2: Executar o JAR

```bash
mvn clean package
java -jar target/sistema-farmacia-1.0.0.jar
```

#### Opção 3: Usar Scripts (Windows)

```bash
scripts\rodar_projeto.bat
```

### 6. Verificar se Está Rodando

A aplicação estará disponível em: **http://localhost:8081**

Acesse a documentação Swagger em: **http://localhost:8081/swagger-ui.html**

## 🔐 Autenticação

O sistema utiliza **JWT (JSON Web Token)** para autenticação. Todos os endpoints (exceto login e alguns GET públicos) requerem autenticação.

### Usuários Padrão Criados Automaticamente

Ao iniciar a aplicação, os seguintes usuários são criados automaticamente:

| Username | Password | Role | Descrição |
|----------|----------|------|-----------|
| `admin` | `admin123` | ADMIN | Acesso completo ao sistema |
| `gerente` | `gerente123` | GERENTE | Acesso a vendas e estoque |
| `user` | `user123` | USER | Acesso básico |

### Como Autenticar

1. **Fazer Login**:

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Resposta**:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

2. **Usar o Token**:

Em requisições subsequentes, inclua o token no header:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### No Swagger UI

1. Acesse http://localhost:8081/swagger-ui.html
2. Clique no botão **"Authorize"** (cadeado) no topo
3. Cole o token obtido no login (apenas o token, sem "Bearer")
4. Clique em **"Authorize"** e depois em **"Close"**
5. Agora você pode testar os endpoints protegidos

## 📚 Documentação da API

### Swagger UI

Acesse: **http://localhost:8081/swagger-ui.html**

A documentação interativa mostra todos os endpoints disponíveis, parâmetros, exemplos de requisição e resposta.

### Base URL

Todos os endpoints estão prefixados com: `/api/v1`

## 🔌 Exemplos de Endpoints

### 1. Autenticação

#### Login

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

### 2. Medicamentos

#### Listar Medicamentos (Público)

```http
GET /api/v1/medicamentos
```

#### Criar Medicamento

```http
POST /api/v1/medicamentos
Authorization: Bearer <token>
Content-Type: application/json

{
  "nome": "Paracetamol 500mg",
  "fabricante": "Medley",
  "principioAtivo": "Paracetamol",
  "preco": 15.90,
  "quantidadeEstoque": 100,
  "dataValidade": "2025-12-31",
  "requerReceita": false,
  "ativo": true,
  "categoriaId": 1
}
```

#### Atualizar Status do Medicamento

```http
PATCH /api/v1/medicamentos/1/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "ativo": false
}
```

#### Buscar Medicamento por ID

```http
GET /api/v1/medicamentos/1
```

### 3. Categorias

#### Listar Categorias

```http
GET /api/v1/categorias
```

#### Criar Categoria

```http
POST /api/v1/categorias
Authorization: Bearer <token>
Content-Type: application/json

{
  "nome": "Analgésicos",
  "descricao": "Medicamentos para dor",
  "ativo": true
}
```

### 4. Clientes

#### Criar Cliente

```http
POST /api/v1/clientes
Authorization: Bearer <token>
Content-Type: application/json

{
  "nome": "João Silva",
  "cpf": "12345678901",
  "email": "joao.silva@email.com",
  "telefone": "(11) 98765-4321",
  "dataNascimento": "1990-01-15",
  "endereco": "Rua Exemplo, 123 - São Paulo, SP"
}
```

**Validações**:
- CPF deve ter 11 dígitos e ser válido (algoritmo de validação)
- Email é obrigatório e deve ser válido
- Cliente deve ter mais de 18 anos para realizar compras

### 5. Estoque

#### Registrar Entrada

```http
POST /api/v1/estoque/entrada
Authorization: Bearer <token>
Content-Type: application/json

{
  "medicamentoId": 1,
  "quantidade": 50,
  "observacao": "Compra de fornecedor"
}
```

#### Registrar Saída

```http
POST /api/v1/estoque/saida
Authorization: Bearer <token>
Content-Type: application/json

{
  "medicamentoId": 1,
  "quantidade": 10,
  "observacao": "Ajuste de estoque"
}
```

#### Consultar Estoque

```http
GET /api/v1/estoque/1
Authorization: Bearer <token>
```

### 6. Vendas

#### Criar Venda

```http
POST /api/v1/vendas
Authorization: Bearer <token>
Content-Type: application/json

{
  "clienteId": 1,
  "itens": [
    {
      "medicamentoId": 1,
      "quantidade": 2,
      "precoUnitario": 15.90
    }
  ]
}
```

**Validações Automáticas**:
- Cliente deve ter mais de 18 anos
- Medicamento deve estar ativo
- Medicamento não pode estar vencido
- Estoque deve ser suficiente
- Preço unitário deve corresponder ao preço atual do medicamento
- Valor total é calculado automaticamente no backend

### 7. Alertas

#### Estoque Baixo

```http
GET /api/v1/alertas/estoque-baixo?quantidadeMinima=10
```

#### Validade Próxima

```http
GET /api/v1/alertas/validade-proxima?dias=30
```

## 🔒 Permissões e Roles

O sistema possui 3 níveis de acesso:

| Role | Permissões |
|------|------------|
| **ADMIN** | Acesso completo a todos os recursos |
| **GERENTE** | Acesso a vendas e estoque, além de operações básicas |
| **USER** | Acesso básico (CRUD de medicamentos e categorias) |

### Endpoints Públicos (sem autenticação)

- `GET /api/v1/medicamentos` - Listar medicamentos
- `GET /api/v1/medicamentos/{id}` - Buscar medicamento
- `GET /api/v1/categorias` - Listar categorias
- `GET /api/v1/categorias/{id}` - Buscar categoria
- `GET /api/v1/alertas/**` - Alertas
- `POST /api/v1/auth/login` - Login

## 🗄️ Estrutura do Banco de Dados

O sistema cria automaticamente as seguintes tabelas:

- `medicamentos` - Medicamentos cadastrados
- `categorias` - Categorias de medicamentos
- `clientes` - Clientes cadastrados
- `vendas` - Vendas realizadas
- `itens_venda` - Itens de cada venda
- `movimentacoes_estoque` - Histórico de movimentações
- `usuarios` - Usuários do sistema
- `auditoria` - Log de auditoria de operações

## 🛠️ Desenvolvimento

### Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/farmacia/
│   │   ├── controller/     # Controllers REST
│   │   ├── service/        # Lógica de negócio
│   │   ├── repository/     # Repositórios JPA
│   │   ├── entity/         # Entidades JPA
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── security/       # Configurações de segurança
│   │   ├── config/         # Configurações gerais
│   │   ├── filter/         # Filtros HTTP
│   │   ├── util/           # Utilitários
│   │   └── exception/      # Tratamento de exceções
│   └── resources/
│       └── application.yml # Configurações da aplicação
└── test/                   # Testes (opcional)
```

## 🐛 Troubleshooting

### Erro: Porta 8081 já está em uso

Execute o script para encerrar processos na porta:

```bash
scripts\parar_projeto.bat
```

Ou manualmente:

```bash
netstat -ano | findstr :8081
taskkill /F /PID <PID>
```

### Erro: Banco de dados não conecta

1. Verifique se o PostgreSQL está rodando
2. Confirme as credenciais em `application.yml` ou variáveis de ambiente
3. Verifique se o banco `farmacia_db` foi criado

### Erro: "No plugin found for prefix 'spring'"

Execute:

```bash
mvn clean install -U
```

E certifique-se de estar usando o comando correto:

```bash
mvn spring-boot:run
```

## 📝 Licença

Este projeto foi desenvolvido como desafio técnico.

## 👥 Autor

Sistema de Farmácia - Desenvolvido com Spring Boot

---

**Versão**: 1.0.0  
**Última Atualização**: 2025-01-01

