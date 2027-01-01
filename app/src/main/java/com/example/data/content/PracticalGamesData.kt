package com.example.data.content

import com.example.data.model.AgeGroup
import com.example.data.model.GameChoiceOption
import com.example.data.model.GameScenario
import com.example.data.model.NciFunction
import com.example.data.model.PracticalGameCategory
import com.example.data.model.PracticalGameItem
import com.example.data.model.TrainingItem

/**
 * Adapta os 39 treinos originais para as três faixas etárias sem alterar o catálogo completo adulto.
 */
object AgeTrainingAdapter {

    // Infância: somente brincadeiras, corpo, respiração, pausa, equilíbrio e espera.
    // Sem teste social pesado (19) e sem conteúdo adulto (6, 8, 22, 35, 38, 39 etc.).
    val infanciaIds = setOf(1, 2, 3, 4, 10, 11, 12, 14, 15, 20, 23, 28, 33)

    // Adolescência: foco em impulso forte, raiva, redes sociais, escola, amigos, coragem e leitura do corpo.
    val adolescenciaIds = setOf(
        1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 13, 14, 15, 16, 17,
        19, 20, 21, 23, 25, 26, 28, 29, 31, 32, 33, 34, 37, 38
    )

    fun trainingIdsFor(ageGroup: AgeGroup): Set<Int> = when (ageGroup) {
        AgeGroup.INFANCIA -> infanciaIds
        AgeGroup.ADOLESCENCIA -> adolescenciaIds
        AgeGroup.ADULTO -> TrainingsRepository.all.map { it.id }.toSet()
    }

    fun trainingsFor(ageGroup: AgeGroup): List<TrainingItem> {
        val allowed = trainingIdsFor(ageGroup)
        return TrainingsRepository.all
            .filter { it.id in allowed }
            .map { adapt(it, ageGroup) }
    }

    fun adapt(item: TrainingItem, ageGroup: AgeGroup): TrainingItem = when (ageGroup) {
        AgeGroup.INFANCIA -> adaptForChild(item)
        AgeGroup.ADOLESCENCIA -> adaptForTeen(item)
        AgeGroup.ADULTO -> item
    }

    private fun adaptForChild(item: TrainingItem): TrainingItem = when (item.id) {
        1 -> item.copy(
            title = "Brincadeira de Contar 1 Segundo",
            shortDesc = "Antes de pegar ou falar rápido, dê uma piscada e conte 1 devagar."
        )
        2 -> item.copy(
            title = "Sentir os Pés no Chão",
            shortDesc = "Grounding simples: sinta os pés, as mãos e olhe 3 cores bonitas ao redor."
        )
        3 -> item.copy(
            title = "Respirar como Balão",
            shortDesc = "Puxe o ar enchendo a barriga e solte bem devagar para ficar calmo."
        )
        4 -> item.copy(
            title = "Corpo Travou ou Fluiu?",
            shortDesc = "Brincadeira de detetive: descubra se a barriga aperta (trava) ou fica leve (flui)."
        )
        10 -> item.copy(
            title = "Palito na Areia (Calma)",
            shortDesc = "Tire a areia com muito cuidado para o palito continuar de pé."
        )
        11 -> item.copy(
            title = "Equilíbrio de Flamingo",
            shortDesc = "Fique firme em um pé só e segure a atenção sem pressa."
        )
        12 -> item.copy(
            title = "Toque Bem Devagarinho",
            shortDesc = "Acerte o alvo devagar e com carinho, sem sair tocando tudo."
        )
        14 -> item.copy(
            title = "Olhar de Lupa (Foco)",
            shortDesc = "Escolha um objeto ou desenho e observe com calma sem se distrair."
        )
        15 -> item.copy(
            title = "Estátua de 1 Segundo",
            shortDesc = "Pare como estátua por um instante antes de mexer ou responder."
        )
        20 -> item.copy(
            title = "Esperar o Prêmio Maior",
            shortDesc = "Você prefere um pouquinho agora ou esperar um pouco para ganhar mais?"
        )
        23 -> item.copy(
            title = "Pausinhas Divertidas",
            shortDesc = "Pequenas paradas de 1 segundo para o cérebro descansar brincando."
        )
        28 -> item.copy(
            title = "Movimento Lento de Tartaruga",
            shortDesc = "Faça um gesto devagarzinho para treinar a mão e o corpo a obedecerem."
        )
        33 -> item.copy(
            title = "Contar até 2 no Silêncio",
            shortDesc = "Conte 1... 2 na cabeça antes de pular ou responder."
        )
        else -> item
    }

