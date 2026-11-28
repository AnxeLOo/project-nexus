# Relatório Técnico — Persistência de Dados Locais (Capstone Fase 4)

> **Projeto:** Nexus — Hub de Integração Nativa Android ↔ macOS  
> **Autor / Responsável:** Ângelo Barbosa (`@AnxeLOo`)  
> **Plataforma:** Android (Kotlin `2.0.21` • Jetpack Compose • Material Design 3 • Clean Architecture + MVVM)  
> **Escopo:** SharedPreferences, Preferences DataStore, Room Persistence Library, ViewModel, Coroutines, Flow e Planejamento SCRUM (Fase 4)

---

## 1. Introdução

O **Nexus** é uma plataforma nativa de integração local entre smartphones Android e computadores macOS, projetada para operar 100% em rede local (Wi-Fi LAN, Wi-Fi Direct ou USB) sem dependência de servidores em nuvem. Nas entregas anteriores, o aplicativo Android estabeleceu a fundação arquitetural multimódulo em **Clean Architecture + MVVM** com suporte a Material Design 3, porém mantinha seu estado apenas em memória (`DefaultNexusOverviewRepository`).

Nesta etapa (Fase 4 do Capstone), o objetivo foi implementar e integrar três mecanismos complementares de **persistência de dados local** ao aplicativo Android:
- **SharedPreferences** (via *Kotlin property delegates*) para preferências simples de perfil, tema, flags de interface e contador de inicializações;
- **Preferences DataStore** para configurações operacionais reativas e assíncronas com Kotlin Coroutines e `Flow`;
- **Room Persistence Library** para armazenamento relacional estruturado de dispositivos Mac pareados (`PairedDevice`) com operações **CRUD completas** (*Create, Read, Update, Delete*).

Toda a implementação preservou o isolamento absoluto da camada de domínio (`:core:model` e `:core:domain` em Kotlin/JVM puro), garantindo execução não bloqueante fora da *main thread* e restauração fiel do estado após encerramento e reinicialização do aplicativo.

---

## 2. Implementação Técnica

### 2.1. SharedPreferences com Property Delegates (`:core:database`)

Para armazenar dados chave-valor leves vinculados ao perfil local do usuário, foram criados *property delegates* tipados (`ReadWriteProperty`) em `com.nexus.core.database.preferences.SharedPreferenceDelegates`: `stringPreference`, `intPreference`, `booleanPreference` e `enumPreference`. A escrita utiliza `SharedPreferences.Editor.apply()` para gravação assíncrona em disco.

A classe `NexusSharedPreferences` encapsula o arquivo `nexus_user_profile_prefs` e persiste quatro valores:
1. **`userName` (`String`)**: nome de exibição exibido no cabeçalho do Dashboard e editável em Ajustes;
2. **`themePreference` (`ThemePreference`)**: seleção de tema (`SYSTEM`, `LIGHT`, `DARK`) aplicada globalmente no `NexusTheme`;
3. **`showArchitectureTips` (`Boolean`)**: flag de switch que controla a exibição do rodapé arquitetural no Dashboard;
4. **`appLaunchCount` (`Int`)**: contador de inicializações incrementado uma vez por sessão no `init` do `MainViewModel`.

Para evitar leituras síncronas na *main thread* e permitir atualização reativa imediata entre telas, `NexusSharedPreferences.observeProfile()` utiliza `callbackFlow` acoplado a `OnSharedPreferenceChangeListener`, enquanto `SharedPrefsUserProfileRepository` despacha todas as leituras e escritas em `@Dispatcher(NexusDispatchers.IO)` (`flowOn(ioDispatcher)` e `withContext(ioDispatcher)`).

### 2.2. Preferences DataStore com Coroutines e Flow (`:core:database`)

Para configurações operacionais que exigem segurança transacional, consistência assíncrona e fluxo reativo nativo, foi configurado o `PreferenceDataStoreFactory` (`nexus_app_preferences.preferences_pb`) com chaves tipadas em `NexusDataStoreKeys` e implementado o repositório `DataStoreAppPreferencesRepository`.

Foram persistidos **quatro valores distintos** (superando o mínimo de dois valores exigido):
1. **`preferredTransport` (`TransportType`)**: modo de transporte preferencial (`USB`, `WIFI`, `WIFI_DIRECT`);
2. **`autoReconnect` (`Boolean`)**: switch que ativa/desativa a reconexão automática com *exponential backoff*;
3. **`clipboardSyncEnabled` (`Boolean`)**: switch de consentimento explícito para sincronização de área de transferência;
4. **`preferredStreamResolution` (`StreamResolution`)**: perfil padrão de streaming (`720p HD`, `1080p FHD`, `4K Ultra HD`).

