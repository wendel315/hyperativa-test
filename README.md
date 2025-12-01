# Card Management API

API REST segura para gerenciamento de números de cartões com autenticação JWT, criptografia de dados sensíveis e logging completo de requisições.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)

## 🚀 Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Security** com JWT Authentication
- **Spring Data JPA**
- **MySQL 8.0**
- **Lombok**
- **Maven**
- **JUnit 5** e **Mockito** para testes

## 📋 Funcionalidades

- ✅ Autenticação JWT para acesso seguro à API
- ✅ Cadastro individual de cartões via JSON
- ✅ Upload em lote de cartões via arquivo TXT
- ✅ Consulta de cartões por número
- ✅ Criptografia AES-256 para armazenamento seguro
- ✅ Logging automático de todas as requisições e respostas
- ✅ Tratamento global de exceções
- ✅ Validação de dados de entrada
- ✅ Testes unitários

## 🔧 Pré-requisitos

- Java 21 ou superior
- Maven 3.8+
- MySQL 8.0+
- Git

## ⚙️ Configuração do Ambiente

### 1. Clone o repositório

```bash
git clone <repository-url>
cd hyperativa_project
```

### 2. Inicie o MySQL com Docker Compose

```bash
docker-compose up -d mysql
```

Aguarde cerca de 10 segundos para o MySQL inicializar completamente.

O banco de dados `cardapi` será criado automaticamente.

### 3. Configure as variáveis de ambiente (opcional)

As seguintes variáveis já possuem valores padrão:

```bash
export DB_USERNAME=cardapi     # Padrão já configurado
export DB_PASSWORD=cardapi123  # Padrão já configurado
export JWT_SECRET=your_secret  # Padrão já configurado
```

### 4. Execute a aplicação

**Opção 1: Script automatizado (recomendado)**
```bash
./run.sh
```

**Opção 2: Maven direto**
```bash
mvn clean package -DskipTests
java -jar target/card-api-1.0.0.jar
```

**Opção 3: Maven Spring Boot**

```bash
mvn spring-boot:run
```

A aplicação estará disponível em `http://localhost:8080`

## 📝 Usuários Padrão

A aplicação cria automaticamente dois usuários na primeira execução:

- **Admin**: `username: admin` / `password: admin123`
- **User**: `username: user` / `password: user123`

## 🔐 Autenticação

### Login

**Endpoint:** `POST /api/v1/auth/login`

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

### Usar o Token

Adicione o token no header das requisições:

```
Authorization: Bearer {seu_token_aqui}
```

## 📡 Endpoints da API

### 1. Cadastrar Cartão Individual

**Endpoint:** `POST /api/v1/cards`

**Headers:**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Request:**
```json
{
  "cardNumber": "4532015112830366"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "createdAt": "2024-01-15T10:30:00"
}
```

### 2. Consultar Cartão

**Endpoint:** `GET /api/v1/cards/{cardNumber}`

**Headers:**
```
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "createdAt": "2024-01-15T10:30:00"
}
```

**Response (404 Not Found):**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Card not found",
  "path": "/api/v1/cards/1234567890123456"
}
```

### 3. Upload de Cartões em Lote

**Endpoint:** `POST /api/v1/cards/upload`

**Headers:**
```
Authorization: Bearer {token}
Content-Type: multipart/form-data
```

**Form Data:**
- `file`: arquivo .txt com um número de cartão por linha

**Response (200 OK):**
```json
{
  "totalProcessed": 10,
  "successCount": 8,
  "duplicateCount": 1,
  "errorCount": 1,
  "errors": [
    "Line 5: Invalid card number format - abc123"
  ]
}
```

## 📄 Formato do Arquivo TXT

O arquivo deve conter um número de cartão por linha:

```
4532015112830366
5425233430109903
374245455400126
6011000991300009
```

Um arquivo de exemplo está disponível em `sample-cards.txt`.

## 🧪 Testes

Execute os testes com:

```bash
mvn test
```

Para gerar relatório de cobertura:

```bash
mvn test jacoco:report
```

## 🔒 Segurança

### Criptografia

- Todos os números de cartão são criptografados com **AES-256** antes de serem armazenados
- As senhas dos usuários são armazenadas com **BCrypt**
- JWT com chave secreta configurável

### Logging

- Todas as requisições são registradas no banco de dados
- Logs incluem: endpoint, método, usuário, status, tempo de execução
- Informações sensíveis não são logadas

## 🗄️ Estrutura do Banco de Dados

### Tabela: users
- `id` (PK)
- `username` (unique)
- `password` (encrypted)
- `role`

### Tabela: cards
- `id` (PK)
- `card_number` (encrypted, unique, indexed)
- `created_at`
- `created_by` (FK -> users)

### Tabela: api_logs
- `id` (PK)
- `endpoint`
- `method`
- `request_body`
- `status_code`
- `response_body`
- `username`
- `timestamp`
- `execution_time_ms`

## 🐳 Docker (Opcional)

### Executar MySQL via Docker

```bash
docker run --name mysql-card-api \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=card_management \
  -p 3306:3306 \
  -d mysql:8.0
```

## 📊 Monitoramento

A aplicação registra logs detalhados de todas as operações:

```
2024-01-15 10:30:00 - API Request logged - POST /api/v1/cards - Status: 201 - User: admin - Time: 45ms
```

## 🛠️ Troubleshooting

### Erro de conexão com MySQL

Verifique se o MySQL está rodando:
```bash
mysql -u root -p
```

### Erro de autenticação

Certifique-se de que o token JWT está válido e não expirou (válido por 24h).

### Erro ao fazer upload

Verifique se o arquivo é .txt e está no formato correto (um cartão por linha).
