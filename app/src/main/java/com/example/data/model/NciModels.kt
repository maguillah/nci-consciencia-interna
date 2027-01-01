package com.example.data.model

enum class LessonCategory(val label: String) {
    ABERTURA("Abertura"),
    CAPITULOS("Capítulos 1–40"),
    AREAS("8 Áreas da Vida"),
    CONCLUSAO_CEREBRO("Conclusão e Cérebro"),
    BLOCOS_FINAIS("5 Blocos Finais")
}

data class Lesson(
    val id: Int,
    val code: String,
    val title: String,
    val subtitle: String,
    val category: LessonCategory,
    val readMinutes: Int,
    val summary: String,
    val bodyParagraphs: List<String>,
    val keyPoints: List<String>
)

enum class TrainingCategory(val label: String) {
    PROTOCOLOS("Protocolos"),
    JOGOS("Jogos e Precisão"),
    EXPERIMENTAIS("Experimentais"),
    ANTIFADIGA("Antifadiga"),
    MOTOR_EMO_MENTAL("Motor/Emo/Mental"),
    EXERCICIOS("Exercícios 1–9")
}

enum class TrainingEngine {
    COUNTDOWN_STEPS,    // Guided steps + timer (delay 1s, 5 passos, musculação 2min, etc.)
    BREATHING,          // Animated breathing circle pacer
    BODY_CHECKLIST,     // Checklist Trava / Flui
    SANDPILE_GAME,      // Jogo do palito no monte de areia (Canvas)
    BALANCE_STEADY,     // Equilíbrio em um pé (sensor/toque firme)
    PRECISION_HOLD,     // Controle fino / toque lento em alvo móvel
    CALM_QUIZ_TIMER,    // Perguntas sob tempo com calma física
    REACTION_MS,        // Cronômetro em ms (Impulso vs NCI)
    AB_CONFLICT,        // Conflito interno A/B esperando 5 segundos
    SOCIAL_TEST,        // Agressiva / Neutra / Conciliadora
    REWARD_DELAY,       // Agora ou após 2 minutos
    SELF_TEST           // Corpo ou emoção / cálculo ou sentimento
}

data class TrainingStep(
    val title: String,
    val instruction: String,
    val seconds: Int
)

data class TrainingQuizItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val calmTip: String
)

data class SocialScenario(
    val prompt: String,
    val aggressive: String,
    val neutral: String,
    val conciliatory: String,
    val insight: String
)

data class TrainingItem(
    val id: Int,
    val code: String,
    val title: String,
    val shortDesc: String,
    val category: TrainingCategory,
    val engine: TrainingEngine,
    val xpReward: Int,
    val durationLabel: String,
    val steps: List<TrainingStep> = emptyList(),
    val checklistItems: List<String> = emptyList(),
    val quizItems: List<TrainingQuizItem> = emptyList(),
    val socialScenarios: List<SocialScenario> = emptyList(),
    val selfTestOptions: Pair<String, String>? = null,
    val selfTestExplanation: String = ""
)

enum class SimulationLayer(val label: String) {
    IMPULSO("Impulso"),
    NCI("NCI"),
    CONSCIENTE("Consciente")
}

data class SimulationChoice(
    val text: String,
    val layer: SimulationLayer,
    val consequence: String,
    val xp: Int
)

data class SimulationItem(
    val id: Int,
    val number: Int,
    val title: String,
    val context: String,
    val isManuscriptCore: Boolean,
    val choices: List<SimulationChoice>,
    val reflection: String
)

data class ProgramDayGuide(
    val day: Int,
    val phaseTitle: String,
    val challenge: String
)

data class ScaleQuestion(
    val id: Int,
    val dimension: String, // "Velocidade", "Precisão", "Controle"
    val prompt: String,
    val options: List<Pair<String, Int>> // label to score 0..5
)

data class HypothesisItem(
    val code: String,
    val title: String,
    val statement: String,
    val observableMeasure: String
)

data class DivergenceItem(
    val topic: String,
    val detail: String,
    val note: String
)

