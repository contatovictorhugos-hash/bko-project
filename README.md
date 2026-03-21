# Backoffice Project Administrativo

Este e o projeto Backoffice desenvolvido com Spring Boot 3, Java 21, Spring Security 6, PostgreSQL e Thymeleaf + Tailwind CSS. Trata-se de uma aplicacao Server-Side Rendered (SSR) construida sob medida para governanca de perfis, controle de niveis hierarquicos e seguranca corporativa.

---

## Passo a Passo para Subir o Projeto (Do Zero Absoluto)

Se voce chegou agora e nunca rodou um projeto Java ou um Banco de Dados na sua maquina, nao se preocupe. Siga rigorosamente este mini-tutorial desde o inicio para instalar e ver o sistema funcionando.

### Passo 1: Instalacao do Java (JDK 21)
O projeto nativamente requer a versao 21 LTS do Java.
1. Acesse o site oficial da Oracle ou da Adoptium. Recomendamos o Adoptium (Eclipse Temurin) por ser Open-Source: `https://adoptium.net/`
2. Escolha **Java 21** e baixe o instalador adequado do seu sistema operacional (Windows `.msi`, macOS `.pkg` ou Linux).
3. Siga o *Next > Next > Finish* mantendo as caixas marcadas de variaveis de ambiente (Enviroment Variables JAVA_HOME e Path).
4. No terminal digite `java -version` para checar se ele instalou corretamente. Devera aparecer `openjdk version "21"`.

### Passo 2: O Banco de Dados e a Aplicação
Você tem duas opções principais para subir o banco de dados e rodar o projeto. Recomendamos a Opção 1 (via **Docker**) pela praticidade.

**Opção 1: Tudo via Docker (Mais prático)**
Se você quer rodar o banco de dados e a aplicação web através de containers, sem instalar Java e Maven localmente, faça o seguinte:
1. Baixe o **Docker Desktop** no site oficial: `https://www.docker.com/products/docker-desktop/`
2. Instale e garanta que ele esteja rodando (ícone ativo na barra de tarefas).
3. Navegue para a pasta oficial do projeto no seu terminal:
   `cd c:\caminho\para\backoffice_prj`
4. Na raiz da pasta, execute o Docker Compose para subir ambos os serviços:
   `docker-compose up -d --build`
5. O PostgreSQL estará rodando com a senha segura (5432) e o servidor Backoffice subirá na porta 8080.
6. Confira o andamento da aplicação subindo com: `docker-compose logs -f app`

**Opção 2: Híbrido (Docker Banco + Maven Java App)**
Se você é desenvolvedor e vai editar/compilar o código fonte localmente:
1. Certifique-se de que tem o Java instalado (Passo 1).
2. Na raiz da pasta, ligue exclusivamente a peça do Banco de Dados pelo Compose:
   `docker-compose up -d db`
3. Se estiver em Windows, ligue a aplicação usando o Maven Wrapper:
   `.\mvnw.cmd spring-boot:run`
   Se estiver Linux/Mac, acione com: `./mvnw spring-boot:run`
4. O Spring Web começará a rodar e injetar o Tomcat nas portas internas, junto com os Admins oficiais.

*Quer usar Banco de Dados Nativo?*
Caso deteste Docker, baixe o instalador do Postgres (`https://postgresql.org/download/`), crie a role `admin` no banco global local pra liberar a escuta `5432` da mesma forma.

### Passo 3: Acessando o Sistema Oficial
Com os passos estabilizados, o sistema fluirá do JPA:

1. Acesse seu navegador oficial em: **http://localhost:8080**
2. Ele vai exigir o Login (Veja o Painel de Credenciais no Fim deste Documento).

E pra desligar quando fechar tudo?
- Na **Opção 1**: Apenas rode `docker-compose down`.
- Na **Opção 2**: No terminal de execução do app, use `CTRL + C` para matar o servidor Java e então no terminal do Docker, dê um `docker-compose down`.

---

## Tecnologias e Stack

- Backend: Java 21 LTS, Spring Boot 3, Spring Security 6, Spring Data JPA.
- Frontend: Thymeleaf (Template Engine), Tailwind CSS, Vanilla JS.
- Banco de Dados: PostgreSQL.
- Gerenciamento de Pacotes: Maven Wrapper (mvnw).
- Ecossistema: Stateful Architecture gerenciadas nativamente (`JSESSIONID`).

---

## Regras de Negocio e Logica

### 1. The "First Login" Flow (Bloqueio de Setup Inicial)
O ciclo se intercede pela variavel interna `isCompletedProfile = false`.
O usuario loga com a senha entregue pela administracao, mas entra num loop de travamento visual. Nao consegue usar o painel `/users`, ou `/perfil`. Toda requisicao resulta em redirect pra aba `/profile/setup`. Somente completando a string gigante de dados civis (CPF mascardo, Email valido, Salario base monetario real R$) e ativando a Flag true de boolean com Regex de Strong Password que a conta volta livre para o RBAC.

### 2. A Conta "Master Root" (admin)
Existe uma conta superprotegida de bootstrap inicial.
Pessoas com Cargo Admin nao podem alterar a permissao e deletar o user `admin`.
Ele jamais fara setup de profile, forçando-o ser utilitario invisivel com Redirect System do Spring Controller.

---

## Seguranca, Senhas e Acessos

### 1. Insecure Direct Object Reference (IDOR) Shield: UUID
Evitamos IDs longos normais (Id: 1000). Todo ator na base reflete primariamente de base generica `java.util.UUID`.
Invisibilizando tamanho macro da folha de pagamento para forasteiros e rastreio.

### 2. Requerimentos Regex de Senha
`^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$`
Demanda-se obrigatoriamente letras uppercase, baixas, num e special contendo autocomplete form-killer que quebra memorizacoes nativas do Google Manager invadindo edicao.

### 3. API Reset Administrativo (Reset to CPF)
Endpoints limitados e blindados a `@PreAuthorize`. Rota de API POST acatada pela camada de Servico puxa o regex cru `replaceAll("\\D", "")` e tranca o Bcrypt Encoder num Long Integer pro User que perdeu acesso.

---

## Role Based Access Control (RBAC)

- ROLE_USER: Visao minimalista (Users Directory). Cegueira de Documentos Pessoais (RG, CPF) e Salario Ocultado.
- ROLE_ADMIN: Dashboard expansivo. Controle total, demissao (DELETE route), Alteracao de niveis (TOGGLE route), Edicao visual em Real e visualizacao profunda documental.

---

## Credenciais Seedadas

- Entidade Corporate Controller Master:
  - Usuario: admin
  - Senha: admin
  - Cargo: ROLE_ADMIN

- Entidade Base de Equipe em Pendencia First Login:
  - Usuario: user1
  - Senha: password
  - Cargo: ROLE_USER
