# Matriz de Rastreabilidade de Requisitos (RTM)

Este documento mapeia os requisitos do **Gerenciador de Tarefas Avançado (To-Do)** para as respectivas classes de implementação do backend e para as suítes de testes automatizados executadas sob a estratégia de **Zero Mocks**.

---

## 1. Mapeamento de Requisitos

| ID do Requisito | Nome do Requisito | Descrição | Componentes de Produção | Suítes de Teste Automatizados |
| :--- | :--- | :--- | :--- | :--- |
| **REQ-001** | Autenticação e Registro | Cadastro seguro de usuários com senhas criptografadas (BCrypt), autenticação baseada em sessão de segurança e fluxo de login/logout. | - [SecurityConfig.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/security/SecurityConfig.java)<br>- [Usuario.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/model/Usuario.java)<br>- [UsuarioService.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/service/UsuarioService.java)<br>- [AuthController.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/controller/AuthController.java) | - [UsuarioServiceTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/service/UsuarioServiceTest.java)<br>- [AuthControllerIntegrationTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/controller/AuthControllerIntegrationTest.java) |
| **REQ-002** | Validação de Dados (Inputs) | Garantia de integridade física dos dados através de validação estrita no Modelo (Jakarta Validation): senhas, e-mails, comprimentos de títulos e descrições. | - [Usuario.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/model/Usuario.java)<br>- [Tarefa.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/model/Tarefa.java) | - [UsuarioValidationTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/model/UsuarioValidationTest.java)<br>- [TarefaValidationTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/model/TarefaValidationTest.java) |
| **REQ-003** | CRUD de Tarefas | Cadastro, visualização, listagem, atualização e exclusão de tarefas no banco de dados MongoDB real. | - [Tarefa.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/model/Tarefa.java)<br>- [TarefaService.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/service/TarefaService.java)<br>- [TarefaController.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/controller/TarefaController.java)<br>- [TarefaRepository.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/repository/TarefaRepository.java) | - [TarefaServiceTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/service/TarefaServiceTest.java)<br>- [TarefaControllerIntegrationTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/controller/TarefaControllerIntegrationTest.java) |
| **REQ-004** | Filtros Avançados | Exibição de tarefas do usuário com filtragem opcional baseada nos enums de Status (A_FAZER, EM_ANDAMENTO, CONCLUIDA) e Prioridade (BAIXA, MEDIA, ALTA). | - [TarefaService.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/service/TarefaService.java)<br>- [TarefaController.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/controller/TarefaController.java) | - [TarefaServiceTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/service/TarefaServiceTest.java) |
| **REQ-005** | Segurança de Acesso (Isolamento) | Validação rigorosa garantindo que um usuário autenticado não consiga ver, editar ou remover tarefas de outro usuário (Erro 403 / AccessDeniedException). | - [TarefaService.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/main/java/com/pedro/todo/service/TarefaService.java) (verificações de ownership) | - [TarefaServiceTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/service/TarefaServiceTest.java) (Caixa Branca)<br>- [TarefaControllerIntegrationTest.java](file:///c:/Users/Pedro%20Moreira/Downloads/library-manager/library-manager/src/test/java/com/pedro/todo/controller/TarefaControllerIntegrationTest.java) (Caixa Preta) |

---

## 2. Detalhes dos Casos de Teste Mapeados

### REQ-001 (Autenticação e Registro)
*   `UsuarioServiceTest.registrar_DeveSalvarUsuarioComSenhaCriptografadaERoleUser`: Garante que as senhas são persistidas com codificação BCrypt antes de salvar no MongoDB.
*   `UsuarioServiceTest.loadUserByUsername_DeveRetornarUserDetailsCorreto`: Verifica o carregamento do usuário para a autenticação pelo Spring Security.
*   `AuthControllerIntegrationTest.exibirFormularioLogin_DeveRetornar200ETemplateLogin`: Garante que o endpoint `/login` renderiza o formulário.
*   `AuthControllerIntegrationTest.registrarUsuario_ComDadosValidos_DeveSalvarNoBancoERedirecionar`: Garante que o envio do formulário de cadastro persiste o usuário e redireciona ao login com sucesso.

### REQ-002 (Validação de Dados)
*   `UsuarioValidationTest.validarNomeUsuario_Parametrizado`: Testa nomes válidos, nulos e curtos (< 3 caracteres).
*   `UsuarioValidationTest.validarEmailUsuario_Parametrizado`: Testa formatos válidos e inválidos de e-mail.
*   `UsuarioValidationTest.validarSenhaUsuario_Parametrizado`: Testa restrição de tamanho mínimo de 6 caracteres na senha.
*   `TarefaValidationTest.validarTituloTarefa_Parametrizado`: Testa títulos em branco, curtos (< 4 caracteres) e muito longos (> 100 caracteres).
*   `UsuarioServiceTest.registrar_DeveLancarExcecaoQuandoEmailJaExiste`: Testa se o serviço impede o registro de e-mails duplicados lançando a exceção apropriada.
*   `AuthControllerIntegrationTest.registrarUsuario_ComDadosInvalidos_DeveRetornarFormComErros`: Testa se erros de input retornam o usuário ao formulário com mensagens de validação.

### REQ-003 (CRUD de Tarefas)
*   `TarefaServiceTest.salvar_DeveAssociarTarefaAoUsuarioCorreto`: Garante a amarração relacional entre a tarefa e o usuário autenticado.
*   `TarefaServiceTest.buscarPorId_DeveRetornarTarefaQuandoForDono`: Garante a leitura de tarefas do próprio usuário.
*   `TarefaServiceTest.deletar_DeveRemoverTarefaQuandoForDono`: Garante a exclusão física do MongoDB.
*   `TarefaControllerIntegrationTest.listarTarefas_ComAutenticacao_DeveRetornarTarefasApenasDoUsuario`: Garante que a listagem de tarefas no frontend exibe apenas os registros do usuário autenticado.
*   `TarefaControllerIntegrationTest.criarTarefa_ComDadosValidos_DeveSalvarERedirecionar`: Garante criação e redirecionamento via requisições REST/HTML.

### REQ-004 (Filtros Avançados)
*   `TarefaServiceTest.listarPorStatus_DeveFiltrarCorretamente`: Filtra no banco real os registros que batem com os enums `A_FAZER`, `EM_ANDAMENTO`, `CONCLUIDA`.
*   `TarefaServiceTest.listarPorPrioridade_DeveFiltrarCorretamente`: Filtra os registros que correspondem a `BAIXA`, `MEDIA`, `ALTA`.

### REQ-005 (Segurança de Acesso - Isolamento)
*   `TarefaServiceTest.buscarPorId_DeveLancarExcecaoQuandoNaoForDono`: Teste de caixa branca garantindo a rejeição e lançamento de exceção se o usuário tentar ler uma tarefa que não lhe pertence.
*   `TarefaServiceTest.deletar_DeveLancarExcecaoQuandoNaoForDono`: Impede a remoção de tarefas alheias via injeção direta de ID no serviço.
*   `TarefaServiceTest.alterarStatus_DeveLancarExcecaoQuandoNaoForDono`: Impede a transição de estados de tarefas de terceiros.
*   `TarefaControllerIntegrationTest.exibirFormularioEditarTarefa_QuandoNaoDono_DeveRedirecionarComErro`: Teste de caixa preta simulando requisição HTTP GET para edição de tarefa de outro usuário, validando o redirecionamento seguro com mensagem de erro.
