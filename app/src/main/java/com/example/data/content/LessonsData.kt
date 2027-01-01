package com.example.data.content

import com.example.data.model.Lesson
import com.example.data.model.LessonCategory

object LessonsPart1 {
    val items: List<Lesson> = listOf(
        Lesson(
            id = 1,
            code = "Abertura",
            title = "Manifesto da Terceira Camada",
            subtitle = "Apresentação da teoria e do método de Carlos César Gabriel dos Santos",
            category = LessonCategory.ABERTURA,
            readMinutes = 2,
            summary = "Entre o impulso automático e o pensamento racional existe uma terceira camada funcional: o Núcleo de Consciência Interna (NCI).",
            bodyParagraphs = listOf(
                "Esta obra apresenta o Núcleo de Consciência Interna (NCI), teoria e método autoral desenvolvidos por Carlos César Gabriel dos Santos a partir da observação prática de como pessoas travam no medo, explodem na raiva ou sentem um freio silencioso segundos antes de cometer um erro grave.",
                "O nome exato da teoria é Núcleo de Consciência Interna; a sigla NCI é apenas sua abreviação. Não se trata de dogma, misticismo nem tratamento médico, mas de um modelo conceitual e prático para compreender e treinar a janela entre o estímulo e a ação.",
                "Quando alguém diz 'algo me segurou', está descrevendo exatamente a atuação funcional do NCI: uma pausa pré-lógica que reduz a velocidade do impulso e abre espaço para a razão avaliar a realidade."
            ),
            keyPoints = listOf(
                "Três camadas: Subconsciente Impulsivo, NCI e Consciente Racional.",
                "O NCI atua como freio interno, alerta pré-lógico e modulador.",
                "Autoria exclusiva: Carlos César Gabriel dos Santos."
            )
        ),
        Lesson(
            id = 2,
            code = "Cap. 1",
            title = "Definição do NCI",
            subtitle = "O que é o Núcleo de Consciência Interna",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "O NCI é a camada intermediária de proteção e calibração cognitiva.",
            bodyParagraphs = listOf(
                "O Núcleo de Consciência Interna (NCI) é definido como a terceira camada cognitiva, posicionada entre o subconsciente impulsivo e o consciente racional. Sua função central é impedir que reações brutas tomem o controle do corpo e da fala antes de uma checagem mínima.",
                "Ele não substitui o raciocínio nem apaga as emoções. Em vez disso, organiza o tempo interno para que a pessoa não seja apenas uma resposta mecânica às provocações, aos medos ou aos prazeres imediatos."
            ),
            keyPoints = listOf(
                "Posição: intermediário entre impulso e razão.",
                "Natureza: camada funcional treinável no cotidiano.",
                "Efeito visível: o 'algo me segurou' antes da ação."
            )
        ),
        Lesson(
            id = 3,
            code = "Cap. 2",
            title = "Arquitetura das Três Camadas",
            subtitle = "Impulso, NCI e Consciente em operação conjunta",
            category = LessonCategory.CAPITULOS,
            readMinutes = 3,
            summary = "A mente humana pode ser compreendida na interação dinâmica de três camadas distintas.",
            bodyParagraphs = listOf(
                "Na base está o Subconsciente Impulsivo: rápido, reativo, movido por hábitos antigos, defesa imediata e busca de alívio ou prazer instantâneo. Ele dispara sinais antes mesmo que a pessoa perceba.",
                "No meio está o Núcleo de Consciência Interna (NCI): silencioso, rápido o bastante para interceptar o impulso, capaz de criar uma micro-pausa e emitir alerta corporal pré-lógico.",
                "No topo está o Consciente Racional: analítico, lento, responsável por argumentar, planejar e executar escolhas complexas quando recebe espaço sem ruído emocional excessivo."
            ),
            keyPoints = listOf(
                "Camada 1 — Impulso: velocidade alta, baixa análise.",
                "Camada 2 — NCI: freio, filtro e recalibração.",
                "Camada 3 — Consciente: decisão deliberada e estratégica."
            )
        ),
        Lesson(
            id = 4,
            code = "Cap. 3",
            title = "Função e Pilares do NCI",
            subtitle = "Estabilidade, clareza, freio e coragem calibrada",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Os pilares sustentam o equilíbrio entre contenção excessiva e impulsividade cega.",
            bodyParagraphs = listOf(
                "Segundo o método de Carlos César Gabriel dos Santos, o NCI opera sobre quatro pilares práticos: percepção antecipada do sinal interno, pausa deliberada (freio), avaliação silenciosa de risco e liberação calibrada da ação.",
                "Um NCI forte não deixa a pessoa apática. Ele contém o excesso quando há raiva ou precipitação, e libera firmeza e coragem quando o medo paralisa uma atitude necessária."
            ),
            keyPoints = listOf(
                "Frear o impulso destrutivo.",
                "Alertar antes da lógica verbal.",
                "Liberar coragem quando o medo trava a ação."
            )
        ),
        Lesson(
            id = 5,
            code = "Cap. 4",
            title = "O Fluxo em Seis Etapas",
            subtitle = "Da percepção do estímulo à execução consciente",
            category = LessonCategory.CAPITULOS,
            readMinutes = 3,
            summary = "Toda ação madura percorre um ciclo de seis etapas mediado pelo NCI.",
            bodyParagraphs = listOf(
                "1) Estímulo externo ou interno; 2) Disparo inicial do subconsciente impulsivo; 3) Alerta pré-lógico e microfreio do NCI; 4) Leitura corporal rápida (o corpo trava ou flui?); 5) Entrega organizada ao consciente racional; 6) Decisão executada com menor risco de arrependimento.",
                "Quando a etapa 3 falha por cansaço ou falta de treino, a pessoa salta direto do estímulo para a reação, gerando decisões que ela mesma reprova minutos depois."
            ),
            keyPoints = listOf(
                "Estímulo -> Impulso -> Freio NCI -> Leitura Corporal -> Consciente -> Ação.",
                "Treinar o fluxo torna a etapa 3 cada vez mais rápida."
            )
        ),
        Lesson(
            id = 6,
            code = "Cap. 5",
            title = "Os Dez Casos da Vida Real",
            subtitle = "O NCI em situações reconhecíveis por qualquer pessoa",
            category = LessonCategory.CAPITULOS,
            readMinutes = 3,
            summary = "Dez episódios cotidianos revelam o núcleo interno funcionando na prática.",
            bodyParagraphs = listOf(
                "O manuscrito documenta dez casos clássicos: (1) algo me disse para não ir; (2) quase fiz besteira; (3) procurar o celular que está bem perto; (4) conversa que viraria briga; (5) corpo que para antes do carro; (6) pessoa estranha; (7) pressentimento lógico; (8) sentir que deve esperar; (9) solução que aparece do nada; (10) grandes decisões que já nascem prontas.",
                "Todos os dez casos estão disponíveis como simulações jogáveis na aba Simular deste aplicativo para você vivenciar as consequências por camada."
            ),
            keyPoints = listOf(
                "Fenômenos cotidianos frequentemente confundidos com sorte ou acaso.",
                "Podem ser observados, registrados no Diário e treinados."
            )
        ),
        Lesson(
            id = 7,
            code = "Cap. 6",
            title = "Filtro, Alerta Pré-Lógico e Modulação",
            subtitle = "Como o NCI regula a intensidade da resposta",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "O filtro reduz o ruído antes que ele domine o pensamento consciente.",
            bodyParagraphs = listOf(
                "O alerta pré-lógico ocorre antes de frases completas se formarem na mente. É um aperto sutil no peito, uma hesitação na mão ou a sensação repentina de que 'algo não fecha'.",
                "Já a modulação ajusta a força da reação: impede que um aborrecimento pequeno receba uma resposta desproporcional e impede que uma ameaça real seja ignorada por excesso de racionalização."
            ),
            keyPoints = listOf(
                "Filtro seleciona o que merece atenção.",
                "Alerta pré-lógico antecede o raciocínio verbal.",
                "Modulação calibra a intensidade do ato."
            )
        ),
        Lesson(
            id = 8,
            code = "Cap. 7",
            title = "Microdecisões e Microfreios",
            subtitle = "O poder acumulado dos pequenos ajustes diários",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Grandes desastres começam com pequenos impulsos sem freio.",
            bodyParagraphs = listOf(
                "O dia comum é formado por centenas de microdecisões: responder imediatamente ou esperar cinco segundos, interromper alguém ou escutar, clicar em comprar ou fechar a tela.",
                "O microfreio é a habilidade de inserir 1 a 2 segundos de silêncio em cada uma dessas encruzilhadas. Praticado de forma repetida, ele transforma a personalidade prática sem exigir força de vontade hercúlea."
            ),
            keyPoints = listOf(
                "Pequenas pausas repetidas constroem grande autodomínio.",
                "Mais eficaz do que tentar se controlar apenas na crise."
            )
        ),
        Lesson(
            id = 9,
            code = "Cap. 8",
            title = "Alto Risco e a Janela de 2 Segundos",
            subtitle = "O espaço crítico que decide o desfecho",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Dois segundos separam a reação arrependida da resposta lúcida.",
            bodyParagraphs = listOf(
                "Em situações de alto risco emocional ou físico, o organismo tende a entrar em disparo automático. A janela de 2 segundos é o intervalo mínimo proposto pelo método de Carlos César Gabriel dos Santos para interromper esse automatismo.",
                "Não se trata de paralisia, mas de ganhar tempo suficiente para o cérebro sair do modo reativo puro e ativar a avaliação do contexto real."
            ),
            keyPoints = listOf(
                "Primeiros 2 segundos concentram o maior risco de erro impulsivo.",
                "Respirar uma vez curta já abre essa janela."
            )
        ),
        Lesson(
            id = 10,
            code = "Cap. 9",
            title = "Os Quatro Conflitos Internos",
            subtitle = "Quando diferentes forças disputam o comando",
            category = LessonCategory.CAPITULOS,
            readMinutes = 3,
            summary = "Compreender o conflito reduz a confusão na hora de decidir.",
            bodyParagraphs = listOf(
                "Os quatro conflitos internos descritos no método são: (1) Impulso vs NCI (querer agir agora vs sentir que deve frear); (2) Medo vs Coragem calibrada (travar vs avançar com lucidez); (3) Emoção vs Razão (sentir uma coisa e saber outra); (4) Prazer imediato vs Resultado futuro.",
                "Nomear qual dos quatro conflitos está acontecendo já ativa o distanciamento necessário para escolher melhor."
            ),
            keyPoints = listOf(
                "Conflito 1: Impulso x Freio NCI.",
                "Conflito 2: Medo x Coragem.",
                "Conflito 3: Emoção x Razão.",
                "Conflito 4: Agora x Futuro."
            )
        ),
        Lesson(
            id = 11,
            code = "Cap. 10",
            title = "Ciência por Trás do NCI",
            subtitle = "Base conceitual e hipóteses abertas à investigação",
            category = LessonCategory.CAPITULOS,
            readMinutes = 3,
            summary = "O modelo dialoga com conceitos da neurociência sem se declarar provado.",
            bodyParagraphs = listOf(
                "Carlos César Gabriel dos Santos propõe o NCI como teoria e hipótese funcional compatível com descobertas sobre controle inibitório, interocepção e tomada de decisão sob incerteza.",
                "Com rigor e honestidade, o autor reforça que o NCI ainda não é ciência comprovada nem substitui acompanhamento psicológico ou médico. Ele serve como modelo organizador e programa de treino observável."
            ),
            keyPoints = listOf(
                "Diálogo com controle inibitório e leitura corporal.",
                "Postura científica: propor hipóteses testáveis, nunca prometer certezas absolutas."
            )
        ),
        Lesson(
            id = 12,
            code = "Cap. 11",
            title = "Natureza Dual do NCI",
            subtitle = "Frear quando explode e liberar quando trava",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "A mesma camada exerce duas forças complementares.",
            bodyParagraphs = listOf(
                "Muitas técnicas tratam apenas de acalmar. O NCI apresenta natureza dual: de um lado, é o freio que segura a raiva, o gasto impulsivo e a palavra dura; de outro, é o liberador que empurra com calma quando o medo congela uma decisão legítima.",
                "Equilíbrio significa nem ser dominado pela explosão nem ser aprisionado pela hesitação crônica."
            ),
            keyPoints = listOf(
                "Polo A: Contenção e proteção contra impulsos.",
                "Polo B: Firmeza e coragem contra paralisia."
            )
        ),
        Lesson(
            id = 13,
            code = "Cap. 12",
            title = "Prevenção de Erros Graves",
            subtitle = "A última barreira mental antes do impacto",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Um único freio certo pode evitar meses de consequências.",
            bodyParagraphs = listOf(
                "Um insulto enviado por mensagem, um contrato assinado na pressa ou uma manobra imprudente no trânsito duram poucos segundos, mas custam caro por muito tempo.",
                "Como última barreira mental, o NCI não precisa acertar 100% das vezes; se evitar apenas os erros graves que mudam rumos, já transforma profundamente a qualidade de vida."
            ),
            keyPoints = listOf(
                "Foco especial em decisões irreversíveis.",
                "Proteção contra o efeito dominó do impulso."
            )
        ),
        Lesson(
            id = 14,
            code = "Cap. 13",
            title = "O Terceiro Sistema de Inteligência",
            subtitle = "Além do QI lógico e da reação emocional pura",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Inteligência de regulação une corpo, contexto e razão.",
            bodyParagraphs = listOf(
                "Pessoas brilhantes intelectualmente ainda cometem erros impulsivos graves. Isso revela que apenas raciocínio lógico não basta quando a pressão sobe.",
                "O NCI é descrito como um terceiro sistema de inteligência voltado para timing, leitura silenciosa do momento e coordenação entre sensação e escolha racional."
            ),
            keyPoints = listOf(
                "Saber o que é certo não garante fazer o que é certo sob pressão.",
                "O NCI preenche a lacuna entre saber e executar."
            )
        ),
        Lesson(
            id = 15,
            code = "Cap. 14",
            title = "Da Infância à Vida Adulta",
            subtitle = "Como o freio interno amadurece com o tempo",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Na infância o impulso domina; a maturidade fortalece a terceira camada.",
            bodyParagraphs = listOf(
                "Crianças reagem quase imediatamente ao que sentem porque ainda não desenvolveram plenamente os circuitos de inibição. Na adolescência, a busca por recompensa imediata costuma falar mais alto que o alerta interno.",
                "Na vida adulta, o amadurecimento do NCI depende tanto do ambiente quanto do treino consciente. Idade cronológica sozinha não garante freio interno."
            ),
            keyPoints = listOf(
                "Desenvolvimento gradual exige exemplos e prática.",
                "Adultos podem fortalecer o NCI em qualquer idade."
            )
        ),
        Lesson(
            id = 16,
            code = "Cap. 15",
            title = "NCI e Personalidade",
            subtitle = "Por que duas pessoas reagem de modos tão diferentes",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "A força habitual do NCI molda temperamento prático e confiabilidade.",
            bodyParagraphs = listOf(
                "Alguns indivíduos parecem naturalmente serenos sob pressão, enquanto outros explodem com facilidade. Em vez de rotular isso como destino fixo, o método propõe observar o grau de desenvolvimento do NCI.",
                "Hábitos de pausa, sono adequado e ambiente menos caótico alteram diretamente a expressão diária da personalidade."
            ),
            keyPoints = listOf(
                "Temperamento não é prisão definitiva.",
                "Constância na pausa cria nova assinatura comportamental."
            )
        ),
        Lesson(
            id = 17,
            code = "Cap. 16",
            title = "NCI e Traumas",
            subtitle = "Quando o alarme dispara alto demais",
            category = LessonCategory.CAPITULOS,
            readMinutes = 3,
            summary = "Experiências marcantes podem deixar o alerta interno hipersensível.",
            bodyParagraphs = listOf(
                "Após vivências dolorosas ou assustadoras, o sistema de defesa pode disparar alarmes mesmo em situações seguras. O método diferencia um freio útil de uma trava causada por trauma.",
                "Aviso fundamental: traumas profundos exigem cuidado profissional qualificado. O NCI não substitui psicoterapia nem tratamento médico, servindo apenas como apoio educativo para autopercepção."
            ),
            keyPoints = listOf(
                "Alerta exagerado pode ser reflexo defensivo antigo.",
                "Busque profissional de saúde diante de sofrimento intenso."
            )
        ),
        Lesson(
            id = 18,
            code = "Cap. 17",
            title = "Percepção como Fronteira Tecnológica",
            subtitle = "Atenção humana na era do excesso de estímulos",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Aplicativos modernos disputam a janela de 2 segundos antes do NCI agir.",
            bodyParagraphs = listOf(
                "Notificações, vídeos curtos e alertas constantes treinam a mente para responder imediatamente. Essa aceleração enfraquece a capacidade natural de pausar.",
                "Compreender e proteger a percepção humana é uma das grandes fronteiras do nosso tempo: quem controla sua própria pausa preserva autonomia."
            ),
            keyPoints = listOf(
                "Estímulo contínuo gera resposta automática.",
                "Silêncio programado devolve nitidez ao NCI."
            )
        ),
        Lesson(
            id = 19,
            code = "Cap. 18",
            title = "Dinâmica de Erros e Bugs Mentais",
            subtitle = "Por que repetimos falhas mesmo sabendo o risco",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Atalhos emocionais enganam o raciocínio quando estamos com pressa.",
            bodyParagraphs = listOf(
                "O manuscrito chama de 'bugs mentais' os desvios previsíveis: decidir com raiva, confundir urgência com importância, acreditar na primeira narrativa da mente ou tentar consertar um erro cometendo outro erro maior logo em seguida.",
                "Reconhecer o padrão em tempo real permite interromper o ciclo com a correção em 5 passos."
            ),
            keyPoints = listOf(
                "Erro + mais impulso = erro ampliado.",
                "Identificar o bug é o primeiro passo para recalibrar."
            )
        ),
        Lesson(
            id = 20,
            code = "Cap. 19",
            title = "NCI Não é Instinto Animal",
            subtitle = "Distinção clara entre reflexo biológico e consciência interna",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Instinto reage para sobreviver; NCI pausa para escolher com inteligência.",
            bodyParagraphs = listOf(
                "O instinto animal funciona em circuito fechado: luta, fuga ou congelamento. Já o NCI observa o próprio instinto e pergunta silenciosamente se aquela reação faz sentido no contexto atual.",
                "Se você sente vontade de fugir de uma conversa difícil, o instinto empurra para fora; o NCI consegue manter você sentado, calmo e presente."
            ),
            keyPoints = listOf(
                "Instinto executa automaticamente.",
                "NCI avalia e modula o próprio impulso."
            )
        ),
        Lesson(
            id = 21,
            code = "Cap. 20",
            title = "Identificando o NCI no Dia a Dia",
            subtitle = "Sinais corporais e mentais discretos",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Aprender o seu próprio 'sinal de aviso' muda o jogo.",
            bodyParagraphs = listOf(
                "Cada pessoa percebe o alerta do NCI de forma sutil: tensão rápida no maxilar, peso leve no peito, vontade repentina de ficar em silêncio, respiração mais funda ou o pensamento curto 'espera um pouco'.",
                "Registrar esses sinais no Diário do NCI revela padrões individuais muito claros ao longo das semanas."
            ),
            keyPoints = listOf(
                "Observe o corpo antes de observar a opinião.",
                "O sinal do NCI costuma ser sereno, não dramático."
            )
        ),
        Lesson(
            id = 22,
            code = "Cap. 21",
            title = "NCI vs Subconsciente Emocional",
            subtitle = "Como diferenciar tempestade de bússola",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "A emoção grita e exige urgência; o NCI fala baixo e pede pausa.",
            bodyParagraphs = listOf(
                "Um teste simples proposto na teoria é observar o tom interno: quando a mente diz 'responde agora ou você vai sair por baixo!', geralmente é o subconsciente emocional. Quando surge um silêncio firme dizendo 'espera, veja melhor', costuma ser o NCI.",
                "A diferença prática está na pressa: o impulso quer pressa; o NCI tolera o tempo."
            ),
            keyPoints = listOf(
                "Urgência exagerada aponta para impulso.",
                "Clareza tranquila aponta para o NCI."
            )
        ),
        Lesson(
            id = 23,
            code = "Cap. 22",
            title = "O Diálogo Silencioso",
            subtitle = "Conversando consigo mesmo sem ruído excessivo",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Três perguntas breves organizam a mente em poucos segundos.",
            bodyParagraphs = listOf(
                "O diálogo silencioso não é ficar debatendo por horas. São perguntas curtas feitas na pausa: 'O que eu estou prestes a fazer?', 'Isso vem do impulso ou de clareza?' e 'Como vou ver essa escolha amanhã?'.",
                "Quanto mais simples o diálogo, maior a chance de funcionar em momentos reais de pressão."
            ),
            keyPoints = listOf(
                "Curto, direto e sem drama.",
                "Transforma reação em escolha consciente."
            )
        ),
        Lesson(
            id = 24,
            code = "Cap. 23",
            title = "Prevenção de Erros Humanos",
            subtitle = "Segurança, atenção e responsabilidade prática",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "A maioria das falhas graves envolve excesso de confiança e pressa.",
            bodyParagraphs = listOf(
                "No trabalho, no trânsito e na vida financeira, erros humanos raramente acontecem apenas por ignorância. Frequentemente nascem quando a pessoa acelera no momento em que deveria checar.",
                "O microfreio de 1 a 2 segundos funciona como uma camada simples e gratuita de segurança pessoal."
            ),
            keyPoints = listOf(
                "Pressa artificial multiplica falhas.",
                "Checagem rápida salva tempo e recursos."
            )
        ),
        Lesson(
            id = 25,
            code = "Cap. 24",
            title = "Fadiga do NCI",
            subtitle = "Por que o freio interno enfraquece no fim do dia",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Cansaço, privação de sono e excesso de estímulos drenam o freio.",
            bodyParagraphs = listOf(
                "Assim como um músculo, o NCI cansa. No fim de uma jornada desgastante ou depois de horas de notificações e discussões, decisões simples ficam mais impulsivas.",
                "Por isso existem protocolos antifadiga específicos neste aplicativo: micro-pausas de 1 segundo, organização mental, redução de estímulos, atenção focada e mapeamento de gatilhos."
            ),
            keyPoints = listOf(
                "Evite grandes decisões quando estiver exausto.",
                "Micro-pausas recuperam parte da lucidez."
            )
        ),
        Lesson(
            id = 26,
            code = "Cap. 25",
            title = "Comportamento Social",
            subtitle = "Escuta, firmeza e menos reatividade nas relações",
            category = LessonCategory.CAPITULOS,
            readMinutes = 2,
            summary = "Um NCI treinado muda a qualidade das conversas difíceis.",
            bodyParagraphs = listOf(
                "Grande parte dos conflitos sociais escala porque ambos respondem ao tom de voz antes de ouvir o conteúdo. Quem segura o primeiro segundo quebra o ciclo de agressão.",
                "Firmeza serena transmite respeito muito melhor do que gritos ou submissão ansiosa."
            ),
            keyPoints = listOf(
                "Não devolva provocação no mesmo ritmo.",
                "Respostas neutras ou conciliadoras protegem o vínculo."
            )
        )
    )
}