A leitura observa `dataStore.data` com recuperação resiliente de `IOException` (`emit(emptyPreferences())`), transformação para o modelo imutável `AppPreferences` e `distinctUntilChanged().flowOn(ioDispatcher)`. As gravações executam em `withContext(ioDispatcher) { dataStore.edit { ... } }`, sem jamais bloquear a *main thread*.

### 2.3. Banco de Dados Room e Operações CRUD (`:core:database`)

A camada estruturada foi implementada em `com.nexus.core.database.room` utilizando **Room `2.6.1`** com processamento de anotações via **KSP**:

- **Entity (`PairedDeviceEntity`)**: mapeia a tabela `paired_devices` com chave primária `id` e colunas `name`, `platform`, `host_address`, `preferred_transport`, `public_key_fingerprint`, `is_trusted`, `last_seen_at_epoch_ms` e `created_at_epoch_ms`. Funções de extensão (`toDomain()` e `toEntity()`) convertem a entidade para o modelo puro `PairedDevice` de `:core:model`.
- **DAO (`PairedDeviceDao`)**: expõe operações CRUD completas com acesso assíncrono via `Flow` e funções `suspend`:
  - **Create:** `@Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(entity: PairedDeviceEntity)`
  - **Read:** `@Query("SELECT * FROM paired_devices ORDER BY is_trusted DESC, last_seen_at_epoch_ms DESC") fun observeAll(): Flow<List<PairedDeviceEntity>>`, `getById(deviceId)` e `count()`
  - **Update:** `@Update suspend fun update(entity: PairedDeviceEntity)` e `@Query("UPDATE paired_devices SET is_trusted = :isTrusted WHERE id = :deviceId") suspend fun updateTrustStatus(...)`
  - **Delete:** `@Query("DELETE FROM paired_devices WHERE id = :deviceId") suspend fun deleteById(deviceId: String)`
- **Database (`NexusDatabase`)**: classe abstrata anotada com `@Database(entities = [PairedDeviceEntity::class], version = 1, exportSchema = false)`, provida como `@Singleton` via Dagger Hilt (`DatabaseProvidersModule`).

### 2.4. Arquitetura MVVM, ViewModels, Coroutines e Testes

Seguindo a **Clean Architecture** (ADR-002), a camada de apresentação não conhece Room, DataStore nem SharedPreferences. Os contratos `UserProfilePreferencesRepository`, `AppPreferencesRepository` e `PairedDeviceRepository`, assim como seus casos de uso (`SavePairedDeviceUseCase`, `DeletePairedDeviceUseCase`, `ToggleDeviceTrustUseCase`, `UpdateUserNameUseCase`, `UpdateStreamResolutionUseCase`, etc.), residem em `:core:domain` (Kotlin/JVM puro).

Na camada Data, `PersistentNexusOverviewRepository` combina os fluxos dos três repositórios via `Flow.combine`, substituindo o antigo repositório em memória. Assim:
- **`MainViewModel`**: observa o tema persistido no SharedPreferences e registra o incremento de inicialização via `RecordAppLaunchUseCase`.
- **`DashboardViewModel`**: expõe saudação personalizada, contador de aberturas, contagem reativa de dispositivos no Room e alternância rápida de tema/transporte.
- **`DevicesViewModel` (`:feature:devices`)**: orquestra o CRUD completo de `PairedDevice` (busca, filtro por confiáveis, criação, edição, revogação de confiança, exclusão com confirmação e carga rápida de exemplos), renderizando a lista reativa em `LazyColumn`.
- **`SettingsViewModel` (`:feature:settings`)**: combina os fluxos de SharedPreferences e Preferences DataStore em um único `StateFlow<SettingsUiState>` com rascunho editável para o nome do usuário.

A suíte automatizada (`./gradlew test`) cobre testes unitários JVM puros no domínio (`PersistenceUseCasesTest`), testes de persistência real em `:core:database` com **Robolectric** e banco **Room in-memory** (`SharedPrefsUserProfileRepositoryTest`, `DataStoreAppPreferencesRepositoryTest`, `RoomPairedDeviceRepositoryTest`) e testes de ViewModels com `kotlinx-coroutines-test` (`DashboardViewModelTest`, `DevicesViewModelTest`, `SettingsViewModelTest`).

---

## 3. Decisões Arquiteturais