    private fun adaptForTeen(item: TrainingItem): TrainingItem = when (item.id) {
        1 -> item.copy(shortDesc = "Segure 1 segundo antes de mandar mensagem, comentar ou retrucar na escola.")
        3 -> item.copy(shortDesc = "Respiração guiada para baixar a adrenalina em discussão ou prova.")
        4 -> item.copy(shortDesc = "Identifique aperto no peito/garganta (Trava) ou leveza (Flui) diante do grupo.")
        5 -> item.copy(shortDesc = "Freio na raiva e anti-explosão para brigas, provocações e redes sociais.")
        7 -> item.copy(shortDesc = "Agir mesmo com frio na barriga: falar na aula, dizer não ou se posicionar.")
        8 -> item.copy(shortDesc = "Os 5 passos para corrigir uma escolha ruim sem entrar em briga ou drama.")
        15 -> item.copy(shortDesc = "Janela de 1s antes de reagir a indireta, zoação ou pressão dos amigos.")
        19 -> item.copy(shortDesc = "Teste social com escola, amigos e redes: agressiva, neutra ou conciliadora.")
        20 -> item.copy(shortDesc = "Recompensa imediata (rolar feed/impulso) vs esperar 2 min para ganhar mais.")
        29 -> item.copy(shortDesc = "Treino emocional para segurar o sangue quente diante de provocação.")
        38 -> item.copy(shortDesc = "Microfreio antes de abrir notificação ou responder comentário quente.")
        else -> item
    }
}

object PracticalGamesRepository {

