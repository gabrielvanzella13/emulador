# ANÁLISE DETALHADA DO CONNECTBOT

## 📌 INFORMAÇÕES GERAIS

**URL**: https://github.com/connectbot/connectbot  
**Licença**: Apache License 2.0 (✅ Permite uso comercial e modificações)  
**Status**: Ativo - Última atualização: Abril 2026  
**Linguagem**: Java/Kotlin (Android)  
**Desenvolvedor Principal**: Kenny Root  
**Comunidade**: Ativa no IRC (#connectbot on Libera.Chat)

---

## 🏗️ ARQUITETURA DO CONNECTBOT

### Estrutura de Pacotes (Java)

```
org.connectbot/
├── activity/          # Activities (telas/interfaces)
│   ├── HostListActivity       # Tela principal - lista de hosts
│   ├── ConsoleActivity        # Tela do terminal
│   ├── HostEditorActivity     # Editor de configuração de host
│   ├── PortForwardListActivity # Gerenciador de port forwarding
│   └── ...
├── service/           # Serviços Background
│   ├── TerminalBridge         # Gerenciador de conexão
│   ├── TerminalManager        # Gerenciador central de terminais
│   └── ...
├── bean/              # Modelos de dados
│   ├── HostBean       # Informações de host
│   ├── TerminalBridge # Dados de conexão
│   └── ...
├── view/              # Componentes customizados
│   ├── TerminalView   # View do terminal (renderização)
│   └── ...
├── util/              # Utilidades
│   ├── Colors         # Palette de cores
│   ├── HostDatabase   # Database de hosts
│   └── ...
└── crypto/            # Criptografia
    ├── PubkeyUtils    # Gerenciamento de chaves SSH
    └── ...
```

### Componentes Principais

#### 1. **TerminalView** (Renderização do Terminal)
```java
// Localização aproximada: org.connectbot.view.TerminalView
// Responsabilidade: Renderizar caracteres no canvas
// Funcionalidades:
- Parsing de ANSI escape sequences
- Renderização de cores e atributos
- Tratamento de scroll
- Processamento de touch/input
- Buffer de caracteres com máscara de atributos

// Estrutura interna:
- DefaultCharacterHandler: Parser de sequências ANSI
- ColorScheme: Definição de cores
- Bitmap buffer: Armazena caracteres rendezados
```

#### 2. **TerminalBridge** (Gerenciador de Conexão)
```java
// Responsabilidade: Gerenciar conexão SSH/Telnet
// Funcionalidades:
- Estabelecer conexão
- Autenticação
- Comunicação bidirecional
- Gerenciamento de thread de entrada/saída
- Reconexão automática

// Principais métodos:
- connect(): Inicia conexão
- disconnect(): Fecha conexão
- sendString(): Envia dados
- handleRead(): Processa dados recebidos
```

#### 3. **TerminalManager** (Serviço Central)
```java
// Responsabilidade: Gerenciar múltiplas conexões
// Funcionalidades:
- Criar/destruir terminais
- Gerenciar ciclo de vida
- Comunicação entre activities e serviço
- Pool de conexões
```

#### 4. **HostDatabase** (Persistência)
```java
// Responsabilidade: Armazenar/recuperar hosts
// Utiliza: SQLite
// Dados armazenados:
- Hostname/IP
- Porta
- Username
- Tipo de autenticação
- Chaves privadas
- Configurações (emulação, cores, etc.)
```

#### 5. **PubkeyUtils** (Gerenciamento de Chaves SSH)
```java
// Responsabilidade: Gerenciar chaves SSH
// Funcionalidades:
- Generar chaves
- Importar/Exportar chaves
- Armazenar com segurança
- Manipular formatos (OpenSSH, PuTTY, etc.)
```

---

## 🔌 PROTOCOLOS SUPORTADOS E BIBLIOTECAS

### SSH - JSch ou Trilead SSH Android

```java
// ConnectBot usa JSch (Java Secure Channel)
import com.jcraft.jsch.*;

// Exemplo de uso (simplificado):
JSch jsch = new JSch();
jsch.addIdentity(privateKeyPath, passphrase);
Session session = jsch.getSession(username, hostname, port);
session.setConfig("StrictHostKeyChecking", "ask");
session.setPassword(password);
session.connect();

ChannelExec channel = (ChannelExec) session.openChannel("shell");
channel.connect();
```

### Telnet - NÃO SUPORTADO NATIVAMENTE ❌

Esta é a **principal limitação** do ConnectBot para seu caso!

**Solução**: Adicionar biblioteca Apache Commons Net

```java
// Adicionar ao build.gradle:
dependencies {
    implementation 'commons-net:commons-net:3.8.0'
}

// Uso básico:
import org.apache.commons.net.telnet.TelnetClient;

TelnetClient telnet = new TelnetClient();
telnet.connect(hostname, port);
InputStream in = telnet.getInputStream();
OutputStream out = telnet.getOutputStream();

// Ler/escrever dados
```

---

## 📥 COMO FAZER FORK DO CONNECTBOT E CUSTOMIZAR

### Passo 1: Clonar o Repositório

```bash
# Clone o repositório
git clone https://github.com/connectbot/connectbot.git
cd connectbot

# Ou criar um fork na sua conta GitHub
# https://github.com/connectbot/connectbot/fork
```

### Passo 2: Entender a Estrutura

```bash
# Diretório de estrutura
tree -L 2

connectbot/
├── app/                    # Módulo principal da aplicação
│   ├── build.gradle       # Configurações do build
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/org/connectbot/  # Código fonte
│   │   │   └── res/       # Recursos (layouts, strings, etc.)
│   │   └── test/          # Testes
│   └── ...
├── build.gradle           # Configuração raiz
├── settings.gradle        # Configuração de módulos
└── README.md

# Arquivo chave para análise:
# app/src/main/AndroidManifest.xml - Manifesto da aplicação
# app/build.gradle - Dependências e configuração de build
```

### Passo 3: Adicionar Suporte a Telnet

#### 3.1 Adicionar Dependência (build.gradle)

```gradle
dependencies {
    // Dependências existentes...
    implementation 'com.jcraft:jsch.agentproxy.connector-factory:0.0.9'
    
    // ADICIONAR:
    implementation 'commons-net:commons-net:3.8.0'
    
    // Para melhor suporte a Telnet seguro:
    implementation 'org.bouncycastle:bcprov-jdk15on:1.70'
}
```

#### 3.2 Criar Nova Classe: TelnetBridge

```java
// org/connectbot/service/TelnetBridge.java

package org.connectbot.service;

import org.apache.commons.net.telnet.TelnetClient;
import java.io.*;

public class TelnetBridge {
    private String hostname;
    private int port;
    private TelnetClient telnetClient;
    private InputStream inputStream;
    private OutputStream outputStream;
    private Thread readerThread;
    
    // Listener para dados recebidos
    private OnDataReceivedListener onDataReceivedListener;
    
    public interface OnDataReceivedListener {
        void onDataReceived(byte[] data, int length);
        void onConnectionClosed();
        void onError(String error);
    }
    
    public TelnetBridge(String hostname, int port) {
        this.hostname = hostname;
        this.port = port;
        this.telnetClient = new TelnetClient();
    }
    
    public void connect(OnDataReceivedListener listener) throws IOException {
        this.onDataReceivedListener = listener;
        
        // Conectar
        telnetClient.connect(hostname, port);
        inputStream = telnetClient.getInputStream();
        outputStream = telnetClient.getOutputStream();
        
        // Iniciar thread de leitura
        startReaderThread();
    }
    
    public void disconnect() throws IOException {
        if (telnetClient != null && telnetClient.isConnected()) {
            telnetClient.disconnect();
        }
    }
    
    public void sendData(String data) throws IOException {
        if (outputStream != null) {
            outputStream.write(data.getBytes());
            outputStream.flush();
        }
    }
    
    public void sendBytes(byte[] data) throws IOException {
        if (outputStream != null) {
            outputStream.write(data);
            outputStream.flush();
        }
    }
    
    private void startReaderThread() {
        readerThread = new Thread(() -> {
            byte[] buffer = new byte[1024];
            try {
                while (telnetClient.isConnected()) {
                    int bytesRead = inputStream.read(buffer);
                    if (bytesRead > 0) {
                        if (onDataReceivedListener != null) {
                            onDataReceivedListener.onDataReceived(buffer, bytesRead);
                        }
                    } else {
                        // Conexão fechada
                        if (onDataReceivedListener != null) {
                            onDataReceivedListener.onConnectionClosed();
                        }
                        break;
                    }
                }
            } catch (IOException e) {
                if (onDataReceivedListener != null) {
                    onDataReceivedListener.onError(e.getMessage());
                }
            }
        });
        readerThread.start();
    }
    
    public boolean isConnected() {
        return telnetClient.isConnected();
    }
}
```

#### 3.3 Integrar TelnetBridge com TerminalBridge

```java
// Modificar: org/connectbot/service/TerminalBridge.java

public class TerminalBridge implements OnDataReceivedListener {
    
    private String protocol; // "ssh" ou "telnet"
    private TelnetBridge telnetBridge;
    
    public void connect(String protocol) throws Exception {
        this.protocol = protocol;
        
        if ("telnet".equals(protocol)) {
            telnetBridge = new TelnetBridge(host, port);
            telnetBridge.connect(this);
        } else {
            // SSH existente
            connectSSH();
        }
    }
    
    @Override
    public void onDataReceived(byte[] data, int length) {
        // Processar dados recebidos (mesmo tratamento para SSH e Telnet)
        handleReceived(data, length);
    }
    
    @Override
    public void onConnectionClosed() {
        this.disconnect();
    }
    
    @Override
    public void onError(String error) {
        // Disparar evento de erro
    }
}
```

#### 3.4 Modificar HostBean para Suportar Tipo de Protocolo

```java
// org/connectbot/bean/HostBean.java

public class HostBean {
    public String protocol = "ssh"; // Adicionar campo
    public String hostname;
    public int port;
    public String username;
    // ... outros campos
    
    // Getters/Setters
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
}
```

#### 3.5 Modificar UI para Selecionar Protocolo

```xml
<!-- app/src/main/res/layout/activity_host_editor.xml -->

<Spinner
    android:id="@+id/protocolSpinner"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:entries="@array/protocol_options" />

<!-- app/src/main/res/values/strings.xml -->
<string-array name="protocol_options">
    <item>SSH</item>
    <item>Telnet</item>
    <item>Raw Socket</item>
</string-array>
```

#### 3.6 Modificar Database Schema

```java
// org/connectbot/util/HostDatabase.java

public static final String TABLE_HOSTS = "hosts";
public static final String FIELD_PROTOCOL = "protocol"; // Adicionar coluna

// Na migração do banco:
private static void createHostsTable(SQLiteDatabase db) {
    String sql = "CREATE TABLE " + TABLE_HOSTS + " (" +
        "_id INTEGER PRIMARY KEY," +
        "protocol TEXT DEFAULT 'ssh'," +  // NOVO
        "hostname TEXT," +
        // ... outros campos
        ");";
    db.execSQL(sql);
}
```

---

## 🔐 CONSIDERAÇÕES DE SEGURANÇA AO CUSTOMIZAR

### 1. **Telnet é Inseguro**
- Transmite credenciais em texto plano
- Sem criptografia de dados
- Alternativa: Usar "Telnet over SSL/TLS"

**Solução:**
```java
// Adicionar suporte a TLS wrapper
public class SecureTelnetBridge extends TelnetBridge {
    public void connectSecure(SSLContext sslContext) throws IOException {
        // Estabelecer conexão TLS antes de Telnet
        SSLSocketFactory factory = sslContext.getSocketFactory();
        SSLSocket sslSocket = (SSLSocket) factory.createSocket(
            hostname, port
        );
        // ... usar sslSocket em vez de socket plano
    }
}
```

### 2. **Armazenar Credenciais Seguramente**
```java
// Use Android KeyStore para credenciais sensíveis
import android.security.keystore.KeyGenParameterSpec;
import javax.crypto.KeyGenerator;

KeyGenerator keyGen = KeyGenerator.getInstance(
    KeyProperties.KEY_ALGORITHM_AES, 
    "AndroidKeyStore"
);

KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
    "HostCredentials",
    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
)
.setBlockModes(KeyProperties.BLOCK_MODE_GCM)
.setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
.build();

keyGen.init(spec);
```

### 3. **Validação de Entrada**
```java
// Sempre validar entrada de usuário
private boolean isValidHostname(String hostname) {
    return hostname.matches("^[a-zA-Z0-9.-]+$") && hostname.length() <= 255;
}

private boolean isValidPort(int port) {
    return port > 0 && port <= 65535;
}
```

---

## 🧪 TESTANDO SEU FORK CUSTOMIZADO

### Setup de Ambiente de Desenvolvimento

```bash
# Requisitos:
# - Android Studio 4.0+ instalado
# - JDK 11+
# - Android SDK com API Level 26+

# Clone seu fork
git clone https://github.com/SEU_USUARIO/connectbot.git
cd connectbot

# Abrir no Android Studio
# File > Open > Selecionar pasta conectbot

# Build
./gradlew build

# Run em emulador ou dispositivo
./gradlew installDebug
```

### Testar Conexão Telnet

```java
// Teste unitário simples
@Test
public void testTelnetConnection() throws Exception {
    TelnetBridge telnet = new TelnetBridge("telnet.example.com", 23);
    telnet.connect((data, length) -> {
        String response = new String(data, 0, length);
        assertTrue(response.contains("login"));
    });
    
    telnet.sendData("user\r\n");
    Thread.sleep(1000);
    
    telnet.disconnect();
}
```

---

## 📊 COMPARAÇÃO: CONNECTBOT PURO vs CONNECTBOT CUSTOMIZADO

| Aspecto | ConnectBot Puro | + Telnet | + Backend | + Automação |
|---------|-----------------|----------|-----------|-------------|
| SSH | ✅ | ✅ | ✅ | ✅ |
| Telnet | ❌ | ✅ | ✅ | ✅ |
| Raw Socket | ❌ | ❌ | ✅ | ✅ |
| Automação | ❌ | ❌ | ✅ | ✅ |
| Backend | ❌ | ❌ | ✅ | ✅ |
| Scripts | ❌ | ❌ | ⚠️ (básico) | ✅ |
| Sync Config | ❌ | ❌ | ✅ | ✅ |
| Custos | Livre | Livre | Licença | Modelo SaaS |

---

## 🚀 ROADMAP DE CUSTOMIZAÇÃO

### Fase 1 (Básica) - 4 semanas
- [ ] Fork do ConnectBot
- [ ] Adicionar suporte a Telnet
- [ ] UI para selecionar protocolo
- [ ] Testes básicos

### Fase 2 (Média) - 6 semanas
- [ ] Suporte a Raw Socket
- [ ] Melhorar UI/UX para coletores
- [ ] Teclado customizado
- [ ] Macros simples
- [ ] Armazenamento local melhorado

### Fase 3 (Completa) - 8 semanas
- [ ] Backend de gerenciamento
- [ ] Sincronização de configs
- [ ] Automação avançada
- [ ] Analytics e logs
- [ ] Integração com WMS

### Fase 4 (Manutenção) - Contínuo
- [ ] Patches de segurança
- [ ] Compatibility com novo Android
- [ ] Otimizações
- [ ] Features novas baseadas em feedback

---

## 📚 RECURSOS ÚTEIS

### Documentação
- [ConnectBot GitHub Docs](https://github.com/connectbot/connectbot)
- [Android Developers - Security Best Practices](https://developer.android.com/training/articles/security-tips)
- [Apache Commons Net - Telnet Documentation](https://commons.apache.org/proper/commons-net/javadocs/api-3.8.0/org/apache/commons/net/telnet/TelnetClient.html)

### Ferramentas
- **Android Studio**: IDE para desenvolvimento
- **Emulator**: Testar em múltiplas versões do Android
- **Gradle**: Build tool
- **ProGuard/R8**: Ofuscação de código

### Comunidade
- **IRC**: #connectbot on Libera.Chat
- **GitHub Issues**: Para reportar bugs
- **Stack Overflow**: [tag: android-connectbot]

---

## 💡 RECOMENDAÇÕES FINAIS

1. **Use o ConnectBot como Base** ✅
   - Código maduro e bem mantido
   - Licença permissiva
   - Comunidade ativa

2. **Adicione Incrementalmente** ✅
   - Não reescreva tudo do zero
   - Mantenha compatibilidade
   - Teste a cada adição

3. **Mantenha o Fork Sincronizado** ✅
   ```bash
   # Sincronizar com upstream
   git remote add upstream https://github.com/connectbot/connectbot.git
   git fetch upstream
   git rebase upstream/master
   ```

4. **Contribua para o Projeto Original** (opcional)
   - Telnet support poderia ser útil para comunidade
   - Pull requests para melhorias genéricas
   - Feedback e sugestões

5. **Diferencie Seu Produto** 🎯
   - Backend de gerenciamento centralizado
   - Automação para logística
   - Integração com WMS
   - Suporte 24/7

---

**Documento criado em**: 20/05/2026  
**Versão**: 1.0
