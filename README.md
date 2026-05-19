# Gerenciador de Tarefas Avançado (To-Do) - Qualidade de Software

Este é um projeto acadêmico completo desenvolvido para a disciplina de **Qualidade de Software**. O projeto consiste em uma aplicação web robusta para cadastro e gerenciamento de tarefas pessoais (To-Do Avançado), contendo controle de acesso e autenticação de usuários.

O objetivo principal deste projeto é demonstrar o uso de melhores práticas de engenharia de software, segurança de dados e, principalmente, **qualidade e testabilidade com Cobertura de Código Extrema (Zero Mocks)**.

---

## 🛠️ Stack Tecnológica

*   **Linguagem & Framework:** Java 17, Spring Boot 3.2.5
*   **Banco de Dados:** MongoDB (NoSQL) via Spring Data MongoDB
*   **Segurança:** Spring Security (autenticação baseada em sessões com BCrypt)
*   **Template Engine:** Thymeleaf + CSS Vanila moderno
*   **Validação:** Jakarta Bean Validation (ex: `@NotBlank`, `@Size`, `@Email`)
*   **Suíte de Testes:** JUnit 5, Spring Boot Test, MockMvc (E2E/Integração)
*   **Qualidade & Infraestrutura de Testes:** Testcontainers MongoDB (Sem Mocks!), JaCoCo (Cobertura)

---

## 🧪 Estratégia de Qualidade: Zero Mocks e Testcontainers

Uma restrição de engenharia crítica do projeto é que **o uso de mocks (como Mockito) está estritamente proibido**. 

Para atingir a qualidade real da aplicação sem simulações artificiais de banco de dados, todas as suítes de testes interagem com dependências reais em cenários isolados:
1.  **Testcontainers MongoDB:** Durante os testes de integração e de serviço, o JUnit inicializa um container Docker do MongoDB real (`mongo:6.0.8`) usando a biblioteca Testcontainers.
2.  **Padrão Singleton Container:** Para otimizar o tempo da suíte de testes e não instanciar containers a cada classe, criamos a classe abstrata `BaseIntegrationTest`, que centraliza e mantém uma única instância do MongoDB em execução no Docker, limpando as coleções antes de cada cenário para garantir isolamento hermético.
3.  **Ambiente Docker Desktop:** Os testes conectam-se localmente com o daemon do Docker Desktop no Windows via Named Pipes.

---

## 📊 Relatório de Cobertura de Código (JaCoCo)

O projeto conta com **51 testes automatizados** divididos em:
*   **Testes Unitários & Caixa Branca (Services):** Regras de negócio, hash de senha e controle de acesso a tarefas.
*   **Testes Parametrizados (Models):** Validação de inputs inválidos de e-mail, senhas curtas, títulos nulos, etc.
*   **Testes de Integração & Caixa Preta (Controllers):** Simulação de requisições HTTP reais com `MockMvc` contra o banco e segurança ativos.

### Métricas Finais Alcançadas:
*   **Total de Testes:** 51
*   **Falhas/Erros:** 0 (100% de sucesso)
*   **Cobertura Geral de Instruções:** **88,05%**

Abaixo, detalhamento da cobertura JaCoCo por componente principal (gerado em `target/site/jacoco`):

| Componente | Classe | Cobertura de Instruções | Métodos Cobertos |
| :--- | :--- | :--- | :--- |
| **Security** | `SecurityConfig` | **100%** | 6 / 6 |
| **Service** | `UsuarioService` | **100%** | 4 / 4 |
| **Service** | `TarefaService` | **89.7%** | 8 / 10 |
| **Controller** | `AuthController` | **87.9%** | 4 / 4 |
| **Controller** | `TarefaController` | **75%** | 7 / 7 |

---

## 📐 Diagramas de Sequência (Mermaid.js)

