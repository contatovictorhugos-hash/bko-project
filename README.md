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

### Passo 2: O Banco de Dados (PostgreSQL)
Ha dois caminhos para usar nosso banco, recomendamos usar a instalacao via **Docker** pela praticidade:

**Modo Docker:**
1. Baixe o **Docker Desktop** no site oficial: `https://www.docker.com/products/docker-desktop/`
2. Instale e garanta que a lula esteja rodando na barra de icones no canto do Windows/Mac.
3. Navegue para a pasta oficial do projeto Backoffice usando o seu terminal de comando:
   `cd c:\caminho\para\backoffice_prj`
4. Na raiz da pasta, ligue exclusivamente a peca do Banco de Dados pelo Compose:
   `docker-compose up -d db`
5. O PostgreSQL estara blindado e rodando intacto localmente.

**Modo Instalacao Nativa:**
Se nao quiser Docker, precisa do instalador direto.
1. Baixe o instalador no site: `https://postgresql.org/download/`
2. Instale, use a senha `admin` pro usuario `postgres` global da maquina.
3. Abra um pgAdmin logue e certifique-se de que a porta `5432` esta ouvindo.

### Passo 3: Compilando e Rodando a Aplicacao (Backoffice)
Agora que sua maquina tem a Engine do Java e um Host de Banco de Dados.

1. Dentro da pasta principal do sistema pelo seu Terminal:
   `cd c:\caminho\para\backoffice_prj`
2. Se estiver em Windows, acione o gatilho empacotador do Maven (ele vai baixar sozinho a internet inteira do Java na primeira vez, espere alguns minutos):
   `.\mvnw.cmd spring-boot:run`
   Se estiver Linux/Mac, use: `./mvnw spring-boot:run`
3. O Spring levantara o TomCat interno, aplicara o SQL limpo com o Hibernate JPA e inserira os administradores.
4. Acesse seu navegador oficial em: **http://localhost:8080**

E pra desligar quando cansar? No seu proprio terminal de execucao, apenas pressione o atalho local `CTRL + C` para matar o servidor Java, e `docker-compose down` para adormecer o PostgreSQL.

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
