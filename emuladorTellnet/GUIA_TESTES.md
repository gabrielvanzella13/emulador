# 🧪 GUIA DE TESTES - Como Testar Sua Aplicação

## 1️⃣ TESTE: Terminal Emulator (Testes Unitários)

### Como rodar os testes:

```bash
# Opção 1: Via Gradle (Terminal/PowerShell)
./gradlew test

# Opção 2: Via Android Studio
1. View > Tool Windows > Gradle
2. app > Tasks > verification > test
3. Duplo clique
```

### O que os testes validam:

```
✅ testSimpleCharacterInput
   └─ Digitar "Hello" aparece corretamente

✅ testLineFeeds
   └─ \n (line feed) funciona

✅ testCarriageReturn
   └─ \r (carriage return) volta ao início da linha

✅ testCursorPosition
   └─ Cursor rastreia posição corretamente

✅ testResetTerminal
   └─ Reset limpa tudo

✅ testBackspace
   └─ Backspace (char 8) funciona

✅ testScrollBuffer
   └─ Scroll cria histórico

✅ testANSIColorSequence
   └─ Cores ANSI são processadas

✅ testClearScreen
   └─ ESC[2J limpa tela

✅ testClearLine
   └─ ESC[K limpa linha

✅ testMultipleLines
   └─ Múltiplas linhas renderizam bem
```

### Resultado esperado:
```
> Task :app:testDebugUnitTest
TerminalEmulatorTest > testSimpleCharacterInput PASSED
TerminalEmulatorTest > testLineFeeds PASSED
TerminalEmulatorTest > testCarriageReturn PASSED
TerminalEmulatorTest > testCursorPosition PASSED
TerminalEmulatorTest > testResetTerminal PASSED
TerminalEmulatorTest > testBackspace PASSED
TerminalEmulatorTest > testScrollBuffer PASSED
TerminalEmulatorTest > testANSIColorSequence PASSED
TerminalEmulatorTest > testClearScreen PASSED
TerminalEmulatorTest > testClearLine PASSED
TerminalEmulatorTest > testMultipleLines PASSED

BUILD SUCCESSFUL
```

---

## 2️⃣ TESTE: Aplicação no Emulador

### Setup:

```bash
# 1. Criar emulador (se não tiver)
# Android Studio > Device Manager > Create device
# Escolha: Pixel 5, API 30+

# 2. Iniciar emulador
# Abre automaticamente ou:
android avd

# 3. Build debug
./gradlew assembleDebug

# 4. Instalar
./gradlew installDebug

# 5. Ou, rodar direto (build + install + run)
./gradlew installDebug
adb shell am start -n com.telnetclient.app/.ui.MainActivity
```

### Fluxo de teste:

**Tela 1: Login**
```
1. Emulador abre
2. Você vê tela com campos:
   - Hostname ou IP
   - Porta
   - Usuário
   - Senha

3. Clique em um campo para testar:
   ✓ Teclado aparece?
   ✓ Caracteres aparecem?
   ✓ Pode apagar (backspace)?
```

**Tela 2: Conectar**
```
1. Preencha com dados de teste:
   Hostname: 192.168.1.100 (seu servidor)
   Porta: 23
   Usuário: seu_usuario
   Senha: sua_senha

2. Toque "Conectar"

3. Validar:
   ✓ Toast "Conectado!" aparece?
   ✓ Transição para TerminalActivity?
   ✓ Tela do servidor aparece?
```

**Tela 3: Terminal**
```
1. Você vê a tela do servidor Telnet

2. Tente:
   ✓ Digitar no campo de entrada
   ✓ Tocar "Enviar"
   ✓ Resposta do servidor aparece?

3. Validar:
   ✓ Caracteres aparecem?
   ✓ Cores aparecem?
   ✓ Navegação funciona?
```

---

## 3️⃣ TESTE: Conectar em Servidor Real (Manual)

### Antes do teste:

Você precisa de um servidor Telnet para testar. Opções:

```
Opção 1: Servidor interno do cliente
└─ Contatar cliente para acesso

Opção 2: Servidor de teste público
└─ towel.blinkenlights.nl (porta 23)

Opção 3: Seu próprio servidor
└─ netcat, vsftpd, ou outro com Telnet
```

### Teste prático:

```
1. Conseguir IP + porta + usuário + senha

2. Testar via command line primeiro:
   
   Windows:
   telnet 192.168.1.100 23
   
   Mac/Linux:
   telnet 192.168.1.100 23
   
   Se conectar, ótimo! Se não, problema é de rede.

3. Se conectou via telnet command line:
   └─ Então vai funcionar no app também

4. Abrir app
   └─ Preencher mesmas informações
   └─ Conectar
   └─ Validar que renderiza igual
```

---

## 4️⃣ TESTE: Validar Funcionamento Específico

### Test Case 1: Conexão Básica

```
Dado: Servidor Telnet rodando em 192.168.1.100:23
Quando: Usuário entra com credenciais corretas
Então: 
  ✅ Conecta com sucesso
  ✅ Toast "Conectado!" aparece
  ✅ Tela do servidor renderiza
```

### Test Case 2: Renderização de Cores

```
Dado: Servidor envia texto com cores ANSI
Quando: App recebe os dados
Então:
  ✅ Cores aparecem corretamente
  ✅ ESC[31m = Vermelho ✓
  ✅ ESC[32m = Verde ✓
  ✅ ESC[33m = Amarelo ✓
  ✅ ESC[34m = Azul ✓
```

### Test Case 3: Envio de Comando