### 3.1. Comparativo e Escolha de Cada Mecanismo de Persistência

| Critério | SharedPreferences | Preferences DataStore | Room (SQLite) |
|---|---|---|---|
| **Modelo de dados** | Chave-valor simples (XML) | Chave-valor tipado (Protocol Buffers) | Relacional estruturado (tabelas, índices, SQL) |
| **API Assíncrona** | Síncrona na leitura; `apply()` assíncrono na escrita (encapsulada em `Dispatchers.IO`) | Nativa com **Coroutines + `Flow`** | Nativa com **`suspend` + `Flow`** |
| **Consistência / Erros** | Sem garantia transacional forte nem sinalização de `IOException` | Transacional (`edit {}`) com tratamento de `IOException` | ACID completo com verificação SQL em tempo de compilação |
| **Aplicação no Nexus** | Nome de exibição, preferência de tema, flag de dicas e contador de aberturas | Transporte preferencial, reconexão automática, consentimento de clipboard e resolução padrão | Catálogo de dispositivos pareados (`PairedDevice`) sujeito a busca, filtro, ordenação e CRUD |

Conforme atualizado na [ADR-006](../decisions/ADR-006-room-para-dados-locais.md), optou-se por **não** armazenar configurações simples em uma tabela relacional de linha única no Room, reservando o SQLite para coleções estruturadas (`PairedDevice` e futuras tabelas de histórico/perfis), enquanto `Preferences DataStore` assume configurações operacionais reativas e `SharedPreferences` cobre metadados leves de perfil/interface com *property delegates*. Chaves privadas criptográficas continuam proibidas no banco (reservadas ao Android Keystore) e conteúdos do Clipboard jamais são persistidos.

### 3.2. Uso de `LazyColumn` (Jetpack Compose) vs. `RecyclerView`

Embora o roteiro cite componentes *como* `RecyclerView` ou `ListView`, todo o aplicativo Nexus Android é construído em **Jetpack Compose + Material Design 3** (definido desde a Fase 1). Por isso, a listagem de registros do Room em `:feature:devices` foi implementada com **`LazyColumn`** (com chave estável `key = { it.id }`), que é o equivalente idiomático moderno do `RecyclerView` no Compose, oferecendo virtualização/reciclagem eficiente de itens sem introduzir interoperabilidade artificial com XML/Views.

---

## 4. Evidências Visuais

As capturas abaixo foram obtidas diretamente no emulador **`Pixel_8_API_35`** executando o artefato `app-debug.apk` (`v0.2.0-persistence`):

| 1. Estado Inicial (`Início`) | 2. SharedPreferences (`Ajustes`) | 3. Preferences DataStore (`Ajustes`) |
|---|---|---|
| ![Dashboard Inicial](assets/01-dashboard-initial.png) | ![SharedPreferences](assets/02-settings-sharedprefs.png) | ![Preferences DataStore](assets/03-settings-datastore.png) |
| *Tema Sistema, `0 dispositivos no Room`, `1 aberturas registradas`, transporte `Wi-Fi 5G`.* | *Nome alterado para `Angelo Barbosa` (salvo via delegate), tema `Escuro` aplicado instantaneamente e contador `1x`.* | *Transporte `USB`, `Reconexão automática` e `Clipboard` ativos, resolução `4K Ultra HD` atualizada via Flow.* |

| 4. Diálogo CRUD Room (Criar/Editar) | 5. Lista Room em `LazyColumn` | 6. Restauração após `force-stop` + Reinício |
|---|---|---|
| ![CRUD Room Dialog](assets/04-devices-room-crud-dialog.png) | ![Lista Room](assets/05-devices-room-list.png) | ![Persistência pós-reinício](assets/06-persistence-after-restart.png) |
| *Diálogo Material 3 validando nome, endereço, plataforma, transporte e confiança para Create/Update no Room.* | *3 dispositivos Mac persistidos no Room SQLite exibidos com busca, filtro, edição, revogação e exclusão.* | *Após encerramento forçado (`am force-stop`) e reabertura: `OLÁ, ANGELO BARBOSA`, tema `Escuro`, transporte `USB`, `3 dispositivos no Room` e `2 aberturas registradas`.* |

---

## 5. Problemas Encontrados e Soluções

