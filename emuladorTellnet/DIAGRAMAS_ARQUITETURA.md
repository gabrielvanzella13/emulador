# DIAGRAMAS DE ARQUITETURA

## 1. ARQUITETURA GERAL DO SISTEMA

```
┌────────────────────────────────────────────────────────────────────────┐
│                                                                        │
│                    SISTEMA DE EMULADOR TERMINAL                       │
│                                                                        │
└────────────────────────────────────────────────────────────────────────┘

                              Internet
                                 │
                ┌────────────────┴────────────────┐
                │                                 │
                │                                 │
        ┌───────▼────────┐            ┌──────────▼─────────┐
        │   COLETORES    │            │  BACKEND SERVIDOR  │
        │   ANDROID      │◄──────────►│  NODE.JS/EXPRESS   │
        │                │  API REST  │                    │
        │ ┌────────────┐ │  WebSocket │ ┌──────────────┐  │
        │ │ App Client │ │            │ │ PostgreSQL   │  │
        │ │            │ │            │ │ Database     │  │
        │ │ - SSH      │ │            │ └──────────────┘  │
        │ │ - Telnet   │ │            │                    │
        │ │ - Raw TCP  │ │            │ ┌──────────────┐  │
        │ │ - Terminal │ │            │ │ Redis Cache  │  │
        │ │ - UI Local │ │            │ │              │  │
        │ │ - Macros   │ │            │ └──────────────┘  │
        │ └────────────┘ │            │                    │
        │                │            │ ┌──────────────┐  │
        │ ┌────────────┐ │            │ │ Vault/Secrets│  │
        │ │ SQLite DB  │ │            │ │              │  │
        │ │ Local      │ │            │ └──────────────┘  │
        │ └────────────┘ │            │                    │
        │                │            └────────────────────┘
        └────────────────┘
                │
                │ (conexão do usuário)
                │
        ┌───────▼────────┐
        │ SERVIDOR LEGADO│
        │  (Telnet/SSH)  │
        │                │
        │ - WMS          │
        │ - Sistemas     │
        │   de Logística │
        └────────────────┘
```

---

## 2. ARQUITETURA DO CLIENTE ANDROID (Em Camadas)

