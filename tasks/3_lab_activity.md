# Laboratório Capstone – Persistência de Dados: SharedPreferences, DataStore e Room

## 1. Objetivos

Ao concluir esta atividade, os estudantes deverão ser capazes de:

- Implementar armazenamento local de dados simples utilizando **SharedPreferences**.
- Implementar **Preferences DataStore** para gerenciamento moderno e assíncrono de dados chave-valor.
- Utilizar **Room** para armazenar e gerenciar dados estruturados localmente.
- Implementar operações CRUD (Create, Read, Update e Delete) utilizando Room.
- Aplicar **ViewModel**, Kotlin Coroutines, Flow e funções suspend para gerenciar operações de persistência sem bloquear a *main thread*.
- Integrar os mecanismos de persistência à interface do usuário (UI) do projeto Capstone.
- Garantir a consistência dos dados e a restauração correta do estado da aplicação após seu encerramento e reinicialização.
- Planejar e documentar o desenvolvimento da **Fase 4 do Capstone** utilizando a metodologia SCRUM.

## 2. Descrição da atividade

A atividade consiste em implementar e integrar mecanismos de persistência de dados locais ao projeto Capstone, utilizando SharedPreferences, DataStore e Room. A implementação deverá seguir boas práticas de arquitetura, separação de responsabilidades e programação assíncrona, garantindo que os dados sejam armazenados, recuperados e atualizados corretamente.

### Atividade 1: SharedPreferences

**Objetivo:** Implementar armazenamento local de pequenas quantidades de dados no formato chave-valor, destinado a configurações e preferências simples do usuário.

**Requisitos:**

1. Utilizar SharedPreferences para armazenar e recuperar dados simples, como:
   - Nome de usuário.
   - Preferência de tema (modo claro ou escuro).
   - Estado de switches ou outras configurações da aplicação.
   - Flags ou contadores.
2. Implementar operações de leitura e escrita utilizando métodos getter e setter ou *property delegates* do Kotlin.
3. Garantir que os valores armazenados permaneçam disponíveis após o encerramento e a reabertura da aplicação.

### Atividade 2: DataStore (Preferences DataStore)

**Objetivo:** Implementar DataStore como mecanismo moderno de persistência assíncrona para dados no formato chave-valor.

**Requisitos:**

1. Implementar **Preferences DataStore** para armazenar pelo menos dois valores diferentes, como configurações, contadores ou preferências do usuário.
2. Realizar operações de leitura e escrita de maneira assíncrona utilizando Kotlin Coroutines.
3. Observar alterações nos valores armazenados utilizando **Flow** ou **StateFlow**.
4. Integrar os valores persistidos aos componentes da interface do usuário, como switches, campos de texto e outros elementos visuais.
5. Garantir que as operações não bloqueiem a *main thread*.
6. Verificar se os dados permanecem disponíveis após o encerramento e a reinicialização da aplicação.

### Atividade 3: Base de Dados Room

**Objetivo:** Implementar armazenamento local de dados estruturados utilizando Room, permitindo operações eficientes de consulta e manipulação das informações.

**Requisitos:**

1. Definir pelo menos uma entidade utilizando `@Entity`, representando um modelo de dados relevante para o projeto Capstone (ex.: tarefas, produtos, usuários ou notas).
2. Criar pelo menos uma interface DAO utilizando `@Dao`, contendo métodos para:
   - Inserir registros.
   - Consultar registros.
   - Atualizar registros.
   - Excluir registros.
3. Implementar a classe de banco de dados utilizando `@Database`.
4. Executar operações CRUD completas (Create, Read, Update e Delete).
5. Utilizar funções `suspend` ou **Flow** para acessar o banco de dados de maneira assíncrona.
6. Integrar as operações do banco de dados ao ViewModel.
7. Exibir os dados persistidos na interface utilizando componentes como RecyclerView ou ListView.
8. Garantir a consistência e a recuperação dos dados após reinicializações ou mudanças de configuração da aplicação.

### Atividade 4: Arquitetura, ViewModel e Corrotinas

**Objetivo:** Organizar a implementação dos mecanismos de persistência seguindo boas práticas de arquitetura e separação de responsabilidades.

**Requisitos:**

1. Implementar pelo menos um **ViewModel** para gerenciar os dados e o estado da interface.
2. Realizar a comunicação com DataStore e Room a partir do ViewModel.
3. Utilizar Kotlin Coroutines para executar operações assíncronas em segundo plano.
4. Utilizar Flow ou StateFlow para observar e disponibilizar alterações nos dados.
5. Separar a lógica da interface do usuário da lógica de acesso e manipulação dos dados.
6. Garantir que operações de persistência não bloqueiem a *main thread*.

### Atividade 5: Planejamento SCRUM – Capstone Fase 4

**Objetivo:** Planejar, organizar e documentar as atividades necessárias para implementar a persistência de dados no projeto Capstone.

