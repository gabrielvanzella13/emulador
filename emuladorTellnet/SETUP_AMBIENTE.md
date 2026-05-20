# ⚙️ SETUP AMBIENTE - Como Configurar Seu PC Para Desenvolver

## 🎯 O Que Você Precisa

```
✓ Java JDK 11+
✓ Android Studio (latest)
✓ Android SDK 26+ e 34
✓ Emulador ou Device Android
✓ Git (opcional mas recomendado)
```

---

## 1️⃣ INSTALAR JAVA JDK 11+

### Windows

```bash
# Opção 1: Usar Chocolatey (recomendado)
choco install openjdk11

# Opção 2: Download manual
# Ir em: https://adoptopenjdk.net/
# Download OpenJDK 11 LTS
# Executar installer

# Verificar instalação
java -version
javac -version

# Deve mostrar versão 11 ou maior
```

### Configurar JAVA_HOME (se necessário)

```powershell
# PowerShell como Administrator
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\OpenJDK\openjdk-11.0.x", "Machine")

# Ou manualmente:
# Control Panel > System > Advanced > Environment Variables
# New > Variable name: JAVA_HOME
# Value: C:\Program Files\OpenJDK\openjdk-11.0.x
```

---

## 2️⃣ INSTALAR ANDROID STUDIO

### Download

```
1. Ir em: https://developer.android.com/studio
2. Clicar "Download Android Studio"
3. Aceitar termos
4. Executar installer
5. Seguir wizard (Next > Next > Install)
```

### Configuração Inicial

```
1. Android Studio abre
2. Welcome screen
3. Next > Next > Finish
4. Deixar instalar SDK automaticamente (pode demorar 10-20 min)
5. Aguardar "SDK downloaded successfully"
```

### Verificar Instalação

```
Android Studio > Tools > SDK Manager

Deve mostrar:
✓ Android SDK Platform 34
✓ Android SDK Tools
✓ Android Emulator
✓ Platform Tools
```

---

## 3️⃣ CRIAR EMULADOR (ou usar Device Real)

### Opção A: Emulador no PC

```
1. Android Studio > Tools > Device Manager
2. Clique "Create Device"
3. Escolha "Pixel 5" (recomendado)
4. Escolha "API 30" ou maior
5. Clique "Create"
6. Esperar download (pode ser grande)
7. Clique "Launch"
8. Emulador abre (pode demorar 1-2 min)
```

### Opção B: Device Real

```
1. Conectar Android phone via USB
2. Ativar USB Debugging:
   - Settings > Developer Options > USB Debugging
   - (Se não tiver, Developer Options: Settings > About > Build Number [toque 7x])
3. Android Studio vai detectar
4. Autorizar no phone
5. Android Studio > Run > Select Device > seu phone
```

---

## 4️⃣ CONFIGURAR GRADLE

### Gradle Wrapper (Já Está Configurado!)

```
Você TEM esses arquivos:
✓ gradle/wrapper/gradle-wrapper.jar
✓ gradle/wrapper/gradle-wrapper.properties
✓ gradlew (Linux/Mac)
✓ gradlew.bat (Windows)

Não precisa instalar Gradle separado!
Usar ./gradlew no terminal.
```

### Configurar Variáveis de Ambiente (Opcional)

```powershell
# PowerShell como Administrator
[Environment]::SetEnvironmentVariable("ANDROID_HOME", "C:\Users\SEU_USER\AppData\Local\Android\Sdk", "Machine")
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", "C:\Users\SEU_USER\AppData\Local\Android\Sdk", "Machine")

# Fechar e reabrir PowerShell para ativar
```

---

## 5️⃣ CLONAR/ABRIR PROJETO

### Opção A: Abrir Projeto Existente

```
1. Android Studio > File > Open
2. Navegar até: c:\Users\7700924385\web\trabalho\emuladorTellnet
3. Clique "OK"
4. Deixar Gradle sincronizar (pode demorar 2-5 min)
5. Esperar "Build Successful" no bottom
```

### Opção B: Clonar do Git (Se colocou no GitHub)

```bash
cd c:\
git clone https://github.com/seu_usuario/telnet-android.git
cd telnet-android

# Abrir no Android Studio
# File > Open > selecionar pasta
```

---

## 6️⃣ VERIFICAR TUDO FUNCIONANDO

### Teste 1: Compilar Projeto

```bash
cd c:\Users\7700924385\web\trabalho\emuladorTellnet

# Build
./gradlew build

# Esperado:
# BUILD SUCCESSFUL in 45s
```

### Teste 2: Rodar Testes

```bash
./gradlew test

# Esperado:
# TerminalEmulatorTest > testSimpleCharacterInput PASSED
# ... (11 testes)
# BUILD SUCCESSFUL
```

### Teste 3: Instalar no Emulator

```bash
./gradlew installDebug

# Esperado:
# Installed 'app-debug.apk' on emulator
# BUILD SUCCESSFUL
```

### Teste 4: Rodar App

```bash
./gradlew installDebug

# Depois no Android Studio:
# Run > Run 'app'
# App deve abrir no emulator
```

---

## 7️⃣ SOLUÇÃO DE PROBLEMAS COMUNS