```
┌────────────────────────────────────────────────────────┐
│              LAYER: USER INTERFACE                     │
├────────────────────────────────────────────────────────┤
│                                                        │
│  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐  │
│  │HostListView │  │ConsoleView   │  │SettingsView │  │
│  │              │  │              │  │             │  │
│  │- List hosts  │  │- Terminal    │  │- Prefs      │  │
│  │- Search      │  │- Input area  │  │- Profiles   │  │
│  │- Connect     │  │- Status bar  │  │- Security   │  │
│  └──────────────┘  └──────────────┘  └─────────────┘  │
│                                                        │
└────────────────────────────────────────────────────────┘
                        ▲
                        │ (ViewModel)
                        ▼
┌────────────────────────────────────────────────────────┐
│          LAYER: BUSINESS LOGIC (ViewModels)            │
├────────────────────────────────────────────────────────┤
│                                                        │
│  ┌──────────────────────────────────────────────────┐ │
│  │TerminalViewModel                                │ │
│  │  - Manage connection state                       │ │
│  │  - Handle input/output                           │ │
│  │  - Macros execution                              │ │
│  └──────────────────────────────────────────────────┘ │
│                                                        │
│  ┌──────────────────────────────────────────────────┐ │
│  │HostViewModel                                    │ │
│  │  - CRUD operations on hosts                     │ │
│  │  - Filtering, sorting                            │ │
│  │  - Sync with backend                             │ │
│  └──────────────────────────────────────────────────┘ │
│                                                        │
└────────────────────────────────────────────────────────┘
                        ▲
                        │ (Service Layer)
                        ▼
┌────────────────────────────────────────────────────────┐
│     LAYER: DATA & CONNECTION MANAGEMENT                │
├────────────────────────────────────────────────────────┤
│                                                        │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │
│  │SSHBridge    │  │TelnetBridge  │  │RawSocket   │  │
│  │             │  │              │  │Bridge      │  │
│  │- Connect    │  │- Connect     │  │- Connect   │  │
│  │- Auth       │  │- Negotiate   │  │- Send/Recv │  │
│  │- Send/Recv  │  │- Send/Recv   │  │- Binary    │  │
│  │- Disconnect │  │- Disconnect  │  │- Disconnect│  │
│  └──────────────┘  └──────────────┘  └────────────┘  │
│                                                        │
│  ┌──────────────────────────────────────────────────┐ │
│  │TerminalView (Rendering Engine)                  │ │
│  │  - ANSI Parser                                   │ │
│  │  - Character rendering                           │ │
│  │  - Color mapping                                  │ │
│  │  - Scroll buffer                                  │ │
│  └──────────────────────────────────────────────────┘ │
│                                                        │
└────────────────────────────────────────────────────────┘
                        ▲
                        │ (Repository)
                        ▼
┌────────────────────────────────────────────────────────┐
│      LAYER: DATA PERSISTENCE & NETWORKING              │
├────────────────────────────────────────────────────────┤
│                                                        │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │
│  │SQLite (Room) │  │Keystore      │  │SharedPrefs │  │
│  │              │  │              │  │            │  │
│  │- Hosts       │  │- Credentials │  │- Settings  │  │
│  │- History     │  │- Encryption  │  │- UI State  │  │
│  │- Sessions    │  │- Keys        │  │- Tokens    │  │
│  └──────────────┘  └──────────────┘  └────────────┘  │
│                                                        │
│  ┌──────────────────────────────────────────────────┐ │
│  │Network (Retrofit + OkHttp)                       │ │
│  │  - API calls to backend                          │ │
│  │  - WebSocket connection                          │ │
│  │  - Interceptors (auth, logging)                  │ │
│  └──────────────────────────────────────────────────┘ │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## 3. ARQUITETURA DO BACKEND API

```
┌────────────────────────────────────────────────────────┐
│          CLIENT CONNECTIONS (Multiple)                 │
│                                                        │
│  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐      │
│  │Device 1│  │Device 2│  │Device N│  │WebAdmin│      │
│  └────┬───┘  └────┬───┘  └────┬───┘  └────┬───┘      │
│       │           │           │           │          │
└───────┼───────────┼───────────┼───────────┼──────────┘
        │           │           │           │
        └───────────┴───────────┴───────────┘
                    │
                    ▼
        ┌──────────────────────────┐
        │   Express.js Server      │
        │                          │
        │  ┌────────────────────┐  │
        │  │ Request Router     │  │
        │  │  - REST endpoints  │  │
        │  │  - WebSocket      │  │
        │  └────────────────────┘  │
        │                          │
        │  ┌────────────────────┐  │
        │  │ Middleware Stack   │  │
        │  │  - Auth (JWT)      │  │
        │  │  - CORS            │  │
        │  │  - Logging         │  │
        │  │  - Rate Limiting   │  │
        │  │  - Error Handler   │  │
        │  └────────────────────┘  │
        │                          │
        │  ┌────────────────────┐  │
        │  │ Controllers/Routes │  │
        │  │  - /api/devices    │  │
        │  │  - /api/hosts      │  │
        │  │  - /api/sessions   │  │
        │  │  - /api/analytics  │  │
        │  └────────────────────┘  │
        │                          │
        │  ┌────────────────────┐  │
        │  │ Services Layer     │  │
        │  │  - DeviceService   │  │
        │  │  - AuthService     │  │
        │  │  - HostService     │  │
        │  │  - ReportService   │  │
        │  └────────────────────┘  │
        │                          │
        │  ┌────────────────────┐  │
        │  │ Data Access Layer  │  │
        │  │  - User Repo       │  │
        │  │  - Device Repo     │  │
        │  │  - Host Repo       │  │
        │  │  - Session Repo    │  │
        │  └────────────────────┘  │
        │                          │
        └──────────────────────────┘
                    │
        ┌───────────┼───────────┬──────────┐
        │           │           │          │
        ▼           ▼           ▼          ▼
    ┌───────┐  ┌─────────┐ ┌────────┐ ┌───────┐
    │ Redis │  │PostgreSQL│ │Vault   │ │Email  │
    │ Cache │  │Database  │ │Secrets │ │ SMTP  │
    └───────┘  └─────────┘ └────────┘ └───────┘