### 1. Fluxo de Registro e Login de Usuário
Este diagrama ilustra como os dados de cadastro são validados, as senhas são criptografadas via BCrypt e salvos de forma persistente no MongoDB, seguido pela autenticação segura.

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário
    participant Browser as Navegador (Thymeleaf)
    participant AuthCtrl as AuthController
    participant UserServ as UsuarioService
    participant BCrypt as PasswordEncoder (BCrypt)
    participant Repo as UsuarioRepository
    database DB as MongoDB (Testcontainers)

    Note over User, DB: Fluxo de Registro de Usuário
    User->>Browser: Preenche form de cadastro (Nome, Email, Senha)
    Browser->>AuthCtrl: POST /register (dados de cadastro)
    AuthCtrl->>AuthCtrl: Valida Constraints (Jakarta Validation)
    alt Dados Inválidos
        AuthCtrl-->>Browser: Retorna template 'register' com erros de validação
        Browser-->>User: Exibe erros na tela
    else Dados Válidos
        AuthCtrl->>UserServ: registrar(usuario)
        UserServ->>Repo: existsByEmail(email)
        Repo-->>UserServ: true / false
        alt Email já existe
            UserServ-->>AuthCtrl: Lança IllegalArgumentException
            AuthCtrl-->>Browser: Retorna template 'register' com erro de e-mail duplicado
        else Email único
            UserServ->>BCrypt: encode(senha_original)
            BCrypt-->>UserServ: hash_criptografado
            UserServ->>Repo: save(usuario_com_hash)
            Repo->>DB: Salva documento no MongoDB
            DB-->>Repo: Sucesso
            Repo-->>UserServ: Usuário persistido
            UserServ-->>AuthCtrl: Usuário registrado
            AuthCtrl-->>Browser: Redireciona para /login?success
            Browser-->>User: Exibe tela de login com alerta de sucesso
        end
    end
```

---

### 2. Edição de Tarefa com Validação de Dono (Caixa Branca)
Este diagrama demonstra o fluxo de proteção e isolamento de dados. Antes de retornar qualquer tela de edição, o sistema carrega a tarefa e valida de forma programática se o usuário logado é o real proprietário do registro.

```mermaid
sequenceDiagram
    autonumber
    actor User as Usuário (Autenticado)
    participant Browser as Navegador (Thymeleaf)
    participant SecFilter as Spring Security Filter
    participant TaskCtrl as TarefaController
    participant TaskServ as TarefaService
    participant Repo as TarefaRepository
    database DB as MongoDB (Testcontainers)

    Note over User, DB: Fluxo de Edição de Tarefa com Validação de Dono
    User->>Browser: Clica em "Editar" para Tarefa ID 123
    Browser->>SecFilter: GET /tarefas/editar/123
    SecFilter->>SecFilter: Verifica sessão/autenticação
    alt Sem Autenticação
        SecFilter-->>Browser: Redireciona para /login
    else Autenticado
        SecFilter->>TaskCtrl: exibirFormularioEditar(123, Principal)
        TaskCtrl->>TaskServ: buscarPorId(123, email_autenticado)
        TaskServ->>Repo: findById(123)
        Repo-->>TaskServ: Tarefa (com owner_email)
        TaskServ->>TaskServ: Valida: if (!tarefa.usuario_email.equals(email_autenticado))
        alt Não é o Proprietário (Tentativa de Invasão/Falha)
            TaskServ-->>TaskCtrl: Lança AccessDeniedException
            TaskCtrl-->>Browser: Redireciona para /tarefas?error (Mensagem de Acesso Negado)
            Browser-->>User: Alerta vermelho: "Acesso negado"
        else É o Proprietário (Fluxo de Sucesso)
            TaskServ-->>TaskCtrl: Retorna objeto Tarefa
            TaskCtrl-->>Browser: Renderiza template 'editar-tarefa' (Model)
            Browser-->>User: Exibe formulário preenchido
        end
    end
```

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
*   **Java 17** instalado e na variável `PATH`.
*   **Docker Desktop** em execução (necessário para subir o MongoDB através do Testcontainers durante os testes).

### 1. Compilar e Executar Testes Automatizados (com Cobertura)
Rode o comando a seguir na pasta raiz do projeto. O maven compilará o código, subirá a instância do Mongo no Docker local, executará todos os 51 testes e gerará o relatório JaCoCo:

```bash
# No Windows Powershell
.\mvnw clean verify
```

Após o término, visualize o relatório abrindo o seguinte arquivo no navegador:
`target/site/jacoco/index.html`

### 2. Executar a Aplicação Localmente
Para executar a aplicação e interagir com a interface web no navegador, execute o comando:

```bash
.\mvnw spring-boot:run
```

A aplicação subirá e estará acessível em:
`http://localhost:8080`

> [!NOTE]
> Por padrão, se a aplicação for executada localmente via `spring-boot:run`, ela tentará se conectar a uma instância de MongoDB rodando localmente na porta `27017` ou no endereço configurado em `src/main/resources/application.properties`. Certifique-se de ter um MongoDB ativo para uso em desenvolvimento local ou utilize os testes automatizados para verificação 100% isolada e dinâmica.
