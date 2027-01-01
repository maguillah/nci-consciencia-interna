package com.example.data.content

import com.example.data.model.DivergenceItem
import com.example.data.model.HypothesisItem
import com.example.data.model.ProgramDayGuide
import com.example.data.model.ScaleQuestion

object WorkRepository {
    const val AUTHOR_FULL_NAME = "Carlos César Gabriel dos Santos"
    const val THEORY_FULL_NAME = "Núcleo de Consciência Interna"

    val hypotheses: List<HypothesisItem> = listOf(
        HypothesisItem(
            "H1", "Existência Funcional da Pausa Pré-Lógica",
            "Indivíduos submetidos a treinamento sistemático de microfreios (1 a 3 segundos) reduzem significativamente respostas impulsivas sob pressão temporal em comparação ao período pré-treino.",
            "Taxa de acerto e tempo de latência (ms) nos testes E1 e E3."
        ),
        HypothesisItem(
            "H2", "Melhora na Regulação Emocional e Social",
            "A prática guiada de leitura corporal (Trava/Flui) e protocolos anti-explosão aumenta a escolha de respostas neutras ou conciliadoras diante de provocações simuladas.",
            "Proporção de escolhas NCI no Teste Social (E5) e redução de arrependimento no Programa de 30 Dias."
        ),
        HypothesisItem(
            "H3", "Resistência à Recompensa Imediata",
            "O adiamento deliberado de 2 minutos reduz a preferência por recompensas imediatas de menor valor, fortalecendo escolhas orientadas ao longo prazo.",
            "Índice de espera completa no Teste de Recompensa (E6)."
        ),
        HypothesisItem(
            "H4", "Efeito da Fadiga Cognitiva sobre o NCI",
            "Privação de sono, excesso de estímulos digitais e longas jornadas reduzem mensuravelmente a consistência do freio interno, podendo ser parcialmente compensados por micro-pausas.",
            "Comparação de desempenho nos testes de reação e autocontrole antes e após protocolos antifadiga (F1–F5)."
        ),
        HypothesisItem(
            "H5", "Estabilidade do Hábito em Marcos de 7 e 21 Dias",
            "A repetição diária curta (10 a 20 minutos) produz aumento percebido na detecção precoce do impulso em 7 dias e consolidação inicial de resposta pausada entre 21 e 30 dias.",
            "Evolução Semana 1 × Semana 4 na ficha do Programa de 30 Dias e variação na Escala NCI-0 a NCI-5."
        )
    )

    const val SCIENTIFIC_SUMMARY = """Resumo do Artigo Científico (Proposta Teórica e Metodológica)

O Núcleo de Consciência Interna (NCI), teoria e método autoral de Carlos César Gabriel dos Santos, propõe uma arquitetura funcional tripartite da tomada de decisão cotidiana: (1) Subconsciente Impulsivo, caracterizado por alta velocidade e reatividade automática; (2) Núcleo de Consciência Interna (NCI), camada intermediária responsável pelo alerta pré-lógico, microfreio e modulação calibrada; e (3) Consciente Racional, responsável pela análise deliberada e planejamento verbal.

O modelo busca descrever fenômenos cotidianos reconhecíveis — como o freio súbito antes de uma reação arrependida ("algo me segurou"), a percepção corporal prévia de incongruência e a liberação de firmeza diante do medo — sob uma ótica estritamente cognitiva e comportamental, afastando interpretações místicas ou sobrenaturais.

Este aplicativo implementa gratuitamente e de forma 100% offline os 56 capítulos/lições, os 39 protocolos e testes jogáveis, as 18 simulações de decisão, a Escala NCI-0 a NCI-5 e o Programa de 30 Dias como base aberta para auto-observação e eventual investigação acadêmica independente.

Status epistemológico: teoria e método autoral em fase de formulação e abertura a testes empíricos. Não constitui ciência comprovada nem tratamento médico."""