```

---

## 4. FLUXO DE CONEXÃO - SSH/Telnet/Raw Socket

```
USUÁRIO NO COLETOR:
┌──────────────────┐
│  Abre App        │
│  Seleciona Host  │
│  Toca "Connect"  │
└────────┬─────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 1. Validar Host Local             │
│    (Verificar em SQLite)          │
│    - Hostname/IP                  │
│    - Protocolo (SSH/Telnet/Raw)  │
│    - Credenciais (do Keystore)    │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 2. Sincronizar com Backend        │
│    (Atualizar configurações)      │
│    - Host Host existente?         │
│    - Credenciais mudaram?         │
│    - Macros novos?                │
│    - Registrar tentativa          │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 3. Selecionar Bridge apropriado   │
│    if (SSH) → SSHBridge           │
│    if (Telnet) → TelnetBridge     │
│    if (Raw) → RawSocketBridge     │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 4. Estabelecer Conexão            │
│                                   │
│    SSH:                           │
│    ├─ JSch.getSession()          │
│    ├─ setConfig(...)             │
│    ├─ setPassword() ou addKey()   │
│    └─ connect()                   │
│                                   │
│    Telnet:                        │
│    ├─ TelnetClient()              │
│    ├─ connect(host, port)         │
│    └─ Negotiate options           │
│                                   │
│    Raw:                           │
│    ├─ Socket(host, port)          │
│    ├─ SSLSocket (se SSL)          │
│    └─ Streams ready               │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 5. Iniciar Thread de Leitura      │
│    Loop contínuo:                 │
│    ├─ read() dados do servidor    │
│    ├─ Processar ANSI sequences    │
│    ├─ Renderizar no TerminalView  │
│    └─ Enviar evento para UI       │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 6. Terminal Pronto para Input     │
│    Usuário pode:                  │
│    ├─ Digitar comandos            │
│    ├─ Usar macros                 │
│    ├─ Copiar texto                │
│    └─ Visualizar histórico        │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 7. Enviar Dados Ao Servidor       │
│    Usuário digita → Output buffer │
│    ├─ Processar Input localmente  │
│    ├─ Enviar via Bridge           │
│    ├─ Log local da sessão         │
│    └─ Sincronizar com Backend     │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│ 8. Receber Resposta Do Servidor   │
│    Voltar ao passo 5 (loop)       │
│    Thread de leitura processa     │
│    dados contínuamente            │
└────────┬─────────────────────────┘
         │
    (continua até desconectar)

DESCONEXÃO:
┌──────────────────────────────────┐
│ Usuário toca "Disconnect"        │
│ OU conexão cai                   │
├──────────────────────────────────┤
│ 1. Parar thread de leitura        │
│ 2. Fechar streams                 │
│ 3. Chamar bridge.disconnect()     │
│ 4. Salvar histórico localmente    │
│ 5. Sincronizar com Backend        │
│    - Log da sessão                │
│    - Tempo de conexão             │
│    - Dados capturados             │
│ 6. Mostrar UI de desconectado     │
│ 7. Oferecer opção de reconectar   │
└──────────────────────────────────┘
```

---

## 5. CICLO DE VIDA DE UMA SESSÃO TELNET

```
FASE 1: NEGOCIAÇÃO
┌─────────────────────────────────────────┐
│ Cliente TCP conecta na porta 23          │
├─────────────────────────────────────────┤
│ Servidor envia: IAC DO SUPPRESS_GO_AHEAD │
│                IAC WILL ECHO             │
│ Cliente responde: IAC WONT SUPPRESS_...  │
│                  IAC DO ECHO             │
│                                          │
│ (Telnet é stateful, precisa negociar)   │
└─────────────────────────────────────────┘

FASE 2: AUTENTICAÇÃO (Servidor Legado)
┌─────────────────────────────────────────┐
│ Servidor envia: "login: "               │
│ Cliente envia: "operador\r\n"            │
│ Servidor envia: "password: "            │
│ Cliente envia: "senha123\r\n"            │
│ Servidor envia: "Welcome!\r\n> "       │
└─────────────────────────────────────────┘

