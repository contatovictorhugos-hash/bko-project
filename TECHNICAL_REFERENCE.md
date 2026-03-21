# ⚙️ Referência Técnica (Technical Reference)

Este documento destina-se a desenvolvedores e mantenedores do projeto **Backoffice** para compreender a arquitetura interna global e a responsabilidade de cada classe no ecossistema Spring Boot MVC.

## 🎯 Arquitetura: Domain-Driven Design (simplificado)
O projeto adota uma separação clássica de camadas `Layered Architecture`: **Controller -> Service -> Repository -> Domain**.

---

### 1. Camada de Domínio (`com.backoffice.core.domain`)

#### `User.java`
- **O que faz:** É a Entidade JPA principal (`@Entity`) conectada com o Banco de Dados, que reflete diretamente a tabela relacional `users`.
- **Principais Funções/Campos:**
  - `id`: O Identificador Único Universal Seguro (UUID). Previne enumeração/vazamentos.
  - `username`, `password`: Dicionário forte de credenciais de acesso para o Spring Security.
  - `role`: Um Enum de Controle (`RoleType`) que dita as hierarquias fixas (`ROLE_ADMIN`, `ROLE_USER`).
  - *Dados Cadastrais Personificados*: `name`, `cpf`, `rg`, `phone`, `position`, `salary`.
  - `isCompletedProfile`: *Flag boolean* (Verdadeiro ou Falso) vital para o clico de vida do aplicativo. É o eixo de controle principal que designa se um funcionário acabou de ser criado e deve ser blindado até terminar seu First Login Setup.

#### `RoleType.java`
- **O que faz:** Enumera os níveis de privilégio absolutos para o framework de RBAC corporativo (Role-Based Access Control) que blinda os controllers Spring.

---

### 2. Camada de Repositório (`com.backoffice.core.repository`)

#### `UserRepository.java`
- **O que faz:** A interface mestra que herda do `JpaRepository<User, UUID>`. Ela mascara a difícil e chata criação de sentenças nativas em SQL e se comunica de fato performando os Inserts/Updates com o PostgreSQL instanciado no seu Docker utilizando o *Hibernate ORM* no fundo.
- **Funções Especiais:** 
  - `Optional<User> findByUsername(String username)`: Dispara uma instrução `SELECT * FROM users WHERE username = ?` otimizada. É essa a linha de código engatada ao Spring Security Configuration para carregar quem está logado em Session da memória.

---

### 3. Camada de Serviço (`com.backoffice.core.service`)

A Camada de Serviço age como o *"cérebro"* das regras pesadas da plataforma. Controladores web de frontend **nunca podem** e nem jamais irão se entrometer em Repositórios e nem devem executar *hashes* (estas manipulações rodam num invólucro protegido interno nesta Camada Service isolada).

#### `UserService.java`
- **O que faz:** Centraliza os processos complexos de CRUD (Create, Read, Update, Delete) dos colaboradores da equipe. Suas funções são abraçadas pela anotação transacional (`@Transactional`), significando que se um script dar pau na mesma trilogia de processos as alterações explodem na Java Virtual Machine (JVM) rodando *Rollback* impedindo metadados pela metade sujarem seu Schema limpo.
- **Principais Funções Mapeadas:**
  - `findAllUsers()`: Ação com retorno de Paginação embutida (`Pageable`). O algoritmo puxa em limitados blocos, por isso a tabela web da GUI não entra em colapso com tela de carregamento se o DB possuir 1 milhão de colabroradores corporativos.
  - `createUser(username, purePassword, role)`: Orquestra o algoritmo encrypter `BCrypt` para fazer Hash imediato em *Runtime* da `purePassword` (senha em texto cru que chego do Front) antes de realizar a operação de banco com persistência `save()`.
  - `toggleUserRole(id)`: Alterna as patentes enum. Tira um user, promove admin na memória e vice versa. Conta com o bloqueio interno: levanta uma Hard Expection se o alvo do toggle possuir username nomeado `'admin'` (O master root do sistema).
  - `resetPasswordToCpf(id)`: Varre dinamicamente a string completa de um funcionário procurando e aniquilando com uma expressão regex (`replaceAll("\\D", "")`) todos as formatações textuais (vírgulas, pontinhos). O CPF virgem e matemático puro desce criptografado por BCrypt como nova credencial no BD.