    const val EXPERIMENTAL_PROTOCOL = """Protocolo Experimental Proposto (Base Replicável)

1. Desenho sugerido: estudo longitudinal intra-sujeito (pré-teste, intervenção de 30 dias, pós-teste) e/ou grupo controle com tarefas de atenção genérica.
2. Variáveis medidas:
   • Tempo de latência e precisão em milissegundos (Impulso vs NCI — Teste E3).
   • Taxa de respostas agressiva, neutra e conciliadora em cenários sociais padronizados (Teste E5).
   • Escolha imediata versus adiamento de 2 minutos (Teste de Recompensa — E6).
   • Autorrelato estruturado em ficha diária: situação, pausa realizada (sim/não), decisão final e arrependimento (sim/não).
   • Pontuação composta na Escala NCI-0 a NCI-5 (Velocidade, Precisão e Controle).
3. Critérios éticos: participação voluntária, consentimento livre e esclarecido, anonimização total de dados e ausência de alegação terapêutica ou médica.
4. Reprodutibilidade: o protocolo não requer equipamentos caros e pode ser auditado em ambiente universitário com instrumentos psicométricos complementares."""

    const val TECHNICAL_SUMMARY = """Resumo Técnico do Projeto

• Nome oficial da teoria: Núcleo de Consciência Interna (NCI é apenas a abreviação).
• Autor: Carlos César Gabriel dos Santos.
• Modelo arquitetural do app: Android nativo em Kotlin + Jetpack Compose + Material Design 3.
• Persistência local: SQLite via Room Database (zero login, zero servidor, zero coleta de dados externos).
• Permissões utilizadas: apenas VIBRATE (retorno tátil leve nas pausas guiadas). Sem INTERNET, sem câmera, sem localização e sem armazenamento amplo.
• Áudio: síntese senoidal leve em tempo real via AudioTrack (offline, sem arquivos externos).
• Modelo de distribuição: 100% gratuito, código aberto pronto para compilação local (Termux / Gradle) ou via GitHub."""

    val divergences: List<DivergenceItem> = listOf(
        DivergenceItem(
            "Duração exata da janela crítica (1s vs 2s vs 3s)",
            "Em trechos iniciais o manuscrito cita o 'delay instintivo de 1 segundo'; em alto risco menciona a 'janela de 2 segundos'; e no Programa de 30 Dias (dias 1 a 7) propõe 'pausa de 3 segundos'.",
            "Registro honesto: mantivemos as três durações conforme o contexto de cada protocolo, recomendando pesquisa futura para comparar qual intervalo oferece melhor equilíbrio prático."
        ),
        DivergenceItem(
            "Nomenclatura de camadas e metáforas",
            "Alguns capítulos enfatizam o NCI como 'freio interno' e outros destacam sua função de 'terceiro sistema de inteligência' ou 'polo liberador de coragem'.",
            "Harmonização adotada: entendemos que essas expressões descrevem diferentes funções da mesma camada intermediária proposta pelo autor."
        ),
        DivergenceItem(
            "Grau de evidência neuroanatômica",
            "O capítulo extra relaciona regiões cerebrais (amígdala, ínsula, cingulado anterior e pré-frontal) como base plausível, mas sem coleta de neuroimagem própria.",
            "Registro honesto: apresentado estritamente como hipótese integradora para diálogo com neurociências, nunca como fato anatômico comprovado."
        ),
        DivergenceItem(
            "Contagem de exercícios vs treinos complementares",
            "O manuscrito enumera Exercícios 1 a 9 além de protocolos autônomos, testes experimentais, jogos de precisão e treinos motor/emocional/mental.",
            "Estrutura no aplicativo: todos foram preservados e unificados em 39 treinos jogáveis com código próprio para fácil consulta."
        )
    )

    const val UNIVERSITY_EMAIL_TEMPLATE = """Assunto: Apresentação de teoria autoral aberta à avaliação científica — Núcleo de Consciência Interna (NCI)

Prezado(a) Professor(a) / Coordenação de Pesquisa,

Meu nome é Carlos César Gabriel dos Santos e venho, de forma respeitosa e aberta ao rigor acadêmico, apresentar a teoria e método autoral que venho desenvolvendo sob o título "Núcleo de Consciência Interna (NCI)".

A proposta descreve um modelo funcional de três camadas cognitivas — subconsciente impulsivo, Núcleo de Consciência Interna (camada intermediária de alerta pré-lógico e microfreio) e consciente racional — acompanhado de cinco hipóteses testáveis (H1 a H5), um protocolo experimental simples e um aplicativo Android gratuito e 100% offline que reúne 56 lições, 39 treinos/testes e 18 simulações práticas.

Deixo explícito que não apresento o NCI como ciência comprovada nem como tratamento médico, mas como hipótese conceitual e ferramenta educativa aberta à crítica metodológica, revisão independente e eventual testagem experimental em ambiente universitário.

Caso haja interesse em conhecer o manuscrito completo ou o protocolo experimental para avaliação acadêmica, estou inteiramente à disposição.

Atenciosamente,
Carlos César Gabriel dos Santos
Autor da teoria e método Núcleo de Consciência Interna (NCI)"""

