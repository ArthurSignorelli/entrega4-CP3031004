# Email Service — Configuração antes de rodar

## O que você precisa configurar

Antes de iniciar o **email-service**, edite o arquivo:

```
src/main/resources/application.properties
```

### 1. Credenciais do Gmail (SMTP)

Localize as linhas abaixo e substitua pelos seus dados reais:

```properties
spring.mail.username=seuemail@gmail.com
spring.mail.password=SENHA_DE_APLICATIVO_AQUI
```

- **`spring.mail.username`** → substitua por seu endereço Gmail real (ex.: `joaosilva@gmail.com`).
- **`spring.mail.password`** → **não use sua senha normal do Gmail**. Use uma **Senha de Aplicativo** gerada nas configurações da sua conta Google:
  1. Acesse: <https://myaccount.google.com/security>
  2. Em **"Como você faz login no Google"**, clique em **"Verificação em duas etapas"** e ative-a (se ainda não estiver ativa).
  3. Volte para a página de segurança e clique em **"Senhas de app"**.
  4. Selecione o app **"Mail"** e o dispositivo **"Outro (nome personalizado)"** → gere a senha.
  5. Cole a senha gerada (16 caracteres, sem espaços) no campo `spring.mail.password`.

### 2. RabbitMQ — NÃO alterar

As credenciais do RabbitMQ já estão configuradas e são **as mesmas do user-service da Etapa 2**. Não é necessário alterar:

```properties
spring.rabbitmq.addresses=amqps://sdvkwecy:qoxh4cLBdZWgBBVaUSB4sWZo9AQLt6dW@jackal.rmq.cloudamqp.com/sdvkwecy
broker.queue.email.name=default.email
```

### 3. Banco de dados H2 — NÃO alterar

O serviço usa H2 em memória, sem configuração adicional. O console H2 fica disponível em:

```
http://localhost:8082/h2-console
```

JDBC URL: `jdbc:h2:mem:ms_email` | Usuário: `sa` | Senha: (vazia)

---

## Como rodar

```bash
# Na pasta raiz do email-service (onde está o pom.xml):
./mvnw spring-boot:run
# ou
mvn spring-boot:run
```

O serviço sobe na porta **8082** e começa a consumir a fila `default.email` automaticamente.

---

## Fluxo de funcionamento

1. O **user-service** (Etapa 2) publica na fila `default.email` um objeto `EmailDto` com os campos: `userId`, `emailTo`, `subject`, `text`.
2. O **email-service** consome a mensagem via `@RabbitListener`.
3. O `EmailService` tenta enviar o email via SMTP Gmail.
   - Sucesso → persiste o registro com `statusEmail = SENT`.
   - Falha → persiste com `statusEmail = ERROR` e imprime o erro no console.
4. O registro fica salvo no banco H2 e pode ser consultado via H2 Console.