    val all: List<PracticalGameItem> = listOf(
        // ==================== INFÂNCIA (101..106) ====================
        PracticalGameItem(
            id = 101,
            code = "GI-1",
            title = "Semáforo Dourado",
            shortDesc = "Toque só quando o sinal ficar dourado. Se aparecer vermelho, segure a mão!",
            category = PracticalGameCategory.REACAO_FREIO,
            ageGroup = AgeGroup.INFANCIA,
            function = NciFunction.FREIO,
            xpReward = 35,
            isCanvasReaction = true
        ),
        PracticalGameItem(
            id = 102,
            code = "GI-2",
            title = "Estrela Calma",
            shortDesc = "Acerte a estrela dourada enquanto ela passeia devagar. Calma dá mais pontos!",
            category = PracticalGameCategory.PRECISAO_MOTOR,
            ageGroup = AgeGroup.INFANCIA,
            function = NciFunction.FREIO,
            xpReward = 35,
            isCanvasPrecision = true
        ),
        PracticalGameItem(
            id = 103,
            code = "GI-3",
            title = "Prêmio Agora ou Depois?",
            shortDesc = "Escolha rápido com calma: pegar 1 adesivo agora ou esperar e ganhar 2?",
            category = PracticalGameCategory.ESCOLHA_PRESSAO,
            ageGroup = AgeGroup.INFANCIA,
            function = NciFunction.CORRECAO,
            xpReward = 35,
            scenarios = listOf(
                GameScenario(
                    context = "Você pode ganhar 1 adesivo brilhante agora ou esperar 1 minuto tranquilo para ganhar 2 adesivos.",
                    bodyCue = "Mão querendo pegar rápido",
                    emotionLabel = "Ansiedade",
                    options = listOf(
                        GameChoiceOption("Pegar 1 agora mesmo!", "IMEDIATA", 32, 85, true, "A pressa falou mais alto. Esperar um pouquinho traz mais ganho."),
                        GameChoiceOption("Respirar e contar para esperar", "ADIADA", 94, 15, false, "Muito bem! Seu freio interno ajudou você a esperar o melhor."),
                        GameChoiceOption("Perguntar se posso escolher depois", "NEUTRA", 68, 40, false, "Boa tentativa de pausar, mas tentar esperar firme treina mais o freio.")
                    )
                ),
                GameScenario(
                    context = "Um amigo está quase terminando de usar o giz colorido. Você quer desenhar agora.",
                    bodyCue = "Barriga apressada",
                    emotionLabel = "Vontade forte",
                    options = listOf(
                        GameChoiceOption("Puxar o giz da mão dele", "AGRESSIVA", 20, 95, true, "Puxar causa briga e chateação. O freio pede calma."),
                        GameChoiceOption("Pedir com calma e esperar minha vez", "CONCILIADORA", 96, 12, false, "Excelente! Você esperou sem brigar e usou o freio."),
                        GameChoiceOption("Cruzar os braços e reclamar alto", "IMEDIATA", 42, 70, true, "Reclamar alto não resolve; respirar fundo ajuda mais.")
                    )
                ),
                GameScenario(
                    context = "Na hora da sobremesa, dá para comer um pedacinho correndo ou esperar sentar na mesa para comer tranquilo.",
                    bodyCue = "Vontade de correr",
                    emotionLabel = "Empolgação",
                    options = listOf(
                        GameChoiceOption("Esperar todos sentarem com calma", "ADIADA", 92, 18, false, "Ótimo! O controle da pressa deixou o momento mais gostoso."),
                        GameChoiceOption("Pegar escondido rápido", "IMEDIATA", 28, 88, true, "A pressa venceu o freio dessa vez.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 104,
            code = "GI-4",
            title = "Detetive do Corpo",
            shortDesc = "Descubra se o corpo está avisando TRAVA (cuidado) ou FLUI (tranquilo).",
            category = PracticalGameCategory.CORPO_EMOCAO,
            ageGroup = AgeGroup.INFANCIA,
            function = NciFunction.CORPO,
            xpReward = 35,
            scenarios = listOf(
                GameScenario(
                    context = "Antes de pular de um degrau alto no parquinho, a barriga deu um friozinho e o pé travou.",
                    bodyCue = "Barriga apertada",
                    emotionLabel = "Medo / cuidado",
                    signalExpected = "TRAVA",
                    options = listOf(
                        GameChoiceOption("É TRAVA: parar e procurar degrau menor", "CALMA", 95, 10, false, "Acertou! O corpo deu um sinal de cuidado e você ouviu."),
                        GameChoiceOption("É FLUI: pular bem rápido sem olhar", "IMEDIATA", 25, 90, true, "Esse sinal era TRAVA para te proteger antes de pular.")
                    )
                ),
                GameScenario(
                    context = "Na hora de desenhar com seu lápis favorito, o peito está leve e a mão está calma.",
                    bodyCue = "Peito leve",
                    emotionLabel = "Alegria tranquila",
                    signalExpected = "FLUI",
                    options = listOf(
                        GameChoiceOption("É FLUI: aproveitar e desenhar com calma", "CALMA", 95, 10, false, "Isso mesmo! Leveza e calma mostram que o momento flui."),
                        GameChoiceOption("É TRAVA: largar tudo com medo", "TRAVOU", 40, 45, true, "Aqui o corpo estava tranquilo — era um sinal de FLUI.")
                    )
                ),
                GameScenario(
                    context = "Quando alguém fala alto perto de você, os ombros sobem e o coração bate forte.",
                    bodyCue = "Ombros duros",
                    emotionLabel = "Susto",
                    signalExpected = "TRAVA",
                    options = listOf(
                        GameChoiceOption("É TRAVA: respirar devagar antes de falar", "CALMA", 94, 15, false, "Muito bem! Você notou a tensão no corpo e pausou."),
                        GameChoiceOption("É FLUI: gritar mais alto também", "AGRESSIVA", 22, 92, true, "Ombros duros e coração acelerado avisam TRAVA: hora de acalmar.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 105,
            code = "GI-5",
            title = "Amigos em Paz",
            shortDesc = "Brincadeiras leves sobre dividir, esperar a vez e responder com carinho.",
            category = PracticalGameCategory.SOCIAL,
            ageGroup = AgeGroup.INFANCIA,
            function = NciFunction.CONTROLE_EMOCIONAL,
            xpReward = 35,
            scenarios = listOf(
                GameScenario(
                    context = "Seu colega esbarrou sem querer no seu bloquinho e derrubou a torre.",
                    bodyCue = "Rosto ficou quente",
                    emotionLabel = "Chateação",
                    options = listOf(
                        GameChoiceOption("Empurrar o colega na hora", "AGRESSIVA", 18, 95, true, "Empurrar machuca. Pausar primeiro ajuda a perceber que foi sem querer."),
                        GameChoiceOption("Dizer 'ai, minha torre!' e respirar", "NEUTRA", 72, 35, false, "Boa! Você contou o que sentiu sem machucar."),
                        GameChoiceOption("Respirar e convidar para montar juntos", "CONCILIADORA", 96, 10, false, "Que legal! Calma e paz transformaram o susto em brincadeira.")
                    )
                ),
                GameScenario(
                    context = "Todos querem ir primeiro no escorregador.",
                    bodyCue = "Pé batendo no chão",
                    emotionLabel = "Pressa",
                    options = listOf(
                        GameChoiceOption("Furar a fila empurrando", "AGRESSIVA", 22, 90, true, "Furar a fila deixa todos tristes. O freio ajuda a esperar."),
                        GameChoiceOption("Ficar quietinho na fila esperando", "NEUTRA", 82, 20, false, "Muito bem! Esperou a sua vez com calma."),
                        GameChoiceOption("Combinar a ordem sorrindo com a turma", "CONCILIADORA", 95, 12, false, "Perfeito! Combinar em paz ajuda todo mundo.")
                    )
                ),
                GameScenario(
                    context = "Um amigo não quis emprestar um carrinho naquele minuto.",
                    bodyCue = "Bico fechado",
                    emotionLabel = "Frustração",
                    options = listOf(
                        GameChoiceOption("Ficar bravo e falar feio", "AGRESSIVA", 24, 88, true, "Falar feio só aumenta a chateação."),
                        GameChoiceOption("Brincar com outro brinquedo por enquanto", "NEUTRA", 85, 20, false, "Ótima escolha! Você mudou o foco com calma."),
                        GameChoiceOption("Dizer 'tudo bem, depois a gente troca?'", "CONCILIADORA", 96, 12, false, "Excelente! Palavras gentis e cabeça fria.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 106,
            code = "GI-6",
            title = "Pequena Coragem",
            shortDesc = "Dê um passinho calmo mesmo quando dá frio na barriga.",
            category = PracticalGameCategory.CORAGEM,
            ageGroup = AgeGroup.INFANCIA,
            function = NciFunction.CORAGEM,
            xpReward = 35,
            scenarios = listOf(
                GameScenario(
                    context = "Você precisa apresentar seu desenho para a turminha e sentiu um friozinho na barriga.",
                    bodyCue = "Coração acelerado",
                    emotionLabel = "Timidez",
                    options = listOf(
                        GameChoiceOption("Esconder o desenho e sair correndo", "TRAVOU", 34, 65, true, "Tudo bem sentir medo, mas respirar fundo ajuda a dar o primeiro passo."),
                        GameChoiceOption("Respirar fundo e mostrar por 5 segundos", "CORAGEM", 95, 14, false, "Boa! Coragem é fazer devagar mesmo com o friozinho."),
                        GameChoiceOption("Pedir ajuda a um adulto para ficar perto", "NEUTRA", 76, 25, false, "Pedir apoio é inteligente e deixa mais seguro.")
                    )
                ),
                GameScenario(
                    context = "Você errou uma letrinha na lição e ficou com medo de tentar de novo.",
                    bodyCue = "Mão parada",
                    emotionLabel = "Vergonha",
                    options = listOf(
                        GameChoiceOption("Amassar a folha na hora", "IMEDIATA", 25, 85, true, "Errar faz parte de aprender. Respirar evita estragar o caderno."),
                        GameChoiceOption("Apagar com calma e tentar mais uma vez", "CORAGEM", 96, 12, false, "Excelente! Você não travou e tentou de novo com calma."),
                        GameChoiceOption("Esperar um adulto olhar primeiro", "NEUTRA", 70, 30, false, "Bom pedir apoio, e tentar sozinho também fortalece a coragem.")
                    )
                ),
                GameScenario(
                    context = "Uma criança nova chegou sem amigos no recreio.",
                    bodyCue = "Vergonha leve",
                    emotionLabel = "Receio",
                    options = listOf(
                        GameChoiceOption("Ficar olhando de longe e não ir", "TRAVOU", 42, 40, false, "É normal ficar tímido, mas dizer 'oi' abre uma amizade."),
                        GameChoiceOption("Chegar sorrindo e dizer 'oi, quer brincar?'", "CORAGEM", 97, 10, false, "Que coragem bonita! Um pequeno passo muda o dia.")
                    )
                )
            )
        ),

        // ==================== ADOLESCÊNCIA (107..112) ====================
        PracticalGameItem(
            id = 107,
            code = "GA-1",
            title = "Freio no Feed (Go/No-Go)",
            shortDesc = "Toque no sinal dourado, mas NÃO clique nos gatilhos vermelhos de provocação.",
            category = PracticalGameCategory.REACAO_FREIO,
            ageGroup = AgeGroup.ADOLESCENCIA,
            function = NciFunction.FREIO,
            xpReward = 45,
            isCanvasReaction = true
        ),
        PracticalGameItem(
            id = 108,
            code = "GA-2",
            title = "Alvo Firme sob Pressão",
            shortDesc = "Mantenha a mão precisa no alvo móvel enquanto a velocidade sobe.",
            category = PracticalGameCategory.PRECISAO_MOTOR,
            ageGroup = AgeGroup.ADOLESCENCIA,
            function = NciFunction.FREIO,
            xpReward = 45,
            isCanvasPrecision = true
        ),
        PracticalGameItem(
            id = 109,
            code = "GA-3",
            title = "Decisão no Calor da Mensagem",
            shortDesc = "Timer curto! O celular vibra com uma indireta ou convite arriscado. Como você reage?",
            category = PracticalGameCategory.ESCOLHA_PRESSAO,
            ageGroup = AgeGroup.ADOLESCENCIA,
            function = NciFunction.CORRECAO,
            xpReward = 45,
            scenarios = listOf(
                GameScenario(
                    context = "No grupo da turma mandaram um print zombando de você. Todo mundo está esperando resposta.",
                    bodyCue = "Calor no rosto, polegar rápido",
                    emotionLabel = "Raiva e orgulho",
                    options = listOf(
                        GameChoiceOption("Xingar pesado na hora para não sair por baixo", "AGRESSIVA", 15, 96, true, "A reação imediata vira print eterno e escalada. O freio evita arrependimento."),
                        GameChoiceOption("Largar o celular 2 min e não entrar no show", "ADIADA", 94, 14, false, "Domínio total! Esperar tira o controle da provocação."),
                        GameChoiceOption("Mandar uma resposta curta e neutra depois de respirar", "NEUTRA", 84, 24, false, "Bom controle! Você não mordeu a isca.")
                    )
                ),
                GameScenario(
                    context = "A galera chama para matar aula e zoar na rua agora, mesmo com prova amanhã.",
                    bodyCue = "Aperto leve no peito",
                    emotionLabel = "Pressão do grupo",
                    options = listOf(
                        GameChoiceOption("Ir junto só para não ficar de fora", "IMEDIATA", 28, 80, true, "Recompensa rápida do grupo custou o seu plano depois."),
                        GameChoiceOption("Segurar 1s, ouvir o sinal e dizer 'hoje não, tenho prova'", "ADIADA", 96, 12, false, "Firmeza! Seu NCI venceu a pressão social."),
                        GameChoiceOption("Falar que vai pensar e atrasar a saída", "NEUTRA", 66, 40, false, "Ganhou tempo, mas ser claro reduz o desgaste.")
                    )
                ),
                GameScenario(
                    context = "Você tem 10 minutos antes de entregar um trabalho e um jogo online te chama para partida rápida.",
                    bodyCue = "Dedos inquietos",
                    emotionLabel = "Impulso de fuga",
                    options = listOf(
                        GameChoiceOption("Entrar 'só numa partida' agora", "IMEDIATA", 22, 88, true, "A recompensa imediata sabota o seu resultado."),
                        GameChoiceOption("Terminar o trabalho primeiro e jogar depois", "ADIADA", 95, 14, false, "Você adiou a recompensa e protegeu a própria calma.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 110,
            code = "GA-4",
            title = "Radar Corpo & Emoção",
            shortDesc = "Antes de responder na escola ou em casa, identifique se é TRAVA ou FLUI.",
            category = PracticalGameCategory.CORPO_EMOCAO,
            ageGroup = AgeGroup.ADOLESCENCIA,
            function = NciFunction.CORPO,
            xpReward = 45,
            scenarios = listOf(
                GameScenario(
                    context = "Antes de postar uma foto ou áudio desabafando sobre um amigo, a garganta seca e o peito aperta.",
                    bodyCue = "Garganta seca, peito apertado",
                    emotionLabel = "Tensão / impulso",
                    signalExpected = "TRAVA",
                    options = listOf(
                        GameChoiceOption("É TRAVA: salvar em rascunho e esperar", "CALMA", 95, 12, false, "Ótima leitura! Salvar antes de postar evita arrependimento."),
                        GameChoiceOption("É FLUI: postar agora para desabafar", "IMEDIATA", 20, 92, true, "Aperto e pressa são sinais de TRAVA, nunca de lucidez.")
                    )
                ),
                GameScenario(
                    context = "Você estudou com calma, organizou a fala e na apresentação a respiração está firme.",
                    bodyCue = "Respiração ritmada",
                    emotionLabel = "Confiança serena",
                    signalExpected = "FLUI",
                    options = listOf(
                        GameChoiceOption("É FLUI: seguir falando no meu ritmo", "CALMA", 95, 12, false, "Perfeito! Corpo calmo indica alinhamento."),
                        GameChoiceOption("É TRAVA: desistir de apresentar", "TRAVOU", 32, 60, true, "O corpo não estava travado — era apenas energia de foco.")
                    )
                ),
                GameScenario(
                    context = "Alguém empurra seu ombro no corredor e seu maxilar trava duro na hora.",
                    bodyCue = "Maxilar travado",
                    emotionLabel = "Raiva quente",
                    signalExpected = "TRAVA",
                    options = listOf(
                        GameChoiceOption("É TRAVA: soltar os ombros e dar 1 passo atrás", "CALMA", 96, 10, false, "Excelente freio físico! Evitou uma briga boba."),
                        GameChoiceOption("É FLUI: revidar antes de pensar", "AGRESSIVA", 15, 96, true, "Maxilar travado é o alerta máximo para frear, não atacar.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 111,
            code = "GA-5",
            title = "Escola, Amigos & Conflito",
            shortDesc = "Enfrente provocações e mal-entendidos escolhendo entre Agressiva, Neutra ou Conciliadora.",
            category = PracticalGameCategory.SOCIAL,
            ageGroup = AgeGroup.ADOLESCENCIA,
            function = NciFunction.CONTROLE_EMOCIONAL,
            xpReward = 45,
            scenarios = listOf(
                GameScenario(
                    context = "Um colega te acusa injustamente na frente do grupo de ter espalhado uma fofoca.",
                    bodyCue = "Coração disparado",
                    emotionLabel = "Indignação",
                    options = listOf(
                        GameChoiceOption("Gritar e ofender para intimidar", "AGRESSIVA", 16, 95, true, "Gritar faz parecer culpa ou descontrole."),
                        GameChoiceOption("Dizer firme: 'Não fui eu. Falamos depois sem plateia'", "NEUTRA", 84, 22, false, "Resposta limpa e sem combustível para a briga."),
                        GameChoiceOption("Respirar e propor checar os fatos com calma", "CONCILIADORA", 96, 12, false, "Excelente! Firmeza com inteligência emocional.")
                    )
                ),
                GameScenario(
                    context = "Em casa, te cobram por algo que você já estava prestes a fazer.",
                    bodyCue = "Suspiro irritado",
                    emotionLabel = "Impaciência",
                    options = listOf(
                        GameChoiceOption("Bater a porta e responder atravessado", "AGRESSIVA", 22, 90, true, "Explodir só estende o conflito por horas."),
                        GameChoiceOption("Dizer 'tá bom, já estou fazendo'", "NEUTRA", 78, 30, false, "Cortou o atrito sem criar cena."),
                        GameChoiceOption("Pausar 1s e responder calmo: 'Já vou terminar agora'", "CONCILIADORA", 94, 14, false, "Muito bem! A calma encurta a tensão.")
                    )
                ),
                GameScenario(
                    context = "Na rede social, alguém que você nem conhece deixa um comentário venenoso.",
                    bodyCue = "Vontade de digitar um textão",
                    emotionLabel = "Irritação",
                    options = listOf(
                        GameChoiceOption("Entrar em guerra de comentários", "AGRESSIVA", 18, 92, true, "Alimentar provocação consome seu tempo e calma."),
                        GameChoiceOption("Ignorar e silenciar o perfil", "NEUTRA", 92, 14, false, "Domínio excelente! Você protegeu sua atenção."),
                        GameChoiceOption("Responder educado sem ironia e encerrar", "CONCILIADORA", 88, 20, false, "Controle sólido, sem deixar espaço para briga.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 112,
            code = "GA-6",
            title = "Coragem em Meio ao Grupo",
            shortDesc = "Aja com firmeza mesmo quando dá medo de ser julgado pelos amigos.",
            category = PracticalGameCategory.CORAGEM,
            ageGroup = AgeGroup.ADOLESCENCIA,
            function = NciFunction.CORAGEM,
            xpReward = 45,
            scenarios = listOf(
                GameScenario(
                    context = "O grupo está zoando um aluno quieto e você sente que está errado, mas dá medo de sobrar para você.",
                    bodyCue = "Coração acelerado",
                    emotionLabel = "Medo de exclusão",
                    options = listOf(
                        GameChoiceOption("Rir junto só para disfarçar", "TRAVOU", 26, 65, true, "O medo venceu seus valores dessa vez."),
                        GameChoiceOption("Ficar em silêncio e não participar", "NEUTRA", 68, 30, false, "Não piorou, mas posicionar-se fortalece ainda mais o NCI."),
                        GameChoiceOption("Mudar o assunto com firmeza ou apoiar o aluno depois", "CORAGEM", 96, 12, false, "Coragem madura: agir sem precisar brigar.")
                    )
                ),
                GameScenario(
                    context = "Você tem uma dúvida simples na aula, mas trava de vergonha da turma rir.",
                    bodyCue = "Mão pesada",
                    emotionLabel = "Vergonha",
                    options = listOf(
                        GameChoiceOption("Ficar com a dúvida e ir mal na prova", "TRAVOU", 32, 48, true, "A vergonha travou seu crescimento."),
                        GameChoiceOption("Respirar 1s, levantar a mão e perguntar direto", "CORAGEM", 95, 14, false, "Boa! A coragem solta o freio de mão quando o medo exagera.")
                    )
                ),
                GameScenario(
                    context = "Um amigo pediu algo que você realmente não quer fazer.",
                    bodyCue = "Aperto no estômago",
                    emotionLabel = "Receio de perder amizade",
                    options = listOf(
                        GameChoiceOption("Dizer sim contra a vontade", "TRAVOU", 30, 52, true, "Dizer sim quando o corpo trava gera ressentimento depois."),
                        GameChoiceOption("Dizer não com respeito e calma", "CORAGEM", 96, 12, false, "Posicionamento limpo! Amizade real respeita limites.")
                    )
                )
            )
        ),

        // ==================== IDADE ADULTA (113..118) ====================
        PracticalGameItem(
            id = 113,
            code = "GD-1",
            title = "Go/No-Go Executivo (ms)",
            shortDesc = "Medida fina de reação e inibição: responda ao ouro, segure o impulso no alerta vermelho.",
            category = PracticalGameCategory.REACAO_FREIO,
            ageGroup = AgeGroup.ADULTO,
            function = NciFunction.FREIO,
            xpReward = 55,
            isCanvasReaction = true
        ),
        PracticalGameItem(
            id = 114,
            code = "GD-2",
            title = "Calibração Fina de Alvo",
            shortDesc = "Precisão motora sob aceleração progressiva medindo acurácia e constância.",
            category = PracticalGameCategory.PRECISAO_MOTOR,
            ageGroup = AgeGroup.ADULTO,
            function = NciFunction.FREIO,
            xpReward = 55,
            isCanvasPrecision = true
        ),
        PracticalGameItem(
            id = 115,
            code = "GD-3",
            title = "Janela de 2s sob Pressão",
            shortDesc = "Decisões financeiras, profissionais e emocionais com cronômetro curto.",
            category = PracticalGameCategory.ESCOLHA_PRESSAO,
            ageGroup = AgeGroup.ADULTO,
            function = NciFunction.CORRECAO,
            xpReward = 55,
            scenarios = listOf(
                GameScenario(
                    context = "Uma oferta 'só agora' promete ganho rápido, mas você não leu os termos nem revisou o orçamento.",
                    bodyCue = "Urgência no peito",
                    emotionLabel = "Ganância / pressa",
                    options = listOf(
                        GameChoiceOption("Fechar na hora para não perder a chance", "IMEDIATA", 16, 94, true, "A urgência artificial driblou seu avaliador interno."),
                        GameChoiceOption("Aplicar pausa obrigatória de 24h para revisar dados", "ADIADA", 96, 10, false, "Decisão de alto nível: freio protege patrimônio e clareza."),
                        GameChoiceOption("Fazer só uma aposta pequena sem conferir", "NEUTRA", 48, 60, true, "Reduziu o risco, mas ainda agiu no impulso.")
                    )
                ),
                GameScenario(
                    context = "Você recebeu um e-mail injusto às 22h. Dá vontade de responder com tudo agora.",
                    bodyCue = "Tensão nos ombros",
                    emotionLabel = "Indignação",
                    options = listOf(
                        GameChoiceOption("Mandar resposta afiada agora mesmo", "AGRESSIVA", 15, 95, true, "Cansaço noturno amplifica o erro e gera arrependimento matinal."),
                        GameChoiceOption("Anotar rascunho fora do e-mail e decidir pela manhã", "ADIADA", 96, 10, false, "Perfeito! Você evitou a fadiga cognitiva do NCI."),
                        GameChoiceOption("Confirmar recebimento em 1 linha neutra", "NEUTRA", 82, 22, false, "Contenção eficaz sem escalar o conflito.")
                    )
                ),
                GameScenario(
                    context = "Após um dia exaustivo, surge o impulso de gastar alto para 'aliviar a cabeça'.",
                    bodyCue = "Fadiga mental",
                    emotionLabel = "Compensação rápida",
                    options = listOf(
                        GameChoiceOption("Comprar agora para sentir alívio imediato", "IMEDIATA", 22, 88, true, "Recompensa imediata encobriu um sinal claro de fadiga."),
                        GameChoiceOption("Pausar 2 min, descansar e reavaliar amanhã", "ADIADA", 95, 12, false, "Excelente manejo entre recompensa e fadiga.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 116,
            code = "GD-4",
            title = "Leitura Pré-Lógica (Trava/Flui)",
            shortDesc = "Reconheça o alerta corporal silencioso e a emoção antes da decisão racional.",
            category = PracticalGameCategory.CORPO_EMOCAO,
            ageGroup = AgeGroup.ADULTO,
            function = NciFunction.CORPO,
            xpReward = 55,
            scenarios = listOf(
                GameScenario(
                    context = "A proposta parece perfeita no papel, mas toda vez que você imagina assinar, o estômago pesa.",
                    bodyCue = "Peso no estômago",
                    emotionLabel = "Alerta difuso",
                    signalExpected = "TRAVA",
                    options = listOf(
                        GameChoiceOption("É TRAVA: adiar assinatura e auditar o que me incomoda", "CALMA", 96, 10, false, "Você usou o alerta pré-lógico para checar riscos antes de assinar."),
                        GameChoiceOption("É FLUI: ignorar o incômodo e assinar rápido", "IMEDIATA", 24, 86, true, "Descartar sinais corporais recorrentes aumenta decisões arrependidas.")
                    )
                ),
                GameScenario(
                    context = "Após preparar bem a conversa difícil, você sente silêncio interno e voz firme.",
                    bodyCue = "Corpo estável, sem pressa",
                    emotionLabel = "Clareza",
                    signalExpected = "FLUI",
                    options = listOf(
                        GameChoiceOption("É FLUI: iniciar a conversa com objetividade", "CALMA", 96, 10, false, "Alinhamento claro entre impulso, NCI e consciente."),
                        GameChoiceOption("É TRAVA: adiar indefinidamente por hábito", "TRAVOU", 38, 42, true, "Sem sinal de ameaça real, adiar apenas evita ação útil.")
                    )
                ),
                GameScenario(
                    context = "Durante uma reunião, você percebe fala acelerada, punho fechado e vontade de interromper.",
                    bodyCue = "Aceleração motora",
                    emotionLabel = "Reatividade",
                    signalExpected = "TRAVA",
                    options = listOf(
                        GameChoiceOption("É TRAVA: calar 2 segundos e anotar o ponto antes de falar", "CALMA", 95, 12, false, "Precisão executiva! O microfreio preservou autoridade."),
                        GameChoiceOption("É FLUI: interromper em voz alta", "AGRESSIVA", 18, 92, true, "Aceleração física denuncia que o impulso assumiu o volante.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 117,
            code = "GD-5",
            title = "Conflito Adulto & Diplomacia",
            shortDesc = "Enfrente críticas públicas, trânsito e tensão familiar escolhendo o nível do NCI.",
            category = PracticalGameCategory.SOCIAL,
            ageGroup = AgeGroup.ADULTO,
            function = NciFunction.CONTROLE_EMOCIONAL,
            xpReward = 55,
            scenarios = listOf(
                GameScenario(
                    context = "Um colega critica seu projeto de forma ácida na frente da liderança.",
                    bodyCue = "Pulso acelerado",
                    emotionLabel = "Defensividade",
                    options = listOf(
                        GameChoiceOption("Rebater com sarcasmo e expor falhas dele", "AGRESSIVA", 14, 96, true, "Revidar iguala o nível de reatividade e gera desgaste duradouro."),
                        GameChoiceOption("Anotar os pontos e responder só com dados objetivos", "NEUTRA", 86, 20, false, "Excelente contenção: mantém foco no problema, não no ego."),
                        GameChoiceOption("Reconhecer o ponto útil e alinhar os ajustes em conjunto", "CONCILIADORA", 96, 10, false, "Domínio sereno! Desarma a hostilidade e eleva sua credibilidade.")
                    )
                ),
                GameScenario(
                    context = "Um motorista fecha seu carro bruscamente e ainda gesticula.",
                    bodyCue = "Adrenalina súbita",
                    emotionLabel = "Raiva aguda",
                    options = listOf(
                        GameChoiceOption("Acelerar atrás e buzinar sem parar", "AGRESSIVA", 10, 98, true, "Alto risco real! O NCI existe justamente para impedir erros graves."),
                        GameChoiceOption("Tirar o pé, respirar fundo e seguir seguro", "NEUTRA", 94, 12, false, "Última barreira mental ativada com perfeição."),
                        GameChoiceOption("Dar espaço e lembrar que não vale perder a paz", "CONCILIADORA", 96, 10, false, "Lucidez completa diante de provocação.")
                    )
                ),
                GameScenario(
                    context = "Em conversa familiar, um comentário antigo reabre uma mágoa.",
                    bodyCue = "Peito quente",
                    emotionLabel = "Ressentimento",
                    options = listOf(
                        GameChoiceOption("Despejar tudo que guardou de uma vez", "AGRESSIVA", 20, 90, true, "Explosão impede qualquer escuta real."),
                        GameChoiceOption("Dizer 'prefiro pausar agora e conversar com calma amanhã'", "NEUTRA", 88, 18, false, "Pausa estratégica evita ferir quem você ama."),
                        GameChoiceOption("Expressar o limite com calma sem atacar o outro", "CONCILIADORA", 95, 12, false, "Equilíbrio entre firmeza e cuidado.")
                    )
                )
            )
        ),
        PracticalGameItem(
            id = 118,
            code = "GD-6",
            title = "Coragem Estratégica",
            shortDesc = "Enfrente conversas difíceis, limites claros e riscos calculados sem paralisar.",
            category = PracticalGameCategory.CORAGEM,
            ageGroup = AgeGroup.ADULTO,
            function = NciFunction.CORAGEM,
            xpReward = 55,
            scenarios = listOf(
                GameScenario(
                    context = "Você precisa dar um feedback duro, mas justo, a alguém próximo no trabalho.",
                    bodyCue = "Vontade de adiar mais uma semana",
                    emotionLabel = "Desconforto",
                    options = listOf(
                        GameChoiceOption("Adiar de novo para evitar clima chato", "TRAVOU", 30, 50, true, "Adiar o necessário acumula problema maior depois."),
                        GameChoiceOption("Explodir quando perder a paciência", "AGRESSIVA", 15, 92, true, "Sem freio, a coragem vira agressão."),
                        GameChoiceOption("Marcar conversa breve, falar fatos e apoiar a solução", "CORAGEM", 97, 10, false, "Coragem calibrada: firmeza sem agressão.")
                    )
                ),
                GameScenario(
                    context = "Você identificou um erro no próprio relatório antes da reunião começar.",
                    bodyCue = "Aperto no estômago",
                    emotionLabel = "Medo de julgamento",
                    options = listOf(
                        GameChoiceOption("Esconder e torcer para ninguém notar", "TRAVOU", 22, 65, true, "O medo de expor o erro aumenta o dano futuro."),
                        GameChoiceOption("Comunicar rápido com calma e já levar a correção", "CORAGEM", 96, 12, false, "Integridade e ação rápida sob pressão.")
                    )
                ),
                GameScenario(
                    context = "É hora de impor um limite claro de horário/trabalho sem medo de desagradar.",
                    bodyCue = "Tensão leve",
                    emotionLabel = "Receio de conflito",
                    options = listOf(
                        GameChoiceOption("Aceitar mais uma demanda exausto", "TRAVOU", 34, 45, true, "Ignorar o limite alimenta a fadiga do NCI."),
                        GameChoiceOption("Explicar sua prioridade atual e propor novo prazo", "CORAGEM", 95, 14, false, "Limite claro e respeitoso preserva sua performance.")
                    )
                )
            )
        )
    )

    fun gamesFor(ageGroup: AgeGroup): List<PracticalGameItem> =
        all.filter { it.ageGroup == ageGroup }

    fun findById(id: Int): PracticalGameItem? = all.firstOrNull { it.id == id }

    fun functionForGame(gameId: Int): NciFunction? = findById(gameId)?.function

    fun asTrainingItem(game: PracticalGameItem): TrainingItem = TrainingItem(
        id = game.id,
        code = game.code,
        title = game.title,
        shortDesc = game.shortDesc,
        category = com.example.data.model.TrainingCategory.JOGOS,
        engine = com.example.data.model.TrainingEngine.REACTION_MS,
        xpReward = game.xpReward,
        durationLabel = "Jogo prático"
    )
}