enum class NciFunction(val key: String, val label: String, val shortLabel: String) {
    FREIO("FREIO", "Freio Interno", "Freio"),
    CORAGEM("CORAGEM", "Coragem no Medo", "Coragem"),
    CORPO("CORPO", "Leitura do Corpo", "Corpo"),
    CORRECAO("CORRECAO", "Correção de Decisão", "Correção"),
    CONTROLE_EMOCIONAL("CONTROLE_EMOCIONAL", "Controle Emocional", "Emocional");

    companion object {
        fun fromKey(key: String): NciFunction =
            entries.firstOrNull { it.key == key } ?: CONTROLE_EMOCIONAL
    }
}

enum class NciStateLevel(
    val label: String,
    val scaleCode: String,
    val summary: String,
    val rank: Int
) {
    SEM_DADOS(
        label = "Sem dados",
        scaleCode = "NCI-?",
        summary = "Faça seu primeiro treino para medir seu estado real pelo desempenho.",
        rank = 0
    ),
    FRACO(
        label = "Fraco",
        scaleCode = "NCI-0 / NCI-1",
        summary = "O impulso manda: reação rápida demais, delay não segurado, resposta agressiva ou recompensa imediata.",
        rank = 1
    ),
    IRREGULAR(
        label = "Irregular",
        scaleCode = "NCI-2",
        summary = "O NCI aparece às vezes e some outras: resultado bom num dia e ruim no outro, sinal de fadiga ou falta de constância.",
        rank = 2
    ),
    CONTROLADO(
        label = "Controlado",
        scaleCode = "NCI-3",
        summary = "O freio funciona na maioria das situações: delay respeitado, respostas conciliadoras e recompensa adiada.",
        rank = 3
    ),
    FORTE(
        label = "Forte",
        scaleCode = "NCI-4",
        summary = "O NCI age rápido e certo, quase sem esforço: precisão alta, reação no tempo certo e constância.",
        rank = 4
    ),
    PERFEICAO(
        label = "Perfeição",
        scaleCode = "NCI-5",
        summary = "Impulso, NCI e consciente trabalhando juntos, sem conflito, percepção imediata do sinal do corpo e decisão com clareza.",
        rank = 5
    )
}

enum class HistoryPeriodFilter(val label: String, val days: Int?) {
    TODAY("Hoje", 1),
    WEEK("7 dias", 7),
    MONTH("30 dias", 30),
    ALL("Tudo", null)
}

data class TrainingResultData(
    val score: Int,
    val metricLabel: String,
    val responseType: String,
    val summaryNote: String,
    val reactionMs: Int = -1,
    val precisionPct: Int = -1,
    val respectedDelay: Boolean? = null,
    val xpOverride: Int? = null
)

data class FunctionAnalysis(
    val function: NciFunction,
    val attempts: Int,
    val avgScore: Int,
    val stdDev: Float,
    val state: NciStateLevel,
    val lastResponseNote: String?
)

data class PeriodScorePoint(
    val label: String,
    val avgScore: Int,
    val attempts: Int
)

data class NciAnalysisReport(
    val totalAttempts: Int,
    val overallScore: Int,
    val overallStdDev: Float,
    val overallState: NciStateLevel,
    val byFunction: List<FunctionAnalysis>,
    val weakestFunction: NciFunction,
    val recommendedTrainingId: Int,
    val recommendedReason: String,
    val missingForNextLevel: String,
    val nextLevel: NciStateLevel?,
    val possibleFatigue: Boolean,
    val fatigueReason: String,
    val recoveryProtocolIds: List<Int>,
    val recent7Avg: Int?,
    val previous7Avg: Int?,
    val dailyStatePoints: List<PeriodScorePoint>,
    val weeklyStatePoints: List<PeriodScorePoint>
)

data class LastTrainingImpact(
    val training: TrainingItem,
    val result: TrainingResultData,
    val previousOverallState: NciStateLevel,
    val newOverallState: NciStateLevel,
    val previousFunctionScore: Int?,
    val newFunctionScore: Int,
    val function: NciFunction,
    val completedAtMs: Long
)