1. **Conflito de binding Hilt para `NexusOverviewRepository`:** anteriormente, `:core:network` provia uma implementação em memória (`DefaultNexusOverviewRepository`). Ao introduzir `PersistentNexusOverviewRepository` em `:core:database`, o grafo Hilt acusaria binding duplicado. **Solução:** centralizou-se o `@Binds` definitivo em `DatabaseBindingsModule` (`:core:database`), mantendo `NetworkDataModule` reservado para os futuros adaptadores mDNS/TLS.
2. **Reatividade e threading no `SharedPreferences`:** a API tradicional de `SharedPreferences` não expõe `Flow` nativamente e pode ler disco na *main thread* na primeira abertura. **Solução:** encapsulou-se `OnSharedPreferenceChangeListener` em `callbackFlow` com `distinctUntilChanged().flowOn(ioDispatcher)` e escritas sob `withContext(ioDispatcher)`.
3. **Duplicação do contador de inicializações em rotação de tela:** incrementar `appLaunchCount` diretamente em `Activity.onCreate()` contaria mudanças de configuração como novas aberturas. **Solução:** o disparo de `RecordAppLaunchUseCase` foi movido para o bloco `init` do `MainViewModel`, garantindo exatamente um incremento por sessão/abertura real do app.
4. **Execução de testes de Room e SharedPreferences sem emulador no CI:** testes instrumentados encarecem o ciclo de validação local. **Solução:** adotou-se **Robolectric** com `Room.inMemoryDatabaseBuilder` em `:core:database:testDebugUnitTest` e `TemporaryFolder` para `PreferenceDataStoreFactory`, permitindo validar os três mecanismos rapidamente via `./gradlew test`.

---

## 6. Planejamento SCRUM — Capstone Fase 4

### 6.1. Objetivo do Sprint (Sprint 4 — Persistência Local Android)

> *"Substituir o estado volátil em memória do Nexus Android por uma arquitetura de persistência local completa (SharedPreferences, Preferences DataStore e Room com CRUD), mantendo 100% de aderência à Clean Architecture + MVVM, testes automatizados e evidências funcionais pós-reinicialização."*

### 6.2. Decomposição do Backlog e Atualização do Board (`Nexus — Product Backlog`)

Ao cruzar os requisitos da Fase 4 com o board do GitHub Projects, constatou-se que `#1` e `#2` estavam concluídas (*Done*), `#3` (macOS) e `#4` (Protocolo) estavam em *Ready*, e a issue `#6` englobava um escopo mais amplo (pareamento QR/código + Keystore + macOS + Room). Para manter rastreabilidade granular no SCRUM, foram criadas 4 novas tasks vinculadas ao Sprint e registrado comentário de progresso parcial na `#6`:

| Issue | Tarefa no Board (Sprint 4) | Mecanismo / Camada | Prioridade | Responsável | Estado Atual |
|---|---|---|---|---|---|
| **#19** | `[Android] Persistência de preferências locais com SharedPreferences e Preferences DataStore` | `:core:database` (Prefs + DataStore) | `P1 - Alta` | `@AnxeLOo` | `In Review / Validation` |
| **#20** | `[Android] Persistência estruturada com Room e operações CRUD para PairedDevice` | `:core:model`, `:core:domain`, `:core:database` | `P0 - Crítica` | `@AnxeLOo` | `In Review / Validation` |
| **#21** | `[Android] Integração MVVM (ViewModels, Coroutines e Flow) nas telas Dashboard, Dispositivos e Ajustes` | `:feature:devices`, `:feature:settings`, `:feature:dashboard`, `:app` | `P1 - Alta` | `@AnxeLOo` | `In Review / Validation` |
| **#22** | `[Docs] Relatório técnico de persistência de dados e planejamento SCRUM (Capstone Fase 4)` | `docs/reports/`, `ADR-006` | `P1 - Alta` | `@AnxeLOo` | `In Review / Validation` |
| **#6** | `[Device Hub] Pareamento autenticado, chaves de confiança (Keystore) e persistência Room` | Fundação Room entregue; Keystore/QR/macOS pendentes | `P0 - Crítica` | `@AnxeLOo` | `Backlog` *(atualizada com comentário)* |

### 6.3. Cronograma, Progresso e Próximos Passos

- **Concluído neste Sprint:** modelagem de domínio pura, implementação das três camadas de persistência local, integração completa nas abas `Início`, `Dispositivos` e `Ajustes`, cobertura de testes unitários (`BUILD SUCCESSFUL`), validação em emulador com `force-stop` e entrega deste relatório.
- **Próximas entregas do Roadmap:** estruturação inicial do cliente macOS (`#3`), contrato de protocolo v1 (`#4`), descoberta mDNS (`#5`) e conclusão do pareamento criptográfico com Android Keystore (`#6`).