FASE 3: OPERAÇÃO
┌─────────────────────────────────────────┐
│ Usuário está no shell/sistema             │
│ Cliente envia comando: "status\r\n"      │
│ Servidor processa e retorna resposta    │
│ Cliente renderiza em TerminalView       │
│                                          │
│ Pode enviar sequências ANSI:            │
│ - Cores: ESC[31mred text                │
│ - Cursor: ESC[H (home)                  │
│ - Clear: ESC[2J                         │
└─────────────────────────────────────────┘

FASE 4: ENCERRAMENTO
┌─────────────────────────────────────────┐
│ Usuário digita: "exit\r\n"              │
│ Servidor envia: "Goodbye\r\n"           │
│ Servidor fecha conexão                   │
│                                          │
│ OU                                      │
│                                          │
│ Timeout de inatividade                  │
│ Servidor desconecta unilateralmente     │
│                                          │
│ Aplicação detecta fim e limpa recursos  │
└─────────────────────────────────────────┘
```

---

## 6. BANCO DE DADOS - SCHEMA SIMPLIFICADO

```
┌─────────────────────────────────────────────────────────┐
│                      users TABLE                         │
├─────────────────────────────────────────────────────────┤
│ id (PRIMARY KEY)                                         │
│ email (UNIQUE)                                           │
│ password_hash                                            │
│ created_at                                               │
│ updated_at                                               │
│ role (admin, user, viewer)                              │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    devices TABLE                         │
├─────────────────────────────────────────────────────────┤
│ id (PRIMARY KEY)                                         │
│ user_id (FOREIGN KEY → users)                           │
│ device_id (UNIQUE - Android Device ID)                  │
│ device_name                                              │
│ last_ip                                                  │
│ last_seen_at                                             │
│ status (online/offline/error)                           │
│ battery_level                                            │
│ os_version                                               │
│ app_version                                              │
│ created_at                                               │
│ updated_at                                               │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                     hosts TABLE                          │
├─────────────────────────────────────────────────────────┤
│ id (PRIMARY KEY)                                         │
│ user_id (FOREIGN KEY → users)                           │
│ hostname                                                 │
│ ip_address                                               │
│ port                                                     │
│ protocol (ssh/telnet/raw)                               │
│ username                                                 │
│ auth_type (password/key/none)                           │
│ created_at                                               │
│ updated_at                                               │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                  sessions TABLE                          │
├─────────────────────────────────────────────────────────┤
│ id (PRIMARY KEY)                                         │
│ device_id (FOREIGN KEY → devices)                       │
│ host_id (FOREIGN KEY → hosts)                           │
│ user_id (FOREIGN KEY → users)                           │
│ connected_at                                             │
│ disconnected_at                                          │
│ duration_seconds                                         │
│ commands_executed                                        │
│ bytes_sent                                               │
│ bytes_received                                           │
│ log_data (LZ4 compressed)                               │
│ error_message (se houver)                               │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    macros TABLE                          │
├─────────────────────────────────────────────────────────┤
│ id (PRIMARY KEY)                                         │
│ user_id (FOREIGN KEY → users)                           │
│ device_id (FOREIGN KEY → devices - NULL = all)         │
│ name                                                     │
│ description                                              │
│ commands (JSON array)                                    │
│ trigger_type (manual/schedule/webhook)                  │
│ created_at                                               │
│ updated_at                                               │
│ last_executed_at                                         │
└─────────────────────────────────────────────────────────┘
```

---

## 7. FLUXO DE API - Exemplo: Conectar e Executar Comando

```
DISPOSITIVO                          BACKEND API
    │                                    │
    │ 1. POST /api/auth/login            │
    │    {email, password}               │
    ├───────────────────────────────────►│
    │                                    │ Validar credenciais
    │                                    │ Gerar JWT token
    │◄───────────────────────────────────┤
    │    {token, expires_at}             │
    │                                    │
    │ 2. WebSocket /ws/devices/{deviceId}│
    │    Authorization: Bearer {token}   │
    ├───────────────────────────────────►│
    │                                    │ Authenticate device
    │                                    │ Add to room
    │◄─────────────────────────────────●│ Connected (WebSocket)
    │                                    │
    │ 3. GET /api/hosts?sync=true        │
    │    (Sincronizar hosts)             │
    ├───────────────────────────────────►│
    │                                    │ Buscar hosts do usuário
    │                                    │ Comparar versão
    │◄───────────────────────────────────┤
    │    {hosts: [...], version: 42}     │
    │                                    │
    │ 4. POST /api/sessions              │
    │    {host_id, device_id}            │
    ├───────────────────────────────────►│
    │                                    │ Registrar sessão
    │                                    │ Criar entry em DB
    │◄───────────────────────────────────┤
    │    {session_id: "abc123"}          │
    │                                    │
    │ 5. Conecta localmente via SSH/Telnet (client)
    │    (Backend não está envolvido)    │
    │                                    │
    │ 6. WebSocket: emit("session:started") em tempo real
    ├───────────────────────────────────►│
    │    {session_id, protocol, remote_ip}
    │                                    │ Log entrada no dashboard
    │                                    │
    │ 7. Executa macros/comandos localmente
    │    (Não usa backend para cada comando)
    │                                    │
    │ 8. POST /api/sessions/{id}/log     │
    │    (Periodicamente - a cada 30s)   │
    ├───────────────────────────────────►│
    │    {commands: [...], bytes_transferred}
    │                                    │ Atualizar analytics
    │◄───────────────────────────────────┤
    │    {ack: true}                     │
    │                                    │
    │ 9. Usuário desconecta             │
    │    PUT /api/sessions/{id}/close    │
    ├───────────────────────────────────►│
    │                                    │ Marcar como finalizada
    │                                    │ Calcular duração
    │◄───────────────────────────────────┤
    │    {status: "closed"}              │
    │                                    │
    │ 10. WebSocket: emit("session:ended")
    ├───────────────────────────────────►│
    │     {session_id, duration}         │
    │                                    │ Update dashboard
    │                                    │
```

---

## 8. SEGURANÇA - FLUXO DE CRIPTOGRAFIA

```
CREDENCIAIS DO HOST:

Usuário insere: password = "senha123"

App Mobile:
   ├─ Usar Android Keystore
   ├─ Gerar key com:
   │  - PURPOSE_ENCRYPT | PURPOSE_DECRYPT
   │  - BLOCK_MODE_GCM
   │  - ENCRYPTION_PADDING_NONE
   │
   ├─ Encrypt: AES-GCM(password, key)
   │
   ├─ Armazenar em SharedPreferences/SQLite:
   │  {
   │    "encrypted_password": "kHG7jS2m....",
   │    "iv": "random_16_bytes",
   │    "tag": "authentication_tag"
   │  }
   │
   └─ NUNCA enviar password em plain text para backend

Backend API:
   ├─ Frontend faz login com email/password
   ├─ Backend gera JWT com claims:
   │  {
   │    "sub": user_id,
   │    "role": "user",
   │    "iat": 1234567,
   │    "exp": 1234567 + 1hour
   │  }
   │
   ├─ JWT é assinado com secret do backend
   ├─ Frontend armazena JWT em SharedPreferences
   │
   ├─ Credentials para hosts armazenadas em VAULT:
   │  HashiCorp Vault (ou similar)
   │  └─ Chave: /secret/users/{user_id}/hosts/{host_id}
   │     Valor:
   │     {
   │       "username": "admin",
   │       "password": "encrypted_value",
   │       "private_key": "-----BEGIN RSA PRIVATE KEY-----\n..."
   │     }
   │
   └─ Nunca expostas em logs ou responses

TRANSMISSÃO DE DADOS:

Device → Backend:
   ├─ Usar HTTPS (TLS 1.3+)
   ├─ Certificate pinning (parar MITM)
   ├─ Adicionar header: "Authorization: Bearer {jwt}"
   ├─ Validar hostname do certificado
   └─ Rejeitar self-signed (exceto staging)

Device → Servidor Legado (SSH/Telnet):
   ├─ SSH: Já é criptografado
   │  ├─ Host key verification
   │  ├─ Man-in-the-middle detection
   │  └─ Secure key exchange
   │
   └─ Telnet: NÃO é seguro
      ├─ Opção 1: Usar TLS wrapper (IMPLICIT)
      ├─ Opção 2: TLS upgrade (EXPLICIT - STARTTLS)
      └─ Opção 3: Documentar riscos e avisar usuário

Logging:
   ├─ NUNCA log passwords em plain text
   ├─ NUNCA log full commands com dados sensíveis
   ├─ Log apenas: username, host, action, timestamp
   ├─ Criptografar logs em repouso
   └─ Usar auditoria centralizada com acesso restrito
```

---

## 9. DEPLOYMENT - CI/CD PIPELINE

```
DEVELOPER                GIT                GITHUB              SERVIDOR
     │                   │                   │                      │
     │ git push          │                   │                      │
     ├──────────────────►│                   │                      │
     │                   │ Webhook           │                      │
     │                   │───────────────────►│                      │
     │                   │                   │ Trigger              │
     │                   │                   │ GitHub Actions       │
     │                   │                   │                      │
     │                   │                   ├─ Checkout code       │
     │                   │                   ├─ Run linter          │
     │                   │                   ├─ Run tests           │
     │                   │                   ├─ Build Docker image  │
     │                   │                   ├─ Push to Registry    │
     │                   │                   ├─ Deploy to staging   │
     │                   │                   ├─ Run integration tests
     │                   │                   │                      │
     │                   │                   │ Manual approval      │
     │                   │                   │ (Production)         │
     │                   │                   │                      │
     │                   │                   ├─ Deploy to prod      │
     │                   │                   ├─ Health checks       │
     │                   │                   ├─ Smoke tests         │
     │                   │                   ├─ Monitoring alerts   │
     │                   │                   │                      │
     │                   │                   │ Status back to GH    │
     │                   │                   │────────────────────►│
     │                   │                   │                      │
     │ Check status       │                   │                      │
     │◄──────────────────────────────────────┤                      │
     │    ✓ All checks passed               │                      │
     │                                       │                      │

ESTÁGIOS:

[DEVELOPMENT]
  └─ Branch: feature/*
     └─ Status: Development

[STAGING]
  └─ Branch: develop
     └─ Automático após merge
     └─ Full testing
     └─ Performance testing

[PRODUCTION]
  └─ Branch: main
     └─ Manual trigger (com aprovação)
     └─ Blue-green deployment
     └─ Gradual rollout (10% → 50% → 100%)
     └─ Instant rollback se erro crítico
```

---

## 10. MONITORAMENTO E ALERTAS

```
┌──────────────────────────────────────────────────────────┐
│                   PROMETHEUS METRICS                     │
├──────────────────────────────────────────────────────────┤
│                                                          │
│  ┌─────────────┐  ┌─────────────┐  ┌──────────────┐   │
│  │   Backend   │  │   Android   │  │   Database   │   │
│  │   Metrics   │  │   Metrics   │  │   Metrics    │   │
│  │             │  │             │  │              │   │
│  │ - requests  │  │ - mem usage │  │ - conn pool  │   │
│  │ - latency   │  │ - battery   │  │ - queries    │   │
│  │ - errors    │  │ - crash     │  │ - slowlog    │   │
│  │ - uptime    │  │   rate      │  │ - size       │   │
│  │ - workers   │  │ - connection│  │              │   │
│  │             │  │   stability │  │              │   │
│  └──────┬──────┘  └──────┬──────┘  └────────┬─────┘   │
│         │                │                  │          │
│         └────────────────┴──────────────────┘          │
│                        │                               │
│                        ▼                               │
│              ┌─────────────────────┐                   │
│              │   Prometheus DB     │                   │
│              │   (Time Series DB)  │                   │
│              └─────────────────────┘                   │
│                        │                               │
└────────────────────────┼───────────────────────────────┘
                         │
                         ▼
            ┌────────────────────────────┐
            │    GRAFANA DASHBOARDS      │
            │                            │
            │ - System Health            │
            │ - API Performance          │
            │ - Device Status            │
            │ - Session Analytics        │
            │ - Error Rates              │
            │ - User Activity            │
            │ - Infrastructure           │
            └────────────────────────────┘
                         │
                         ▼
            ┌────────────────────────────┐
            │    ALERTMANAGER            │
            │                            │
            │ Triggers when:             │
            │ - API latency > 1s         │
            │ - Error rate > 5%          │
            │ - Memory > 80%             │
            │ - Disk > 90%               │
            │ - Connections dropped      │
            │ - Database slow queries    │
            │                            │
            │ Notifica via:              │
            │ - Email                    │
            │ - Slack                    │
            │ - PagerDuty (crítico)      │
            └────────────────────────────┘
```

---

**Estes diagramas complementam a documentação técnica detalhada nos outros arquivos!**