### Problema: "Could not find tools.jar"

```
Solução:
1. Verificar JAVA_HOME está correto
   echo %JAVA_HOME%

2. Deve mostrar: C:\Program Files\OpenJDK\...

3. Se não tiver:
   [Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\...", "Machine")

4. Fechar e reabrir terminal
```

### Problema: "Gradle sync failed"

```
Solução:
1. Android Studio > File > Invalidate Caches
2. Restart
3. Deletar .gradle folder:
   rmdir /s %USERPROFILE%\.gradle

4. Abrir projeto de novo
5. Deixar sincronizar
```

### Problema: "Android SDK not found"

```
Solução:
1. Android Studio > Tools > SDK Manager
2. Instalar:
   ✓ Android SDK Platform 34
   ✓ Android SDK Tools
   ✓ NDK (opcional)

3. Fechar e reabrir projeto
```

### Problema: "Emulator not found"

```
Solução:
1. Android Studio > Tools > Device Manager
2. Create Device
3. Escolhar Pixel 5 + API 30
4. Finish
5. Launch (abre emulator)
6. No Android Studio > Run > Select Device > seu emulator
```

### Problema: "Could not connect to Telnet server"

```
Solução (ao testar):
1. Verificar IP/porta corretos
2. Testar com telnet command:
   telnet IP PORTA

3. Se falhar, problema é de rede
4. Verificar firewall
5. Tentar com servidor público:
   telnet towel.blinkenlights.nl 23
```

---

## 8️⃣ DICAS DE PERFORMANCE

### Android Studio Rápido

```
1. Aumentar RAM alocada:
   Help > Change Memory Settings
   Aumentar para 2048 MB ou mais

2. Aumentar RAM do Emulator:
   Device Manager > seu device > Edit
   RAM: 2048 MB ou mais

3. Enable Gradle Offline:
   File > Settings > Gradle
   Toggle "Offline work"
```

### Terminal Rápido

```powershell
# Usar Windows Terminal em vez de CMD
# Mais rápido, melhor suporte

# Ou usar PowerShell
# Abrir como Administrator:
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

---

## 9️⃣ CONFIGURAR GIT (Recomendado)

### Instalar Git

```bash
# Windows
choco install git

# Ou download em: https://git-scm.com/

# Verificar
git --version
```

### Configurar Git

```bash
git config --global user.name "Seu Nome"
git config --global user.email "seu@email.com"
```

### Inicializar Repositório

```bash
cd c:\Users\7700924385\web\trabalho\emuladorTellnet

git init
git add .
git commit -m "Initial commit: Telnet Android MVP"
git branch -M main

# Se quiser push pro GitHub:
git remote add origin https://github.com/seu_usuario/telnet-android.git
git push -u origin main
```

---

## 🔟 CHECKLIST FINAL

```
✓ Java JDK 11+ instalado
  java -version

✓ Android Studio instalado
  Android Studio > Help > About

✓ Android SDK 34 disponível
  Android Studio > Tools > SDK Manager

✓ Emulator ou Device pronto
  Android Studio > Tools > Device Manager

✓ Projeto abre sem erro
  File > Open > projeto

✓ Gradle build passa
  ./gradlew build

✓ Testes passam
  ./gradlew test

✓ App instala
  ./gradlew installDebug

✓ App abre
  Run > Run 'app'

✓ Conecta em Telnet (com server real)
  Preencher dados e conectar

✓ Terminal renderiza
  Digitar e ver resposta
```

Se tudo ✓, você está pronto!

---

## 📚 RECURSOS ÚTEIS

### Documentação Official
```
Android Developers: https://developer.android.com/
Kotlin Docs: https://kotlinlang.org/docs/
Apache Commons Net: https://commons.apache.org/proper/commons-net/
```

### Tutoriais
```
Android Jetpack: https://developer.android.com/jetpack
MVVM Architecture: https://developer.android.com/jetpack/guide
Coroutines: https://kotlinlang.org/docs/coroutines-overview.html
```

### Ferramentas Úteis
```
ADB (Android Debug Bridge): 
  adb logcat          # Ver logs
  adb shell           # Shell do device
  adb push/pull       # Transferir arquivos

Android Profiler:
  Run > Profile 'app'  # CPU, Memory, Network
```

---

## 🆘 PRECISA DE AJUDA?

### Se falhar no setup:
```
1. Verificar Java:
   java -version
   Deve ser 11+

2. Verificar Android Studio:
   Android Studio > Help > About

3. Verificar SDK:
   Android Studio > Tools > SDK Manager
   Deve ter Platform 34

4. Limpar cache:
   File > Invalidate Caches

5. Rodar com debug:
   ./gradlew build --debug
```

### Se falhar no run:
```
1. Emulator está rodando?
   Android Studio > Device Manager

2. Device está conectado?
   adb devices

3. App instalou?
   adb shell pm list packages | grep telnet

4. Ver erro detalhado:
   adb logcat | grep -i error
```

---

**STATUS**: ✅ Pronto para começar!

Assim que confirmar tudo funcionando, vá ao **COMECANDO_A_DESENVOLVER.md** e comece a testar com seu servidor Telnet! 🚀

