# NCI — Núcleo de Consciência Interna

Aplicativo Android nativo **100% gratuito, sem login, sem servidor, sem anúncios e sem compras no aplicativo**, desenvolvido a partir da teoria e do método autoral de **Carlos César Gabriel dos Santos**.

> **Aviso importante:** O nome exato da teoria é **Núcleo de Consciência Interna** (NCI é apenas a abreviação). Trata-se de teoria e método autoral apresentado com finalidade educativa e de auto-observação. **Não constitui ciência comprovada nem tratamento médico.**

## O que o aplicativo inclui

- **Tela Inicial (Início):** Diagrama vivo interativo das três camadas (Impulso, **NCI em dourado** e Consciente), nível e XP de força do NCI, sequência de dias, prática do dia e gráfico de evolução dos últimos 7 dias.
- **56 Lições com Busca:** Abertura, Capítulos 1 a 40, as 8 Áreas da Vida (Emoções, Relacionamentos, Trabalho, Aprendizado, Criatividade, Saúde Mental, Vida Social e Evolução Pessoal), Conclusão Geral (as 6 ações do NCI), Capítulo Extra (Estruturas do Cérebro) e os 5 Blocos Finais.
- **39 Treinos e Testes Jogáveis com Registro Real:** Delay instintivo de 1s, Grounding, Respiração guiada, Checklist Trava/Flui, Freio na raiva e reprogramação em 5 passos, Coragem no medo, Correção de decisão errada em 5 passos, Musculação do NCI (2 min), Jogo do Palito no Monte de Areia, Equilíbrio em um pé, Precisão de toque lento, Perguntas sob tempo, Cronômetro em milissegundos (Impulso vs NCI), Conflito interno A/B (5s), Teste Social, Teste de Recompensa (agora vs 2 min), Autotestes, Protocolos contra a fadiga, Treinos motor/emocional/mental e Exercícios 1 a 9.
- **Registro Automático e Análise do Estado do NCI:** Cada treino salva data, hora e resposta real (tempo em ms, delay respeitado ou impulso antecipado, precisão no palito/jogos, resposta agressiva/neutra/conciliadora, recompensa imediata vs 2 minutos, leitura trava/flui, segurou ou explodiu na raiva, agiu ou travou na coragem, 5 passos da correção). O app calcula o estado real por função (**Freio**, **Coragem**, **Leitura do Corpo**, **Correção de Decisão** e **Controle Emocional**) e no geral, na escala **Fraco → Irregular → Controlado → Forte → Perfeição** (ligada a **NCI-0 a NCI-5**). XP continua existindo apenas como motivação — o estado é definido exclusivamente pelo desempenho real registrado.
- **Diagnóstico de Fadiga e Histórico Completo:** Quedas de desempenho ou oscilações elevadas apontam possível fadiga do NCI e sugerem os protocolos de recuperação (F1–F5). O histórico pode ser filtrado por treino, por função do NCI e por período (Hoje, 7 dias, 30 dias, Tudo), além de gráficos diários/semanais e comparação entre períodos (incluindo Semana 1 × Semana 4 do Programa de 30 Dias).
- **18 Simulações Jogáveis:** Os 10 exemplos reais do cotidiano do manuscrito + 8 situações do dia a dia, mostrando consequências por camada (Impulso, NCI e Consciente).
- **Programa de Treinamento de 30 Dias:** Fases de 1–7 (pausa 3s), 8–15 (respiração em conflito), 16–22 (resistir ao prazer imediato) e 23–30 (diálogos reais), com ficha completa e comparação **Semana 1 × Semana 4**.
- **Escala NCI-0 a NCI-5:** Autodiagnóstico medindo Velocidade, Precisão e Controle.
- **Diário do NCI:** Registro de situações, sinais do corpo, ações tomadas, desfechos e análise de padrão de sinais ao longo do tempo.
- **A Obra:** Registro da teoria, Hipóteses H1 a H5, Resumo do Artigo Científico, Protocolo Experimental, Resumo Técnico, Divergências internas do manuscrito registradas com honestidade e modelo de e-mail para universidades copiável (sem expor dados pessoais de contato ou documento).
- **Armazenamento 100% Local:** Tudo salvo exclusivamente no celular via SQLite (Room Database). Sons suaves sintetizados offline.

---

## Como baixar pelo GitHub e compilar sem pagar nada

### Opção 1 — Compilar direto pelo celular com Termux (gratuito)

1. Instale o **Termux** (via F-Droid oficial).
2. Atualize os pacotes e instale Java 17/21, Git e wget:
   ```bash
   pkg update && pkg upgrade -y
   pkg install git openjdk-17 wget unzip -y
   ```
3. Baixe o repositório do GitHub:
   ```bash
   git clone https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git
   cd SEU_REPOSITORIO
   ```
4. Instale as ferramentas de linha de comando do Android SDK (gratuito):
   ```bash
   mkdir -p $HOME/android-sdk/cmdline-tools
   cd $HOME/android-sdk/cmdline-tools
   wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
   unzip commandlinetools-linux-*.zip
   mv cmdline-tools latest
   ```
5. Configure as variáveis de ambiente no `~/.bashrc`:
   ```bash
   export ANDROID_SDK_ROOT=$HOME/android-sdk
   export PATH=$PATH:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools
   ```
6. Aceite as licenças e instale a plataforma e build-tools:
   ```bash
   yes | sdkmanager --licenses
   sdkmanager "platforms;android-37" "build-tools;36.0.0"
   ```
7. Volte à pasta do projeto e gere o APK de teste (gratuito):
   ```bash
   chmod +x gradlew
   ./gradlew assembleDebug
   ```
   O APK será gerado em:
   `app/build/outputs/apk/debug/app-debug.apk`

### Opção 2 — Compilar gratuitamente na nuvem pelo GitHub Actions

Se o celular tiver pouca memória RAM para rodar Gradle localmente, você pode compilar sem pagar nada usando **GitHub Actions** (cota gratuita):

Crie o arquivo `.github/workflows/android.yml` no repositório:
```yaml
name: Build NCI APK
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'
      - name: Build Debug APK
        run: chmod +x gradlew && ./gradlew assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: NCI-app-debug
          path: app/build/outputs/apk/debug/app-debug.apk
```
Depois, baixe o APK pronto diretamente na aba **Actions** do GitHub e instale no Android.

### Como testar localmente (JVM / Robolectric)

```bash
./gradlew :app:testDebugUnitTest
```

---

**Autoria da teoria e do método:** Carlos César Gabriel dos Santos  
**Teoria:** Núcleo de Consciência Interna (NCI)
