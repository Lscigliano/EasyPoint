# Zé Point

Aplicativo Android para registro de ponto pessoal — rápido, sem propagandas e sempre disponível. (Antes chamado Easy Point e, originalmente, PontoZF; o identificador interno `com.pontozf` foi mantido para as atualizações preservarem os dados.)

📥 **Download da versão mais recente:** [Releases](https://github.com/Lscigliano/EasyPoint/releases) — baixe o `.apk` no celular, toque no arquivo e instale. Atualizações instalam por cima sem perder o histórico.

## Funcionalidades

### Registro de ponto (aba Hoje)
- **Painel do dia**: chip de situação com cor semântica (verde "Trabalhando desde 08:01", âmbar "Em intervalo", azul "Jornada concluída" — vale também para saída batida até **10 minutos antes** do fim da jornada do dia, dentro da tolerância; cinza "Hoje é folga" nos dias de folga do horário de trabalho; cinza "Dia encerrado às 15:45" quando os 4 pontos foram batidos com saída antes de completar a jornada) e três cartões de resumo — **Trabalhado**, **Restante** (ou **Hora extra**, a partir de **10 minutos além** da jornada do dia, contada inteira: num dia que termina 17:30, sair 17:39 não dá hora extra e sair 17:45 dá 15 min; na folga, tudo é hora extra) e **Fim previsto** — atualizados ao vivo.
- **Registrar Ponto com um toque**: botão em destaque com ícone (que vira uma digital quando a biometria está ativa); grava exatamente a hora atual do celular.
- **Confirmação por digital (opcional)**: com a opção ativa (aba Ajustes), o leitor de digital aparece na tela e o ponto só é gravado após reconhecer a digital. Se o aparelho não tiver biometria disponível, o registro é liberado normalmente.
- **Bloqueio de retorno de intervalo**: o retorno do almoço exige no mínimo **1 hora e 1 minuto** de descanso (saiu 12:00 → só volta a partir de 13:01). Antes disso o registro é bloqueado, sem exceção — o app informa o horário liberado. O mínimo de 1h01 vale mesmo para quem configura intervalo de 1h15 ou 1h30 (menos de 1 hora de descanso gera problema trabalhista).
- **Limite de 4 pontos por dia**: Entrada, Saída almoço, Retorno almoço e Saída — bater um 5º ponto é bloqueado. Saída registrada 10 minutos ou mais depois do horário previsto já conta como **hora extra** automaticamente, sem reabrir a previsão da jornada.
- **Proteção contra toque duplo**: registros com menos de 1 minuto de diferença são bloqueados — inclusive dois toques praticamente simultâneos, que antes podiam gravar dois pontos.
- **Relógio ao vivo** com data por extenso em português.

### Linha do tempo do dia (aba Hoje)
- Pontos do dia exibidos como **linha do tempo vertical**: entrada (seta verde) e saída (seta vermelha) como nós, com o último ponto batido destacado por um anel azul.
- **Duração de cada trecho** entre os nós: "Turno de 04h 00m", "Intervalo de 01h 00m".
- **Previsões em cinza** do restante da jornada, contadas **pela duração a partir dos pontos batidos**: o turno da manhã e a jornada vêm do **horário de trabalho** do dia (Ajustes) e o intervalo vem da opção "Ajuste de intervalo". Ex.: dia de 8h30 (07:45–12:00–13:15–17:30) com intervalo de 1h15, entrou 07:50 → saída para o almoço 12:05, retorno 13:20, fim 17:35. Na folga não há previsões:
  - Bateu só a entrada → previsão de saída para o intervalo, de retorno e de fim da jornada;
  - No intervalo → previsão de retorno e de fim da jornada. Se o intervalo passar do configurado, a previsão de retorno vira o horário atual ("se voltar agora") e o fim previsto anda junto com o relógio, em vez de ficar no passado;
  - Voltou do intervalo → previsão de fim da jornada;
  - Completou a jornada do dia → sem previsões. Há **tolerância de 10 minutos na saída**: quem bate a saída faltando até 10 minutos para a jornada do dia (ex.: a partir de 8h20 trabalhadas num dia de 8h30) tem a jornada considerada completa (sem previsão de novo intervalo, "Restante" zerado e sem aviso de fim). As previsões continuam mirando a jornada inteira.
  - Bateu os 4 pontos saindo antes de completar a jornada (ex.: saída autorizada) → dia encerrado: sem previsões, sem "Fim previsto" e sem avisos de saída; o "Restante" mostra quanto faltou.
- **Total trabalhado no dia** somado automaticamente (pares entrada/saída), atualizado ao vivo nos cartões de resumo.
- A linha do tempo é **somente leitura** — correções de horário são feitas exclusivamente em Ajustes → Ajustar pontos do dia.

### Histórico (aba Histórico)
- **Semana atual** no topo: total de horas trabalhadas de segunda a domingo (inclui o turno em andamento hoje, atualizado ao vivo), com barra de progresso até a meta da semana — a soma das jornadas do horário de trabalho (**42h** no padrão) — e a **hora extra da semana**: a soma da hora extra de cada dia, com a mesma tolerância de 10 minutos da aba Hoje.
- Todos os registros **agrupados por mês**, do mais recente ao mais antigo — meses sem nenhum ponto não aparecem (ex.: férias).
- **Total de horas por mês** e **por dia**, com os horários batidos de cada dia.
- **Excluir dia**: a lixeira em cada dia apaga todos os pontos daquele dia, com confirmação (ex.: ponto batido sem querer numa folga). Se for hoje, os avisos do dia são cancelados.
- **Exportar mês**: ícone de compartilhar ao lado de cada mês gera um texto com os registros dia a dia e os totais, enviável por WhatsApp, e-mail ou salvo em arquivo.

### Ajustes (aba Ajustes)
- **Ajustar pontos do dia**: escolha o dia no calendário e corrija os **4 períodos fixos** — Entrada, Saída almoço, Retorno almoço e Saída trabalho — com horários digitados pelo teclado. Os campos vêm pré-preenchidos com o que já foi batido; a tela valida ordem crescente, preenchimento sem pular períodos e impede horários no futuro. É a válvula de escape para os bloqueios automáticos.
- **Confirmação por digital**: liga/desliga a exigência de biometria no registro.
- **Horário de trabalho**: os 4 horários (Entrada, Saída almoço, Retorno almoço, Saída) de cada dia da semana, ou **folga**. Padrão: **segunda a quinta 07:45–12:00–13:15–17:30 (8h30)** e **sexta 07:45–12:00–13:15–17:00 (8h)**, sábado e domingo de folga — **42h por semana**. Toque num dia para alterar; "Restaurar padrão" desfaz a personalização. Define a jornada de cada dia (previsões, "Restante", "Hora extra", aviso de fim e meta da semana). Quem nunca personalizou segue o padrão do app — se ele mudar numa versão nova, todos que não personalizaram passam a usar o novo.
- **Ajuste de intervalo**: escolha a duração do seu almoço — **1 hora** (retorno liberado a partir de 1h01), **1 hora e 15 minutos** (padrão, o almoço do horário padrão) ou **1 hora e 30 minutos** (nesses dois, pode voltar antes se quiser, nunca antes de 1h01). Quem já tinha escolhido uma opção antes da 1.12 mantém a sua. A opção muda as previsões da linha do tempo, o "Fim previsto" e os avisos "Hora de voltar!" e "Hora de ir embora!" — trocar no meio do dia realinha os lembretes na hora.
- **Aparência**: tema claro, escuro ou seguir o sistema.
- **Sobre**: versão instalada, desenvolvedores (Leonardo Scigliano e Eduardo Balistieri) e atalho para o projeto no GitHub.
- **Histórico de erros**: todo travamento fica gravado no aparelho com **data e hora** (arquivo `historico-erros.txt` na área interna do app); a tela mostra os registros e permite compartilhá-los. Além disso, na abertura seguinte a um travamento o app exibe o relatório completo com botão de compartilhar.

### Datas comemorativas
- Na semana que antecede o **Natal** (18 a 25/12), o **Halloween** (24 a 31/10) e a **Páscoa** (do Domingo de Ramos ao Domingo de Páscoa, calculado a cada ano), o app ganha estilo próprio: cores da festa (vermelho e verde; abóbora e roxo; lilás e rosa — no tema claro e no escuro), emoji no título e na mensagem "Ponto registrado!", contagem regressiva abaixo do relógio ("🎄 Faltam 3 dias para o Natal", "🎅 Feliz Natal!" no dia) e emojis flutuando atrás da aba Hoje (neve caindo, morcegos e fantasmas subindo, ovos e flores caindo).
- A animação não intercepta toques e some quando o Android está com "Remover animações" ligado. O verde de "trabalhando" e o vermelho de saída mantêm o significado em todas as festas.

### Geral
- **Lembrete de fim do intervalo**: ao bater a saída para o almoço, o app agenda uma notificação no celular para 1 minuto antes do fim do intervalo configurado (1h, 1h15 ou 1h30) — "Hora de voltar!", informando o horário do retorno. Ajustes manuais do dia de hoje realinham o lembrete: lançar a saída para o almoço esquecida agenda o aviso, e apagar um 2º ponto batido por engano cancela o que tinha ficado. Ao bater o retorno, o aviso que estiver na barra de notificações some.
- **Aviso de fim da jornada**: quando chega a previsão de fim (jornada do dia completa), o celular vibra e notifica — "Hora de ir embora! 🏠", com a jornada do dia no texto (ex.: "Sua jornada de 8h30 está completa"). O aviso se realinha a cada ponto batido e a ajustes manuais do dia.
- **Aviso de saída liberada**: **10 minutos antes** da previsão de fim, o celular notifica "Já pode sair! ⏱️" — a partir daí, bater a saída já conta como jornada completa pela tolerância. Quem sai nesse momento não recebe mais o "Hora de ir embora!"; quem fica recebe o aviso do fim, que substitui o anterior. Também se realinha a cada ponto batido, a ajustes manuais do dia e a mudanças de intervalo ou horário de trabalho. Ao bater a saída que fecha o dia, o aviso que estiver na barra de notificações some.
- **Aviso de atualização**: ao voltar ao app, ele consulta as releases do GitHub; se houver versão mais nova, oferece o download na hora — e **fecha o app sozinho** ao baixar, para a instalação acontecer com segurança.
- **Atualização obrigatória**: se a release mais recente declarar `minVersao: X.Y` na descrição, quem estiver abaixo dessa versão vê o aviso **sem o botão "Depois"** — só continua usando o app depois de atualizar. O Android, por sua vez, bloqueia downgrades nativamente (o `versionCode` cresce a cada release).
- **Dados 100% locais**: os registros ficam salvos no aparelho (banco SQLite via Room) e funcionam offline — internet é usada só para checar atualização.
- Preferências (tema, biometria, intervalo e horário de trabalho) persistidas entre sessões.

## Histórico de versões

| Versão | Novidades |
|---|---|
| **1.13.1** | **Excluir dia** no Histórico (lixeira com confirmação); a semana atual mostra a **hora extra da semana** pela regra de cada dia, no lugar de "acima da meta"; os avisos que perderam o sentido somem da barra de notificações ("Hora de voltar!" ao bater o retorno, "Já pode sair!"/"Hora de ir embora!" ao bater a saída); corrige dois toques quase simultâneos gravando dois pontos |
| **1.13** | **Datas comemorativas**: cores, textos e animação próprios na semana do Natal, do Halloween e da Páscoa; **hora extra com tolerância** — só conta a partir de 10 minutos além da jornada do dia e, daí em diante, inteira (fim 17:30: sair 17:39 não dá hora extra, sair 17:45 dá 15 min); textos repetidos removidos (descrição das opções de intervalo, versão duplicada e "Jornada configurada" no Sobre, aviso de dia sem pontos na aba Hoje) e explicação da tolerância no cartão do horário de trabalho |
| **1.12.1** | Aviso **"Já pode sair!"** 10 minutos antes do fim da jornada, quando a saída já conta como completa pela tolerância; o "Hora de ir embora!" continua no fim e substitui o aviso de quem não saiu. Corrige a saída antecipada (4º ponto antes de completar a jornada): o app tratava como intervalo — previa um retorno impossível, mostrava "Em intervalo" e mandava "Hora de ir embora!" para quem já tinha saído; agora o dia fica **encerrado**. O ajuste manual de hoje passa a realinhar também o "Hora de voltar!". Com o intervalo passando do configurado, a previsão de retorno e o "Fim previsto" andam com o relógio em vez de ficarem no passado |
| **1.12** | **Horário de trabalho configurável** por dia da semana — padrão seg–qui 07:45–17:30 (8h30) e sex 07:45–17:00 (8h), 42h na semana — no lugar da jornada fixa de 8h48; renomeado de Easy Point para **Zé Point** (nome visível; repositório e identificador `com.pontozf` mantidos); opção de intervalo de **1h15**, agora o padrão; **tolerância de 10 minutos na saída** — saída batida até 10 min antes do fim da jornada conta como jornada completa; contagem de horas da **semana atual** no Histórico; Eduardo Balistieri nos desenvolvedores |
| **1.11** | Corrige a linha do tempo esticando ao bater um 5º ponto após a saída: agora o dia é limitado a 4 pontos (Entrada, Saída almoço, Retorno almoço, Saída), e o cartão **Hora extra** mostra quanto passou das 8h48 |
| **1.10** | Ajuste de intervalo nos Ajustes: 1h (padrão) ou 1h30 — previsões, "Fim previsto" e lembretes acompanham a escolha; o mínimo legal de 1h01 continua bloqueando nos dois modos |
| **1.9** | Renomeado de PontoZF para **Easy Point** (nome visível e repositório; identificador `com.pontozf` mantido) |
| **1.8.2** | Atualização obrigatória via marcador `minVersao:` na release; releases antigas marcadas como pré-release no GitHub |
| **1.8.1** | Correção do crash de alarme exato no Android 14+ (USE_EXACT_ALARM + fallback aproximado); histórico de erros permanente com data/hora em Ajustes |
| **1.8** | Aviso "Hora de ir embora!" com vibração na previsão de fim da jornada; linha do tempo somente leitura (correções só em Ajustes); paleta de cores refinada |
| **1.7** | Visual profissional: painel do dia (chip de status + cartões Trabalhado/Restante/Fim previsto), botão de registro redesenhado, verde/âmbar semânticos, contagem de dias no Histórico e ícones tonais nos Ajustes |
| **1.6** | Ajuste do dia pelos 4 períodos fixos (Entrada, Saída almoço, Retorno almoço, Saída trabalho) com validação; app fecha sozinho ao baixar atualização |
| **1.5.6** | Horário do registro manual digitado pelo teclado (TimeInput); linha "Jornada configurada" na seção Sobre |
| **1.5.5** | Correção definitiva do travamento na abertura: fragment 1.8.4 forçado (o 1.2.5 da lib de biometria quebrava o pedido de permissão de notificações) |
| **1.5.4** | Relatório de travamento: se o app fechar sozinho, a próxima abertura mostra o erro com botão de compartilhar |
| **1.5.3** | Correção de fechamento na abertura (crash da 1.5.2 no Samsung); checagem de atualização movida para onResume |
| **1.5.2** | Verificação de atualização a cada retorno ao app (não só na primeira abertura) |
| **1.5.1** | Seção Sobre nos Ajustes: versão instalada, desenvolvedor e link do GitHub |
| **1.5** | Aviso de nova versão (checagem no GitHub ao abrir); notificação "Hora de voltar!" 1h após a saída para o almoço |
| **1.4.1** | Jornada corrigida para 8h48 e intervalo mínimo para 1h01 |
| **1.4** | Aba Ajustes com registro manual (data/hora); bloqueio rígido do retorno de intervalo; leitor de digital sempre visível ao registrar |
| **1.3** | Confirmação por digital no registro; exportação do histórico por mês; build movido para fora do OneDrive |
| **1.2** | Linha do tempo do dia na aba Hoje, com previsões de intervalo e fim de jornada |
| **1.1** | Aba Histórico com pontos agrupados por mês e navegação inferior (Hoje / Histórico) |
| **1.0** | Registro de ponto, aviso de intervalo curto (CLT), proteção contra toque duplo, total do dia, temas |

## Tecnologias

- Kotlin + Jetpack Compose (Material 3)
- Room (banco de dados local SQLite)
- DataStore (preferências: tema, biometria, duração do intervalo e horário de trabalho)
- AndroidX Biometric (confirmação por digital)
- Android 8.0+ (minSdk 26)

## Como compilar

1. Instale o [Android Studio](https://developer.android.com/studio) (ele instala o JDK e o Android SDK automaticamente).
2. Abra o Android Studio → **Open** → selecione esta pasta do projeto.
3. Aguarde a sincronização do Gradle (primeira vez demora alguns minutos).
4. Conecte o celular com **Depuração USB** ativada (ou use um emulador) e clique em **Run ▶**.

Para gerar um APK instalável: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.

> **Onde o APK é gerado:** a pasta de build fica **fora do projeto**, em
> `%LOCALAPPDATA%\PontoZF-build\app\outputs\apk\debug\app-debug.apk`
> (o projeto mora no OneDrive, que travava os arquivos temporários do build —
> ver `build.gradle.kts`). O script de build também deixa uma cópia
> `EasyPoint.apk` na raiz do projeto.

### Compilando pela linha de comando (máquina com Sophos/antivírus corporativo)

Antivírus corporativos podem travar o cache do Gradle durante o build
(erro "Could not move temporary workspace"). Use o script que contorna isso:

```bash
./compilar-apk.sh   # no Git Bash, dentro da pasta do projeto
```

Ele repete o build completando manualmente as movimentações de cache que o
antivírus impediu, até o APK sair. Outras particularidades desta configuração:

- `android.overridePathCheck=true` no `gradle.properties`: necessário porque o
  caminho do projeto contém acentos ("Área de Trabalho").
- Se o caminho com acentos causar problemas, compile por uma *junction* sem
  acentos: `mklink /J C:\Users\SEU_USUARIO\PontoZF "caminho\real\do\projeto"`.
- O `local.properties` (não versionado) deve apontar para o SDK com barras
  normais, ex.: `sdk.dir=C:/Users/SEU_USUARIO/AppData/Local/Android/Sdk`.

## Recuperação em outro computador

O repositório contém tudo para recompilar o app do zero (código, wrapper do
Gradle e script de build). O único arquivo externo é a **chave de assinatura**
(`C:\Users\<usuário>\.android\debug.keystore`): sem ela, o APK gerado num PC
novo não instala por cima do app já existente no celular (seria preciso
desinstalar, perdendo o histórico). Mantenha um backup da chave e copie-a de
volta para `.android\` no computador novo antes de compilar.

## Estrutura do projeto

```
app/src/main/java/com/pontozf/
├── MainActivity.kt          # Ponto de entrada, aplica o tema, autenticação por digital
├── PontoViewModel.kt        # Regras de negócio (registro, bloqueios, checagem de atualização)
├── HorarioTrabalho.kt       # Horário de trabalho por dia da semana (padrão e personalizado)
├── LembreteReceiver.kt      # Alarme + notificação de fim do intervalo
├── data/
│   ├── Ponto.kt             # Entidade (id + timestamp)
│   ├── PontoDao.kt          # Consultas ao banco
│   └── PontoDatabase.kt     # Configuração do Room
└── ui/
    ├── TelaPrincipal.kt     # Abas Hoje/Histórico/Ajustes, relógio, botão de registro, diálogos
    ├── LinhaDoTempo.kt      # Linha do tempo do dia (nós, trechos e previsões)
    ├── TelaHistorico.kt     # Histórico por mês + exportação
    ├── TelaAjustes.kt       # Registro manual, biometria, horário de trabalho, intervalo e tema
    ├── Comum.kt             # Formatadores e cálculo de horas compartilhados
    ├── Festas.kt            # Datas comemorativas: período, textos e animação
    └── theme/               # Cores azul/branco + tema escuro
```
