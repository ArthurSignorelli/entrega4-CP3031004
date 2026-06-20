# Projeto Microsserviços — Autenticação OTP com Spring Boot e Node.js

## Arquitetura

O projeto é composto por três serviços independentes que se comunicam via RabbitMQ (CloudAMQP):

```
[Usuário] → [Frontend Node.js :3000]
                    ↓ HTTP REST
            [User Service Spring Boot :8081]
                    ↓ RabbitMQ (CloudAMQP)
            [Email Service Spring Boot :8082]
                    ↓ SMTP Gmail
            [Caixa de e-mail do usuário]
```

### Responsabilidades
- **user-service** (porta 8081): autenticação JWT, geração de OTP, cadastro de perfil, segurança com Spring Security
- **email-service** (porta 8082): consome fila RabbitMQ e envia e-mails reais via SMTP Gmail
- **frontend** (porta 3000): interface web com Node.js + Express (login por OTP, cadastro de perfil, dashboard)

### Fluxo completo
1. Usuário acessa http://localhost:3000 e informa o e-mail
2. user-service gera código OTP de 6 dígitos e publica na fila RabbitMQ
3. email-service consome a fila e envia o e-mail real via Gmail
4. Usuário informa o código → user-service valida e retorna JWT
5. Frontend redireciona para /register (cadastro de nome e cargo)
6. Após cadastro, redireciona para /dashboard (endpoint protegido + perfil)

---

## Pré-requisitos

- Java 17+
- Apache Maven 3.6+
- Node.js 18+
- Conta Gmail com senha de aplicativo gerada
- Conta CloudAMQP (plano gratuito Little Lemur)

---

## Configuração

### 1. Email Service — credenciais Gmail

Edite o arquivo `email-service/src/main/resources/application.properties`:

```properties
spring.mail.username=SEU_EMAIL@gmail.com
spring.mail.password=SUA_SENHA_DE_APLICATIVO_SEM_ESPACOS
```

> Para gerar a senha de aplicativo: myaccount.google.com → Segurança → Verificação em duas etapas → Senhas de app

### 2. RabbitMQ

Já configurado com credenciais CloudAMQP nos dois serviços Spring Boot. Se quiser usar sua própria instância, altere em ambos os `application.properties`:

```properties
spring.rabbitmq.addresses=amqps://USUARIO:SENHA@HOST/VHOST
broker.queue.email.name=default.email
```

### 3. Banco de dados

Ambos os serviços usam H2 em memória (sem instalação necessária). Os dados são reiniciados ao parar os serviços.

---

## Como executar

### Opção 1 — Script automático (Windows PowerShell)

```powershell
.\iniciar.ps1
```

O script abrirá 3 terminais separados e iniciará todos os serviços automaticamente.

### Opção 2 — Manualmente (3 terminais separados)

**Terminal 1 — user-service:**
```powershell
cd user-service
mvn spring-boot:run
```
Aguarde: `Started SecrestApplication` na porta 8081

**Terminal 2 — email-service:**
```powershell
cd email-service
mvn spring-boot:run
```
Aguarde: `Started EmailServiceApplication` na porta 8082

**Terminal 3 — frontend:**
```powershell
cd frontend
npm install
npm start
```
Aguarde: `Frontend rodando em http://localhost:3000`

---

## Testando o fluxo

1. Acesse **http://localhost:3000**
2. Informe um e-mail real → clique em **Enviar código**
3. Verifique o e-mail recebido com o código de 6 dígitos
4. Insira o código → será redirecionado para **/register**
5. Preencha nome e selecione cargo → clique em **Salvar e continuar**
6. No **dashboard**:
   - Clique em **Testar endpoint protegido** → deve exibir mensagem de sucesso ✅
   - Clique em **Meu perfil** → exibe e-mail, nome e cargo cadastrados
   - Clique em **Sair** → limpa sessão e redireciona para a tela inicial

---

## Portas e URLs úteis

| Serviço       | URL                          | Descrição                  |
|---------------|------------------------------|----------------------------|
| Frontend      | http://localhost:3000        | Interface web              |
| user-service  | http://localhost:8081        | API REST                   |
| email-service | http://localhost:8082        | Consumer RabbitMQ          |
| H2 user-svc   | http://localhost:8081/h2-console | Banco do user-service  |
| H2 email-svc  | http://localhost:8082/h2-console | Banco do email-service |

---

## Endpoints principais (user-service)

| Método | Endpoint                  | Auth | Descrição                        |
|--------|---------------------------|------|----------------------------------|
| POST   | /auth/request-code        | ❌   | Solicita código OTP por e-mail   |
| POST   | /auth/verify-code         | ❌   | Valida código e retorna JWT      |
| POST   | /users/update-profile     | ✅   | Atualiza nome e cargo do usuário |
| GET    | /users/me                 | ✅   | Retorna dados do perfil          |
| GET    | /users/test/customer      | ✅   | Endpoint protegido (CUSTOMER)    |
| GET    | /users/test/administrator | ✅   | Endpoint protegido (ADMIN)       |

---

## Capturas de tela

As capturas de tela do fluxo completo estão na pasta `/screenshots`:
- `01-Digita_e-mail.png` — Tela de login (input de e-mail)
- `02-Tela_código.png` — Tela de inserção do código OTP
- `03-Cód_e-mail.png` — E-mail com o código chegando na caixa de entrada
- `04-Nome_+_cargo.png` — Tela de cadastro de nome e cargo
- `05-´Perfil.png` — Dashboard com botões e perfil
- `06-Endpoint.png` — Resultado do endpoint protegido
- `07-Ms_user.png` — Banco ms_user
---

## .gitignore

Ver arquivo `.gitignore` na raiz do projeto.

---

## Tag de entrega

```
git tag -a entrega4 -m "Entrega Etapa 4"
git push origin entrega4
```