#### `UserDetailsServiceImpl.java`
- **O que faz:** Cão de Guarda do Spring Core. Exige um implements da classe de origem `UserDetailsService` do Security 6.
- **Função Mecânica:** A requisição HTTP bate, esse proxy localiza a Session ou Autenticação pelo Reporitório e envelopa na `UserDetailsImpl` que ensina o container de boot a amarrar as regras de quem é quem pelo ContextHolder.

---

### 4. Camada de Controladores (`com.backoffice.core.controller`)

A camada Controller recebe puramente as rotas das requisições web (`@GetMapping`, `@PostMapping`), lida com o repasse da validação de formulários (`@Valid`) mandando pro *Service*, e por fim atira os dados enriquecidos aos *Templates HTML do Front (Thymeleaf)*.

#### `UserController.java`
- **O que faz:** O roteador "Master" de manipulação da página `users-list.html` onde os administradores governam os colaboradores.
- **Rotas Mapeadas:**
  - `GET /users`: Recupera e instancía a página, repassando o array da tabela. Existe um `If` interceptador no top-level caso quem tentou acessar tenha sua key `isCompletedProfile == false`, forçando um Redirect automático.
  - `POST /users/create`, `/users/delete/{id}`, `/users/role/{id}`, `/users/reset-password/{id}`: Todos gatilhos da Web conectados diretamente em métodos de injeção da `UserService.java`. 

#### `ProfileController.java`
- **O que faz:** Modulador focado exclusivamente nas ações pessoais que um indivíduo comum logado tem acesso na aba `My Profile`.
- **Rotas Mapeadas:**
  - `GET & POST /profile/setup`: Portal da finalização corporativa do primeiro logo. Recebe os dados de um container *UserUpdateDTO* validado. Bloqueia severamente senhas cruas nulas forçando com `rejectValue` via Back-End para repor em front.
  - `GET & POST /profile/edit`: A edição corriqueira. Esta controller invoca o hard-block do *First Player*. Todos os logins usando `user.getUsername().equals("admin")` levam Retorno Force Redirect (`redirect:/users`) preservando o Administrador Fantasma da aplicação à mercê da GUI.

#### `LoginController.java`
- **O que faz:** Apenas retorna os views do `login.html` suplantando as telas cruas cinzas da dependência da Framework.

---

### 5. Camada Customizada de Transporte (DTO - Data Transfer Object)

#### `UserProfileUpdateDto.java`
- **O que faz:** Classe blindadora (Muro Transacional). Um front-end HTML ou Framework não transaciona ou converte JSONs direto em objetos puros Java Entity (`User.java`) atrelados a tabelas. O DTO filtra excessos do Form e só repassa pra base local objetos confirmados. 
- **Verificadores Pesados Mapeados:** Embutidos no pack de import `jakarta.validation.constraints`. Todas obrigações complexas que barram no servidor moram no Back-End. Limitantes em `@Size`, regras puras monetárias em `@Pattern` impedindo formatação flutuante ou sql injection e validação extrema corporativa Regex forçando a Senha Personalizada Dinâmica (NewPassword) no formulário a receber letras altas, baixas e número na ponta do cadastro.

---

### 6. Camada de Segurança e Kernel (`com.backoffice.core.security`)

#### `SecurityConfig.java`
- **O que faz:** O coração inquebrável da fortaleza Spring 6 e blindagem nativa Web Security.
- **Topologias Arquiteturais e Configs Analisadas:**
  - `csrf().disable()`: Cross-Site Request Forgery fica contido no dev enviroments localmente. Impensável em Prod, ideal pra manuseio fluído interno aqui.
  - O sistema `.requestMatchers("/**/*.js", "/css/**", "/favicon.ico")` comanda permissões liberais para o browser baixar ícones estáticos ou design livre de JWT Headers.
  - `.requestMatchers("/users/**").hasAuthority("ROLE_ADMIN")` bloca implacável requisições Get ou Post invisíveis pra quem logou com patente baixa limitando navegação global. 
  - Trabalha todo o arranjo lógico do Stateful Model utilizando requisições de Front nativas de login/logout baseados em Cookie `JSESSIONID` destruindo necessidade de Client-Side local-storage JWT pra este App.

#### `UserDetailsImpl.java`
- **O que faz:** Um intermediário que a Frame trabalha em segundo plano. Não dá de dar parse do seu `User` no core Spring. Ele serve para puxarmos as chaves `getGrantedAuthorities()` devolvendo o Cargo formatado dentro de um objeto transacionável assinado (`SimpleGrantedAuthority`) que ensina o container a barrar ou conceder recursos nos Thymeleafs pelo `hasAuthority` local dos HTMLs.