    val program30Days: List<ProgramDayGuide> = (1..30).map { day ->
        when (day) {
            in 1..7 -> ProgramDayGuide(
                day, "Fase 1 — Pausa de 3 Segundos",
                when (day) {
                    1 -> "Antes de responder a primeira crítica ou incômodo do dia, conte 3 segundos em silêncio."
                    2 -> "Aplique pausa de 3 segundos antes de abrir notificações urgentes."
                    3 -> "Espere 3 segundos antes de falar em uma conversa acelerada."
                    4 -> "Ao sentir pressa sem motivo real, pare 3 segundos e solte os ombros."
                    5 -> "Pausa de 3 segundos antes de qualquer clique de compra ou envio de mensagem."
                    6 -> "Observe onde no corpo o alerta aparece durante a pausa de 3 segundos."
                    else -> "Marco de 7 dias: revise como a pausa de 3 segundos mudou suas respostas nesta semana."
                }
            )
            in 8..15 -> ProgramDayGuide(
                day, "Fase 2 — Respiração em Conflito",
                "Dia $day: em qualquer sinal de tensão ou conflito, expire devagar uma vez longa antes de formular sua resposta."
            )
            in 16..22 -> ProgramDayGuide(
                day, "Fase 3 — Resistir ao Prazer Imediato",
                when (day) {
                    21 -> "Marco de 21 dias: resista a pelo menos dois impulsos de alívio rápido usando espera de 2 minutos."
                    else -> "Dia $day: identifique um impulso de prazer imediato (tela, gasto, comida por ansiedade) e adie por 2 minutos."
                }
            )
            else -> ProgramDayGuide(
                day, "Fase 4 — Diálogos Reais",
                "Dia $day: em uma conversa real importante, escute até o fim, pause, cheque o corpo e fale com firmeza serena."
            )
        }
    }

    val scaleQuestions: List<ScaleQuestion> = listOf(
        ScaleQuestion(
            1, "Velocidade", "Quando alguém provoca você de repente, em quanto tempo percebe o impulso antes de agir?",
            listOf(
                "Só percebo horas depois" to 0,
                "Percebo enquanto já estou falando" to 2,
                "Percebo no instante antes da fala" to 4,
                "Percebo cedo no corpo e paro automaticamente" to 5
            )
        ),
        ScaleQuestion(
            2, "Velocidade", "Ao cometer um pequeno erro, quão rápido consegue interromper o segundo impulso?",
            listOf(
                "Continuo reagindo no impulso" to 0,
                "Paro só depois de piorar" to 2,
                "Paro em poucos segundos" to 4,
                "Aciono imediatamente o passo 1 (pare)" to 5
            )
        ),
        ScaleQuestion(
            3, "Precisão", "Você diferencia bem uma urgência real de uma ansiedade passageira?",
            listOf(
                "Quase tudo parece urgente" to 0,
                "Às vezes confundo os dois" to 2,
                "Na maioria das vezes separo bem" to 4,
                "Faço essa distinção com clareza constante" to 5
            )
        ),
        ScaleQuestion(
            4, "Precisão", "Consegue ler se o seu corpo está travando (cautela) ou fluindo (lucidez) antes de decidir?",
            listOf(
                "Não observo sinais físicos" to 0,
                "Noto só quando já estou tenso demais" to 2,
                "Reconheço sinais sutis antes da escolha" to 4,
                "Uso o checklist Trava/Flui com naturalidade" to 5
            )
        ),
        ScaleQuestion(
            5, "Controle", "Com que frequência você resiste a compras, mensagens ou cliques impulsivos?",
            listOf(
                "Raramente resisto" to 0,
                "Resisto apenas quando estou descansado" to 2,
                "Resisto na maioria das situações" to 4,
                "Aplico espera de 2 minutos de forma consistente" to 5
            )
        ),
        ScaleQuestion(
            6, "Controle", "Quando o medo trava uma ação necessária e segura, você consegue avançar com calma?",
            listOf(
                "Costumo fugir ou adiar sempre" to 0,
                "Avanço apenas com muita pressão externa" to 2,
                "Consigo respirar e dar o primeiro passo" to 4,
                "Diferencio risco real e libero coragem calibrada" to 5
            )
        )
    )
}