**Requisitos:**

1. Definir os objetivos do Sprint relacionados à implementação dos mecanismos de persistência.
2. Dividir as atividades necessárias para integração de SharedPreferences, DataStore e Room.
3. Definir responsáveis pelas tarefas, quando o projeto for desenvolvido em grupo.
4. Atualizar o backlog e o cronograma do Capstone, registrando as atividades e seus respectivos estados.
5. Documentar o progresso do desenvolvimento e eventuais dificuldades encontradas.

## 3. Entregáveis

A entrega deverá ser realizada em um único envio, contemplando os requisitos técnicos e documentais desta atividade.

### 3.1. Repositório Git

O repositório do projeto Capstone deverá conter:

- Implementação funcional de SharedPreferences.
- Implementação de Preferences DataStore, com pelo menos dois valores persistidos e integração com Kotlin Coroutines e Flow.
- Banco de dados Room contendo pelo menos uma Entity, um DAO e uma classe Database.
- Implementação funcional das quatro operações CRUD.
- Integração dos mecanismos de persistência com pelo menos um ViewModel.
- Exibição dos dados persistidos na interface do usuário.
- Separação adequada entre a lógica da interface e a lógica de dados.

### 3.2. Relatório técnico em Markdown

Elaborar um relatório com **2 a 3 páginas**, contendo:

1. **Introdução:** breve apresentação dos objetivos da implementação e sua relação com o projeto Capstone.
2. **Implementação:** explicação das soluções adotadas para SharedPreferences, DataStore e Room, incluindo sua integração com ViewModel, Coroutines e Flow.
3. **Decisões arquiteturais:** justificativa da utilização de cada mecanismo de persistência, destacando as diferenças entre SharedPreferences, DataStore e Room e suas respectivas aplicações.
4. **Evidências visuais:** capturas de tela demonstrando:
   - Configurações e preferências persistidas.
   - Funcionamento do DataStore e atualização dos valores na interface.
   - Dados armazenados no Room sendo exibidos em RecyclerView ou ListView.
   - Operações CRUD implementadas.
5. **Problemas encontrados e soluções:** descrição de dificuldades técnicas identificadas durante o desenvolvimento e das soluções aplicadas.
6. **Planejamento SCRUM:** apresentação dos objetivos do Sprint, tarefas executadas, responsáveis (quando aplicável) e atualizações do backlog da Fase 4 do Capstone.

## 4. Critérios de avaliação

| Critério | Muito Bom (A) – 100% | Bom (B–C) – 70% | Precisa Melhorar (D–F) – 40% |
|---|---|---|---|
| **SharedPreferences e DataStore (25%)** | Implementação correta dos dois mecanismos, com persistência dos dados, pelo menos dois valores no DataStore, utilização de Flow e operações assíncronas sem bloquear a main thread. | Implementação funcional, mas com pequenas inconsistências na persistência, utilização limitada de Flow ou problemas pontuais de threading. | Um ou ambos os mecanismos ausentes ou incorretos; dados não persistem ou operações bloqueiam a main thread. |
| **Banco de Dados Room e operações CRUD (35%)** | Implementação correta de Entity, DAO e Database, com todas as operações CRUD funcionais e acesso assíncrono utilizando suspend ou Flow. | Implementação parcial do Room, com algumas operações CRUD incompletas ou inconsistências no acesso assíncrono. | Room ausente, incompleto ou com operações CRUD não funcionais. |
| **Arquitetura, ViewModel e integração com UI (20%)** | Utilização adequada de ViewModel, Coroutines e Flow, com separação entre lógica de interface e dados e exibição correta das informações persistidas. | ViewModel implementado, mas com problemas pontuais na integração, utilização de corrotinas ou separação de responsabilidades. | ViewModel ausente ou mal utilizado, lógica acoplada e integração com a interface ausente ou incorreta. |
| **Documentação e planejamento SCRUM (20%)** | Relatório organizado, com 2 a 3 páginas, capturas de tela, explicações técnicas, problemas e soluções, decisões arquiteturais e planejamento SCRUM atualizado. | Relatório presente, mas com informações incompletas, poucas evidências ou documentação superficial do planejamento. | Relatório ausente, desorganizado ou sem evidências e informações essenciais. |

## 5. Considerações finais

A implementação deverá demonstrar a utilização adequada de diferentes mecanismos de persistência, considerando suas características e finalidades. SharedPreferences será utilizado para armazenamento simples de preferências, DataStore para gerenciamento moderno e assíncrono de dados chave-valor e Room para armazenamento estruturado em banco de dados local.

Toda a implementação deverá estar integrada ao projeto Capstone, respeitando boas práticas de arquitetura, programação assíncrona e separação de responsabilidades. A documentação deverá apresentar evidências funcionais da implementação, justificar as decisões técnicas e registrar o planejamento e o progresso das atividades da Fase 4.