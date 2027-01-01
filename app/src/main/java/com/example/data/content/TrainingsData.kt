package com.example.data.content

import com.example.data.model.SocialScenario
import com.example.data.model.TrainingCategory
import com.example.data.model.TrainingEngine
import com.example.data.model.TrainingItem
import com.example.data.model.TrainingQuizItem
import com.example.data.model.TrainingStep

object TrainingsRepository {
    val all: List<TrainingItem> = listOf(
        // --- PROTOCOLOS PRINCIPAIS (1..9) ---
        TrainingItem(
            id = 1, code = "P1", title = "Delay Instintivo de 1 Segundo",
            shortDesc = "Passo a passo para abrir a janela mínima antes de responder.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 35, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Perceba o estímulo", "Traga à mente uma frase ou situação que costuma provocar reação rápida.", 5),
                TrainingStep("Trave a boca e as mãos", "Mantenha postura imóvel e lábios relaxados durante o ciclo.", 3),
                TrainingStep("Janela de 1 segundo", "Sinta o intervalo silencioso de 1 segundo antes de qualquer movimento.", 2),
                TrainingStep("Avaliação pré-lógica", "Pergunte sem falar: 'Meu corpo está em paz ou em alerta?'", 4),
                TrainingStep("Escolha calibrada", "Execute apenas uma resposta serena e proporcional.", 4)
            )
        ),
        TrainingItem(
            id = 2, code = "P2", title = "Grounding de NCI",
            shortDesc = "Ancoragem corporal para sair da tempestade impulsiva.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 40, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Pés no chão", "Sinta o peso completo das solas dos pés tocando o apoio.", 8),
                TrainingStep("Solte os ombros", "Deixe os ombros descerem lentamente e abra o peito sem rigidez.", 8),
                TrainingStep("Olhar periférico", "Observe três objetos reais ao seu redor sem julgar.", 10),
                TrainingStep("Presença no NCI", "Note a calma voltando ao centro do corpo antes de agir.", 10)
            )
        ),
        TrainingItem(
            id = 3, code = "P3", title = "Pausa com Respiração Guiada",
            shortDesc = "Ciclo cadenciado para desacelerar o sistema reativo.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.BREATHING,
            xpReward = 45, durationLabel = "2 min"
        ),
        TrainingItem(
            id = 4, code = "P4", title = "Leitura do Corpo: Trava / Flui",
            shortDesc = "Checklist prático: se o corpo trava, não decida agora; se flui, siga.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.BODY_CHECKLIST,
            xpReward = 35, durationLabel = "1 min",
            checklistItems = listOf(
                "Peito aberto ou sensação de aperto?",
                "Respiração solta ou curta/presa?",
                "Ombros e maxilar relaxados?",
                "Ritmo interno sereno ou com pressa agitada?",
                "Vontade de decidir agora por alívio imediato?",
                "Sensação silenciosa de que algo não fecha?"
            )
        ),
        TrainingItem(
            id = 5, code = "P5", title = "Freio na Raiva (Anti-explosão)",
            shortDesc = "Contenção rápida do calor emocional antes da fala dura.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 45, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Silêncio imediato", "Interrompa a fala no meio se precisar. Não responda no pico.", 5),
                TrainingStep("Afaste o corpo", "Mude de posição ou dê um passo para trás para quebrar o gatilho.", 6),
                TrainingStep("Solte o ar longo", "Expire devagar como se apagasse uma vela sem fazer força.", 8),
                TrainingStep("Nomeie o impulso", "Reconheça: 'Isso é raiva subindo, não é minha decisão final.'", 6),
                TrainingStep("Fale só se necessário", "Escolha uma frase curta, firme e respeitosa.", 5)
            )
        ),
        TrainingItem(
            id = 6, code = "P6", title = "Reprogramação de Impulsos Agressivos",
            shortDesc = "Protocolo em 5 passos para substituir explosão por firmeza.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 50, durationLabel = "2 min",
            steps = listOf(
                TrainingStep("1. Detectar o gatilho", "Identifique a frase, tom ou gesto que acende a agressividade.", 6),
                TrainingStep("2. Bloquear o reflexo", "Diga mentalmente 'Freio' e mantenha as mãos relaxadas.", 5),
                TrainingStep("3. Descarregar no corpo", "Expire devagar três vezes e solte a tensão do pescoço.", 9),
                TrainingStep("4. Redirecionar a energia", "Troque o ataque pela firmeza objetiva no fato.", 8),
                TrainingStep("5. Validar a vitória", "Reconheça que você manteve o controle mesmo provocado.", 6)
            )
        ),
        TrainingItem(
            id = 7, code = "P7", title = "Coragem no Medo",
            shortDesc = "Protocolo do polo liberador do NCI quando o medo trava a ação.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 45, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Avaliar perigo real", "Há risco físico real agora ou apenas desconforto emocional?", 6),
                TrainingStep("Aceitar o frio na barriga", "O corpo pode tremer um pouco e ainda assim você seguir.", 6),
                TrainingStep("Reduzir ao próximo passo", "Não pense no fim inteiro. Foque apenas nos próximos 10 segundos.", 6),
                TrainingStep("Liberar o movimento", "Inspire firme e dê o primeiro passo calmo.", 5)
            )
        ),
        TrainingItem(
            id = 8, code = "P8", title = "Correção de Decisão Errada (5 passos)",
            shortDesc = "Pare, não conserte com impulso, desacelere, recalcule e só então decida.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 50, durationLabel = "2 min",
            steps = listOf(
                TrainingStep("1. Pare", "Interrompa imediatamente a ação que gerou o erro.", 5),
                TrainingStep("2. Não conserte com mais impulso", "Resista à urgência de 'resolver agora mesmo' no desespero.", 6),
                TrainingStep("3. Desacelere o corpo", "Abaixe os ombros, solte o maxilar e respire lento.", 8),
                TrainingStep("4. Deixe o NCI recalcular", "Fique em silêncio e veja o tamanho real do problema sem drama.", 8),
                TrainingStep("5. Só depois decida", "Escolha o menor passo concreto que repara sem ampliar o erro.", 6)
            )
        ),
        TrainingItem(
            id = 9, code = "P9", title = "Musculação do NCI (2 min)",
            shortDesc = "Prática diária com objeto pequeno para treinar calma motora e foco.",
            category = TrainingCategory.PROTOCOLOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 60, durationLabel = "2 min",
            steps = listOf(
                TrainingStep("Segure um objeto pequeno", "Pode ser uma moeda, caneta ou chave apoiada na palma.", 10),
                TrainingStep("Observe peso e temperatura", "Sem pressa, note cada detalhe físico do objeto.", 35),
                TrainingStep("Mova devagar entre os dedos", "Execute movimentos lentos e contínuos sem deixar cair.", 45),
                TrainingStep("Pouse em silêncio", "Apoie o objeto suavemente e observe a mente mais estável.", 30)
            )
        ),

        // --- JOGOS E PRECISÃO (10..14) ---
        TrainingItem(
            id = 10, code = "J1", title = "Jogo do Palito no Monte de Areia",
            shortDesc = "Retire grãos de precisão sem derrubar o palito central.",
            category = TrainingCategory.JOGOS, engine = TrainingEngine.SANDPILE_GAME,
            xpReward = 55, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 11, code = "J2", title = "Equilíbrio em Um Pé",
            shortDesc = "Sustente estabilidade física usando sensor do celular ou toque firme.",
            category = TrainingCategory.JOGOS, engine = TrainingEngine.BALANCE_STEADY,
            xpReward = 50, durationLabel = "30 s"
        ),
        TrainingItem(
            id = 12, code = "J3", title = "Precisão de Toque Lento",
            shortDesc = "Acompanhe o núcleo dourado sem sair do ritmo controlado.",
            category = TrainingCategory.JOGOS, engine = TrainingEngine.PRECISION_HOLD,
            xpReward = 45, durationLabel = "20 s"
        ),
        TrainingItem(
            id = 13, code = "J4", title = "Perguntas sob Tempo com Calma",
            shortDesc = "Responda corretamente mantendo a serenidade enquanto o relógio corre.",
            category = TrainingCategory.JOGOS, engine = TrainingEngine.CALM_QUIZ_TIMER,
            xpReward = 50, durationLabel = "1 min",
            quizItems = listOf(
                TrainingQuizItem(
                    "Diante de uma provocação rápida, qual camada tende a responder primeiro sem treino?",
                    listOf("Subconsciente impulsivo", "Consciente analítico", "NCI totalmente desenvolvido"),
                    0, "Note a pressa no corpo antes de escolher."
                ),
                TrainingQuizItem(
                    "Qual é a janela crítica descrita no método para interromper o automatismo?",
                    listOf("2 segundos", "15 minutos", "Meio dia"),
                    0, "A pausa curta já quebra o reflexo."
                ),
                TrainingQuizItem(
                    "No checklist Trava/Flui, se o corpo trava sem motivo lógico evidente, você deve:",
                    listOf("Adiar a decisão e investigar", "Decidir correndo", "Ignorar todo sinal físico"),
                    0, "Travar é convite à pausa."
                ),
                TrainingQuizItem(
                    "O que acontece quando tentamos consertar um erro com mais impulso?",
                    listOf("O erro tende a se ampliar", "O problema desaparece", "O NCI fica mais forte"),
                    0, "Pare primeiro, recalcule depois."
                ),
                TrainingQuizItem(
                    "Na teoria de Carlos César Gabriel dos Santos, o NCI é:",
                    listOf("Teoria e método cognitivo", "Espírito ou energia mística", "Medicamento clínico"),
                    0, "Clareza conceitual evita ilusões."
                )
            )
        ),
        TrainingItem(
            id = 14, code = "J5", title = "Foco Inabalável",
            shortDesc = "Mantenha atenção estável ignorando distrações visuais rápidas.",
            category = TrainingCategory.JOGOS, engine = TrainingEngine.PRECISION_HOLD,
            xpReward = 45, durationLabel = "25 s"
        ),

        // --- EXPERIMENTAIS (15..22) ---
        TrainingItem(
            id = 15, code = "E1", title = "Experimento do 1 Segundo",
            shortDesc = "Sinta a diferença real entre reagir imediatamente e pausar 1 segundo.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.REACTION_MS,
            xpReward = 45, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 16, code = "E2", title = "Conflito Interno A/B (5 segundos)",
            shortDesc = "Escolha entre A e B somente após sustentar 5 segundos de silêncio.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.AB_CONFLICT,
            xpReward = 45, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 17, code = "E3", title = "Teste Impulso vs NCI (ms)",
            shortDesc = "Cronômetro em milissegundos medindo disparo impulsivo x toque consciente.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.REACTION_MS,
            xpReward = 55, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 18, code = "E4", title = "Teste Emocional de Controle",
            shortDesc = "Respostas sob estímulo emocional intenso medindo modulação.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.CALM_QUIZ_TIMER,
            xpReward = 45, durationLabel = "1 min",
            quizItems = listOf(
                TrainingQuizItem(
                    "Alguém interrompe sua fala em público rindo do seu argumento. Primeira ação:",
                    listOf("Respirar 2s e retomar o ponto com calma", "Elevar a voz imediatamente", "Ironizar a pessoa"),
                    0, "Sustente o tom grave e pausado."
                ),
                TrainingQuizItem(
                    "Você descobre uma cobrança errada alta à noite. O que fazer agora?",
                    listOf("Anotar o fato e resolver descansado pela manhã", "Escrever uma reclamação agressiva já", "Não dormir ruminando"),
                    0, "Fadiga do NCI distorce julgamentos."
                ),
                TrainingQuizItem(
                    "Um amigo promete algo e cancela na última hora. Resposta regulada:",
                    listOf("Expressar o incômodo com objetividade depois de pausar", "Bloquear sem falar nada", "Fingir que não sentiu e explodir depois"),
                    0, "Clareza supera silêncio rancoroso."
                )
            )
        ),
        TrainingItem(
            id = 19, code = "E5", title = "Teste Social (3 Respostas)",
            shortDesc = "Compare escolhas agressiva, neutra e conciliadora em cenários reais.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.SOCIAL_TEST,
            xpReward = 50, durationLabel = "2 min",
            socialScenarios = listOf(
                SocialScenario(
                    "Um colega afirma diante da equipe que um atraso foi culpa sua, mesmo sendo dividido.",
                    "Você está mentindo e tentando jogar a culpa em mim!",
                    "Prefiro olhar o cronograma juntos depois para ver onde travou.",
                    "Vamos revisar as etapas com calma agora para resolver sem procurar culpados.",
                    "A resposta agressiva ativa defesa mútua; a neutra e a conciliadora preservam autoridade e clareza."
                ),
                SocialScenario(
                    "No grupo da família alguém envia uma mensagem áspera criticando uma decisão sua.",
                    "Você não tem direito de falar assim, cuide da sua vida!",
                    "Recebi sua mensagem. Conversamos pessoalmente amanhã.",
                    "Entendo sua preocupação, mas prefiro conversar com calma sobre isso fora do grupo.",
                    "Tirar o debate do palco público reduz a pressão impulsiva de todos."
                ),
                SocialScenario(
                    "No trânsito, um motorista buzina insistentemente mesmo com o sinal ainda fechado.",
                    "Buzinar de volta e xingar pela janela.",
                    "Ignorar a buzina e manter a atenção no semáforo.",
                    "Soltar o ar, manter a faixa segura e seguir quando abrir.",
                    "No trânsito a janela de 2 segundos protege vidas e evita escalada."
                )
            )
        ),
        TrainingItem(
            id = 20, code = "E6", title = "Teste de Recompensa (Agora x 2 min)",
            shortDesc = "Escolha real entre recompensa imediata menor ou aguardar 2 minutos.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.REWARD_DELAY,
            xpReward = 65, durationLabel = "2 min"
        ),
        TrainingItem(
            id = 21, code = "E7", title = "Autoteste: Corpo ou Emoção Primeiro",
            shortDesc = "Observe qual sinal chega primeiro quando surge pressão.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.SELF_TEST,
            xpReward = 35, durationLabel = "1 min",
            selfTestOptions = "Sinal no corpo (peito, garganta, mãos)" to "Onda emocional (raiva, medo, pressa)",
            selfTestExplanation = "Perceber se o corpo ou a emoção chega primeiro ajuda você a calibrar seu próprio alarme pré-lógico. Registre o que notou no Diário do NCI."
        ),
        TrainingItem(
            id = 22, code = "E8", title = "Autoteste: Cálculo ou Sentimento",
            shortDesc = "Identifique sua porta de entrada preferencial nas decisões difíceis.",
            category = TrainingCategory.EXPERIMENTAIS, engine = TrainingEngine.SELF_TEST,
            xpReward = 35, durationLabel = "1 min",
            selfTestOptions = "Cálculo silencioso e lógico" to "Sentimento / alerta rápido do momento",
            selfTestExplanation = "O NCI maduro não escolhe apenas um lado: ele integra o alerta silencioso com a checagem racional antes da decisão final."
        ),

        // --- PROTOCOLOS CONTRA A FADIGA DO NCI (23..27) ---
        TrainingItem(
            id = 23, code = "F1", title = "Micro-pausas de 1 Segundo",
            shortDesc = "Sequência de micro-pausas para aliviar saturação mental.",
            category = TrainingCategory.ANTIFADIGA, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 30, durationLabel = "30 s",
            steps = listOf(
                TrainingStep("Micro-pausa 1", "Solte o ar e pisque devagar.", 3),
                TrainingStep("Micro-pausa 2", "Desvie o olhar da tela para um ponto distante.", 4),
                TrainingStep("Micro-pausa 3", "Relaxe a língua dentro da boca.", 4),
                TrainingStep("Retomada lúcida", "Volte apenas para uma única tarefa.", 4)
            )
        ),
        TrainingItem(
            id = 24, code = "F2", title = "Organização Mental Rápida",
            shortDesc = "Esvazie o excesso de tarefas abertas na cabeça.",
            category = TrainingCategory.ANTIFADIGA, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 35, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Separe o que é agora", "Escolha apenas 1 ação que realmente precisa acontecer hoje.", 10),
                TrainingStep("Adie o ruído", "Deixe todo o resto estacionado por 1 hora.", 10),
                TrainingStep("Feche abas mentais", "Solte a cobrança de resolver tudo de uma vez.", 10)
            )
        ),
        TrainingItem(
            id = 25, code = "F3", title = "Redução de Estímulos",
            shortDesc = "Desacelere entradas sensoriais para recuperar o freio interno.",
            category = TrainingCategory.ANTIFADIGA, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 35, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Silencie notificações", "Reduza som ou vire a tela por alguns minutos.", 8),
                TrainingStep("Respiração suave", "Deixe o ritmo cair naturalmente.", 12),
                TrainingStep("Silêncio visual", "Mantenha olhar descansado em um ponto neutro.", 15)
            )
        ),
        TrainingItem(
            id = 26, code = "F4", title = "Atenção Focada (Janela 90s)",
            shortDesc = "Sustente atenção contínua em um único ponto por 90 segundos.",
            category = TrainingCategory.ANTIFADIGA, engine = TrainingEngine.BREATHING,
            xpReward = 45, durationLabel = "90 s"
        ),
        TrainingItem(
            id = 27, code = "F5", title = "Reconhecer Gatilhos de Fadiga",
            shortDesc = "Mapeie sinais de que o freio interno está cansado agora.",
            category = TrainingCategory.ANTIFADIGA, engine = TrainingEngine.BODY_CHECKLIST,
            xpReward = 35, durationLabel = "1 min",
            checklistItems = listOf(
                "Irritação com detalhes muito pequenos?",
                "Dificuldade de ler uma frase inteira sem reler?",
                "Vontade de checar o celular a cada minuto?",
                "Sono atrasado ou fome acumulada?",
                "Sensação de pressa mesmo sem urgência real?"
            )
        ),

        // --- TREINOS MOTOR, EMOCIONAL E MENTAL (28..30) ---
        TrainingItem(
            id = 28, code = "T1", title = "Treino Motor do NCI",
            shortDesc = "Programa diário de controle fino, postura e ritmo físico.",
            category = TrainingCategory.MOTOR_EMO_MENTAL, engine = TrainingEngine.SANDPILE_GAME,
            xpReward = 50, durationLabel = "3 min"
        ),
        TrainingItem(
            id = 29, code = "T2", title = "Treino Emocional do NCI",
            shortDesc = "Regulação da temperatura emocional em cenários de atrito.",
            category = TrainingCategory.MOTOR_EMO_MENTAL, engine = TrainingEngine.SOCIAL_TEST,
            xpReward = 50, durationLabel = "3 min",
            socialScenarios = listOf(
                SocialScenario(
                    "Você recebe um comentário injusto enquanto já está cansado.",
                    "Rebater com ironia imediata.",
                    "Agradecer o aviso e responder amanhã com dados.",
                    "Dizer com serenidade que vai analisar o ponto com calma.",
                    "Em cansaço extremo, adiar a resposta é sinal de inteligência."
                )
            )
        ),
        TrainingItem(
            id = 30, code = "T3", title = "Treino Mental do NCI",
            shortDesc = "Clareza analítica após o freio interno sob contagem.",
            category = TrainingCategory.MOTOR_EMO_MENTAL, engine = TrainingEngine.AB_CONFLICT,
            xpReward = 50, durationLabel = "3 min"
        ),

        // --- EXERCÍCIOS 1 A 9 DO MANUSCRITO (31..39) ---
        TrainingItem(
            id = 31, code = "Ex. 1", title = "Pausa antes da Resposta",
            shortDesc = "Exercício 1: segurar 2 segundos antes de dizer sim ou não.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 30, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Ouça por inteiro", "Aguarde a outra pessoa terminar completamente.", 6),
                TrainingStep("Pausa silenciosa", "Conte 1... 2... em silêncio.", 4),
                TrainingStep("Responda limpo", "Formule uma resposta curta e lúcida.", 5)
            )
        ),
        TrainingItem(
            id = 32, code = "Ex. 2", title = "Mapeamento do Alerta Corporal",
            shortDesc = "Exercício 2: localize onde o corpo avisa quando algo incomoda.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.BODY_CHECKLIST,
            xpReward = 30, durationLabel = "1 min",
            checklistItems = listOf(
                "Tensão na testa ou ao redor dos olhos?",
                "Maxilar pressionado?",
                "Nó leve na garganta?",
                "Aperto no centro do peito?",
                "Mãos frias ou inquietas?"
            )
        ),
        TrainingItem(
            id = 33, code = "Ex. 3", title = "Contagem Silenciosa de 2 Segundos",
            shortDesc = "Exercício 3: automatizar o microfreio em qualquer transição.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 30, durationLabel = "30 s",
            steps = listOf(
                TrainingStep("Antes de levantar", "Pause 2 segundos.", 2),
                TrainingStep("Antes de tocar no celular", "Pause 2 segundos.", 2),
                TrainingStep("Antes de responder", "Pause 2 segundos.", 2),
                TrainingStep("Antes de sair", "Respire fundo uma vez.", 4)
            )
        ),
        TrainingItem(
            id = 34, code = "Ex. 4", title = "Desaceleração da Fala",
            shortDesc = "Exercício 4: reduzir 20% a velocidade ao falar em conversas tensas.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.BREATHING,
            xpReward = 35, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 35, code = "Ex. 5", title = "Revisão do Impulso de Compra",
            shortDesc = "Exercício 5: separar necessidade real de alívio imediato.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.AB_CONFLICT,
            xpReward = 35, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 36, code = "Ex. 6", title = "Diálogo Silencioso em 3 Perguntas",
            shortDesc = "Exercício 6: o que sinto, de onde vem, como vejo amanhã.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 35, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Pergunta 1", "O que estou prestes a fazer agora?", 6),
                TrainingStep("Pergunta 2", "Isso nasce do impulso ou de clareza?", 6),
                TrainingStep("Pergunta 3", "Como vou avaliar essa atitude amanhã?", 6)
            )
        ),
        TrainingItem(
            id = 37, code = "Ex. 7", title = "Observação sem Julgamento (60s)",
            shortDesc = "Exercício 7: notar pensamentos passando sem reagir a eles.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 40, durationLabel = "1 min",
            steps = listOf(
                TrainingStep("Postura firme", "Sente-se confortável com a coluna ereta.", 10),
                TrainingStep("Apenas observe", "Deixe cada pensamento surgir e ir embora como nuvem.", 40),
                TrainingStep("Volte ao silêncio", "Finalize com uma respiração calma.", 10)
            )
        ),
        TrainingItem(
            id = 38, code = "Ex. 8", title = "Microfreio em Notificações",
            shortDesc = "Exercício 8: não abrir o primeiro alerta sem checar o corpo.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.REACTION_MS,
            xpReward = 35, durationLabel = "1 min"
        ),
        TrainingItem(
            id = 39, code = "Ex. 9", title = "Recalibração Noturna do Dia",
            shortDesc = "Exercício 9: revisar um acerto e um ajuste para amanhã.",
            category = TrainingCategory.EXERCICIOS, engine = TrainingEngine.COUNTDOWN_STEPS,
            xpReward = 40, durationLabel = "2 min",
            steps = listOf(
                TrainingStep("Um freio bem-sucedido", "Lembre um momento em que você segurou o impulso hoje.", 15),
                TrainingStep("Um ponto de ajuste", "Onde a pressa venceu? Apenas observe sem culpa.", 15),
                TrainingStep("Compromisso de amanhã", "Escolha um único gatilho para pausar amanhã.", 15)
            )
        )
    )
}
