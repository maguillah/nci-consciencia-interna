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