```
Dado: Usuário conectado ao servidor
Quando: Digita comando e toca "Enviar"
Então:
  ✅ Comando é enviado
  ✅ Resposta do servidor aparece
  ✅ Terminal atualiza em tempo real
```

### Test Case 4: Salvamento de Credenciais

```
Dado: Usuário conectou com sucesso
Quando: Fecha o app e reabre
Então:
  ✅ Campos vêm pré-preenchidos
  ✅ Não precisa digitar de novo
  ✅ Senha não aparece por segurança
```

### Test Case 5: Desconexão

```
Dado: Usuário conectado
Quando: Toca "Desconectar"
Então:
  ✅ Conexão fecha
  ✅ Volta para MainActivity
  ✅ Toast "Desconectado" aparece
```

---

## 5️⃣ TESTE: Performance

### Teste de Latência

```
O que medir:
- Tempo entre digitar e ver a resposta
- Esperado: < 1 segundo em rede boa

Como testar:
1. Conectar ao servidor
2. Digitar comando que responde rápido
   Exemplo: "time" ou "date"
3. Ver se resposta aparece em tempo aceitável
```

### Teste de Renderização

```
O que medir:
- Quantas linhas/segundo consegue renderizar

Como testar:
1. Conectar ao servidor
2. Fazer comando que envia muita informação
   Exemplo: "ls -la" em grande pasta
3. Ver se trava ou scrolla suave
```

### Teste de Memória

```
Como testar:
1. Android Studio > Profiler
2. Conectar device
3. Profile a aplicação
4. Ver Memory tab
5. Conexão longa não deve crescer indefinidamente

Esperado:
- Initial: ~50-80 MB
- Com terminal cheio: ~100-150 MB
- Não deve crescer infinitamente
```

---

## 6️⃣ TESTE: Casos de Erro

### Erro 1: IP Inválido

```
Entrada: 999.999.999.999
Esperado:
  ✅ Toast "Erro: Host inválido"
  ✅ Não trava
  ✅ Volta para login
```

### Erro 2: Porta Inválida

```
Entrada: 99999 ou 0
Esperado:
  ✅ Toast "Erro: Porta inválida"
  ✅ Não trava
```

### Erro 3: Conexão Recusada

```
Entrada: IP válido mas servidor offline
Esperado:
  ✅ Toast "Erro: Conexão recusada"
  ✅ Após timeout (< 5s)
  ✅ Volta para login
```

### Erro 4: Credenciais Incorretas

```
Entrada: User/pass corretos
Esperado:
  ✅ Conecta ao servidor
  ✅ Servidor envia "Invalid password"
  ✅ Aparece na tela do terminal
  ✅ Pode tentar novamente
```

### Erro 5: Sem Internet

```
Dado: WiFi desligado
Quando: Tenta conectar
Esperado:
  ✅ Toast "Erro: Sem internet"
  ✅ Falha rápido (< 5s)
  ✅ Volta para login
```

---

## 7️⃣ TESTE: Integração com GitHub Actions

### CI/CD Automático (Futuro)

```
Quando você faz git push:

1. GitHub Actions dispara
2. Faz build automático
3. Roda testes unitários
4. Se falhar, você vê o erro
5. Se passar, aprova merge

Como setup:
1. Criar arquivo: .github/workflows/android.yml
2. Configurar para rodar ./gradlew test
3. Configurar build
```

---

## 🎯 CHECKLIST DE TESTES ANTES DE ENTREGAR

```
✓ Testes unitários passando
  ./gradlew test

✓ Build sem erros
  ./gradlew build

✓ APK instalável
  ./gradlew installDebug

✓ App abre sem crash
  Conectar e desconectar 5x

✓ Conexão Telnet funciona
  Com servidor real do cliente

✓ Terminal renderiza bem
  Cores, caracteres, scroll

✓ Comandos funcionam
  Digitar e receber respostas

✓ Credenciais salvam
  Fecha e reabre app

✓ Sem memory leaks
  Profile > memory tab

✓ Performance OK
  Resposta rápida (< 1s)
```

---

## 📊 RELATÓRIO DE TESTES

### Template para documentar

```
Data: 20/05/2026
Testador: Seu Nome
Device: Emulador Pixel 5, API 30

Testes Executados:
✅ Teste 1: Terminal Emulator - PASSOU
   └─ 11/11 testes unitários
   
✅ Teste 2: Aplicação no Emulador - PASSOU
   └─ Conectou em: [servidor]
   └─ Renderizou cores corretamente
   └─ Envio de comando OK
   
⚠️  Teste 3: Performance - AVISO
   └─ Renderização lenta com muitas linhas
   └─ Sugestão: Otimizar TextView update

❌ Teste 4: Memory - FALHA
   └─ Memória cresce infinitamente
   └─ Sugestão: Limpar scrollBuffer periodicamente

Total: 3 PASSOU, 1 AVISO, 1 FALHA

Próximos passos:
- Corrigir memory leak
- Otimizar rendering
- Testar com mais clientes
```

---

## 🚀 PRÓXIMAS FASES DE TESTE

### Fase 2: Testes com Múltiplos Clientes

```
Testar com:
- 5 clientes diferentes
- 5 servidores diferentes
- Cada um com ERP específico
```

### Fase 3: Testes de Estresse

```
- 100+ horas de conexão contínua
- Reconexão automática
- Falha de rede e recuperação
```

### Fase 4: Testes de Segurança

```
- SQL injection em credenciais
- Buffer overflow
- Criptografia valida
```

---

**Status**: ✅ Pronto para começar a testar!

