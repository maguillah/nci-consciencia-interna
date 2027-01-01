package com.example.data.content

import com.example.data.model.SimulationChoice
import com.example.data.model.SimulationItem
import com.example.data.model.SimulationLayer

object SimulationsRepository {
    val all: List<SimulationItem> = listOf(
        // 10 EXEMPLOS REAIS DO MANUSCRITO
        SimulationItem(
            id = 1, number = 1, title = "Algo me disse para não ir",
            context = "Você está pronto para sair para um compromisso à noite, mas surge um incômodo silencioso e constante sem causa óbvia.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Ignorar tudo e sair correndo para não atrasar.", SimulationLayer.IMPULSO, "A pressa atropela o sinal interno. Mesmo sem incidente grave, você segue tenso e menos atento.", 10),
                SimulationChoice("Parar 1 minuto, checar o corpo e verificar se há risco real ou dado faltando.", SimulationLayer.NCI, "O NCI abre espaço para checar detalhes objetivos (tempo, local, segurança) antes de ir ou remarcar.", 40),
                SimulationChoice("Listar logicamente prós e contras sem observar a sensação física.", SimulationLayer.CONSCIENTE, "Boa análise formal, mas pode deixar passar pistas sutis de contexto percebidas pelo corpo.", 25)
            ),
            reflection = "O 'algo me disse' não é misticismo: pode ser leitura silenciosa de sinais que o consciente ainda não organizou em frases."
        ),
        SimulationItem(
            id = 2, number = 2, title = "Quase fiz besteira",
            context = "No auge da irritação você está prestes a apertar 'Enviar' em uma mensagem dura que pode destruir uma parceria.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Enviar agora mesmo para desabafar.", SimulationLayer.IMPULSO, "Alívio de 5 segundos seguido de arrependimento duradouro e quebra de confiança.", 10),
                SimulationChoice("Parar o dedo antes de tocar, bloquear a tela e esperar 2 minutos.", SimulationLayer.NCI, "O microfreio salva a relação. Ao reler mais calmo, você percebe que o tom estava desproporcional.", 45),
                SimulationChoice("Reescrever o texto inteiro três vezes tentando vencer no argumento.", SimulationLayer.CONSCIENTE, "Menos agressivo, mas ainda guiado pela urgência de responder já.", 25)
            ),
            reflection = "Quase fazer besteira é exatamente a janela onde o NCI aparece como última barreira mental."
        ),
        SimulationItem(
            id = 3, number = 3, title = "Procurar o celular que está perto",
            context = "Você procura o celular com pressa, revira gavetas, até perceber segundos depois que ele está bem na sua frente.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Acelerar ainda mais e irritar-se com a própria desatenção.", SimulationLayer.IMPULSO, "A pressa estreita a visão e esconde o objeto evidente.", 10),
                SimulationChoice("Parar 2 segundos, respirar e ampliar o olhar sem tensão.", SimulationLayer.NCI, "A desaceleração devolve percepção periférica e você encontra o celular quase imediatamente.", 40),
                SimulationChoice("Fazer um roteiro mental lógico de todos os cômodos.", SimulationLayer.CONSCIENTE, "Ajuda, mas funciona melhor depois que a agitação baixa.", 25)
            ),
            reflection = "Aceleração emocional bloqueia até a visão simples. O microfreio restaura a atenção."
        ),
        SimulationItem(
            id = 4, number = 4, title = "Conversa que viraria briga",
            context = "Alguém altera o tom de voz durante uma conversa importante e solta uma frase injusta.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Devolver no mesmo tom para não parecer fraco.", SimulationLayer.IMPULSO, "A discussão escala rápido e o assunto principal se perde em mágoas.", 10),
                SimulationChoice("Sustentar 2 segundos de silêncio e responder mais baixo e devagar.", SimulationLayer.NCI, "O contraste de ritmo desarma a escalada e preserva o respeito mútuo.", 45),
                SimulationChoice("Trazer dez argumentos técnicos para provar que está certo.", SimulationLayer.CONSCIENTE, "Racional, mas pode soar defensivo se dito sem calma prévia.", 25)
            ),
            reflection = "Quem controla o próprio tempo controla a temperatura da conversa."
        ),
        SimulationItem(
            id = 5, number = 5, title = "Corpo que para antes do carro",
            context = "Ao atravessar a rua distraído, seu corpo freia instantaneamente meio segundo antes de um carro surgir em velocidade.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Seguir andando no automático olhando para a tela.", SimulationLayer.IMPULSO, "Risco extremo por excesso de estímulo digital.", 5),
                SimulationChoice("Obedecer à trava física, olhar com calma e só atravessar seguro.", SimulationLayer.NCI, "Integração rápida entre alerta pré-lógico e proteção imediata.", 45),
                SimulationChoice("Parar no meio para pensar de onde veio o carro.", SimulationLayer.CONSCIENTE, "Lento demais na emergência física; primeiro proteja o corpo.", 20)
            ),
            reflection = "No perigo físico, o NCI age como alerta rápido que entrega tempo valioso ao corpo."
        ),
        SimulationItem(
            id = 6, number = 6, title = "Pessoa estranha",
            context = "Você entra em um lugar e uma pessoa sorridente lhe faz uma proposta apressada, mas seu corpo fica rígido sem razão clara.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Aceitar logo para não parecer desconfiado ou sem educação.", SimulationLayer.IMPULSO, "A pressão social vence o sinal de cautela e aumenta sua vulnerabilidade.", 10),
                SimulationChoice("Agradecer com educação, recusar decidir agora e ganhar distância.", SimulationLayer.NCI, "Sem hostilidade nem ingenuidade: o NCI protege sua margem de segurança.", 45),
                SimulationChoice("Fazer várias perguntas longas tentando decifrar a pessoa na hora.", SimulationLayer.CONSCIENTE, "Útil apenas se mantiver espaço seguro e sem compromisso imediato.", 25)
            ),
            reflection = "Educação nunca exige ignorar um alerta interno de cautela."
        ),
        SimulationItem(
            id = 7, number = 7, title = "Pressentimento lógico",
            context = "Um contrato parece bom no papel, mas algo silencioso diz que há uma cláusula escondida ou um ponto mal explicado.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Assinar rápido porque o vendedor disse que a oferta acaba hoje.", SimulationLayer.IMPULSO, "Falsa urgência induz erro caro.", 10),
                SimulationChoice("Respeitar o alerta, levar o documento para revisar no dia seguinte.", SimulationLayer.NCI, "A calma revela detalhes pequenos que a pressa apagaria.", 45),
                SimulationChoice("Confiar apenas no resumo apresentado verbalmente.", SimulationLayer.CONSCIENTE, "Análise incompleta sem verificação direta.", 20)
            ),
            reflection = "O pressentimento lógico nasce de pequenas incoerências que o NCI capta antes da leitura detalhada."
        ),
        SimulationItem(
            id = 8, number = 8, title = "Sentir que deve esperar",
            context = "Você quer resolver uma pendência agora mesmo, mas surge uma sensação firme e tranquila de que amanhã será melhor.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Forçar a resolução hoje só para tirar da frente.", SimulationLayer.IMPULSO, "Gera retrabalho e respostas piores por exaustão ou falta de dados.", 10),
                SimulationChoice("Definir horário claro no dia seguinte e descansar sem culpa.", SimulationLayer.NCI, "Timing maduro preserva energia e melhora o resultado.", 40),
                SimulationChoice("Adiar indefinidamente sem marcar data.", SimulationLayer.CONSCIENTE, "Evita o erro hoje, mas vira procrastinação se não tiver prazo.", 20)
            ),
            reflection = "Esperar com propósito não é fugir; é dar tempo à clareza."
        ),
        SimulationItem(
            id = 9, number = 9, title = "Solução que aparece do nada",
            context = "Você está travado há horas em um problema complexo e começa a ficar frustrado.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Insistir irritado na mesma tela por mais duas horas.", SimulationLayer.IMPULSO, "A fadiga aumenta e reduz a criatividade.", 10),
                SimulationChoice("Fazer uma pausa silenciosa de 5 minutos sem celular.", SimulationLayer.NCI, "Ao baixar o ruído, a conexão certa emerge com simplicidade.", 45),
                SimulationChoice("Abrir dez tutoriais ao mesmo tempo buscando atalho.", SimulationLayer.CONSCIENTE, "Mais informação nem sempre resolve excesso de ruído.", 25)
            ),
            reflection = "Silêncio produtivo permite que a mente reorganize padrões em segundo plano."
        ),
        SimulationItem(
            id = 10, number = 10, title = "Grandes decisões prontas",
            context = "Após meses pensando em uma mudança grande, você acorda com uma certeza serena, sem euforia nem pânico.",
            isManuscriptCore = true,
            choices = listOf(
                SimulationChoice("Ignorar a clareza e voltar para a dúvida eterna.", SimulationLayer.IMPULSO, "O medo de errar paralisa o movimento legítimo.", 15),
                SimulationChoice("Checar os fatos concretos e dar o primeiro passo estruturado.", SimulationLayer.NCI, "Polo liberador do NCI: calma unida à coragem prática.", 45),
                SimulationChoice("Largar tudo no mesmo instante sem planejamento.", SimulationLayer.CONSCIENTE, "Coragem sem plano aumenta o risco desnecessário.", 20)
            ),
            reflection = "Quando a decisão vem com paz firme e sobrevive à análise dos fatos, o NCI e a razão estão alinhados."
        ),
        // 8 SITUAÇÕES COTIDIANAS EXTRAS (11..18)
        SimulationItem(
            id = 11, number = 11, title = "Provocação direta",
            context = "Alguém solta uma piada irônica em público mirando você e espera reação imediata.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Retrucar com ofensa pior.", SimulationLayer.IMPULSO, "Perde o respeito da sala e alimenta o provocador.", 10),
                SimulationChoice("Olhar tranquilo, sorrir de leve e voltar ao assunto.", SimulationLayer.NCI, "A calma tira o combustível da provocação.", 45),
                SimulationChoice("Fazer uma longa explicação de por que não gostou.", SimulationLayer.CONSCIENTE, "Pode parecer defensivo no calor do momento.", 25)
            ),
            reflection = "Não pegar a isca é uma das formas mais fortes de autorregulação."
        ),
        SimulationItem(
            id = 12, number = 12, title = "Discussão em família",
            context = "Um assunto antigo volta à tona durante o almoço e os ânimos sobem rápido.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Lembrar erros de anos atrás para vencer.", SimulationLayer.IMPULSO, "Abre feridas velhas e estraga o encontro.", 10),
                SimulationChoice("Propor respirar e conversar só sobre o ponto de hoje.", SimulationLayer.NCI, "Foco no presente protege o vínculo familiar.", 45),
                SimulationChoice("Levantar e sair batendo a porta.", SimulationLayer.CONSCIENTE, "Evita grito, mas deixa o clima pesado sem fechamento.", 20)
            ),
            reflection = "Separar passado de presente reduz metade da tensão."
        ),
        SimulationItem(
            id = 13, number = 13, title = "Impulso de compra online",
            context = "Às 23h aparece uma 'promoção relâmpago' de algo que você não planejava comprar.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Finalizar em um clique para não perder.", SimulationLayer.IMPULSO, "Troca tranquilidade financeira por dopamina de 10 minutos.", 10),
                SimulationChoice("Fechar o app e esperar até amanhã às 12h.", SimulationLayer.NCI, "O Teste de Recompensa quebra a hipnose da urgência.", 45),
                SimulationChoice("Pesquisar se está mais barato em outra loja agora.", SimulationLayer.CONSCIENTE, "Ainda mantém você dentro do ciclo da compra noturna.", 25)
            ),
            reflection = "Se ainda for necessário amanhã descansado, aí sim decida."
        ),
        SimulationItem(
            id = 14, number = 14, title = "Vontade de explodir no trânsito",
            context = "Você é fechado bruscamente por outro carro enquanto está atrasado.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Acelerar atrás para fechar o outro carro.", SimulationLayer.IMPULSO, "Risco real de acidente e violência.", 5),
                SimulationChoice("Frear firme, soltar o ar longo e manter distância segura.", SimulationLayer.NCI, "Você protege a própria vida e segue em paz.", 45),
                SimulationChoice("Ficar buzinando por dois quarteirões.", SimulationLayer.CONSCIENTE, "Apenas aumenta a própria adrenalina.", 15)
            ),
            reflection = "Nunca entregue sua segurança ao erro do outro."
        ),
        SimulationItem(
            id = 15, number = 15, title = "Mensagem impulsiva na madrugada",
            context = "Você acorda cansado e sente vontade de mandar um desabafo enorme para alguém.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Enviar tudo agora.", SimulationLayer.IMPULSO, "Pela manhã o arrependimento costuma ser imediato.", 10),
                SimulationChoice("Escrever num rascunho privado e revisar após dormir.", SimulationLayer.NCI, "Descarrega a mente sem ferir ninguém.", 45),
                SimulationChoice("Apagar tudo e tentar forçar o sono irritado.", SimulationLayer.CONSCIENTE, "Evita o erro, mas mantém tensão acumulada.", 25)
            ),
            reflection = "De madrugada o NCI está sob fadiga máxima."
        ),
        SimulationItem(
            id = 16, number = 16, title = "Crítica injusta no trabalho",
            context = "Um gestor aponta uma falha em um relatório que você entregou corretamente.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Responder ríspido dizendo que ele não leu direito.", SimulationLayer.IMPULSO, "Gera atrito hierárquico desnecessário.", 10),
                SimulationChoice("Pausar 2s e mostrar com calma a página exata com os dados.", SimulationLayer.NCI, "Firmeza objetiva sem agressividade fortalece sua credibilidade.", 45),
                SimulationChoice("Concordar calado assumindo erro que não cometeu.", SimulationLayer.CONSCIENTE, "Evita conflito imediato, mas prejudica sua imagem.", 20)
            ),
            reflection = "Fatos ditos com calma têm muito mais força do que raiva."
        ),
        SimulationItem(
            id = 17, number = 17, title = "Pressão para dizer sim na hora",
            context = "Pedem que você assuma um compromisso grande agora mesmo: 'É só responder sim!'",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Dizer sim por medo de desapontar.", SimulationLayer.IMPULSO, "Sobrecarga e ressentimento futuro.", 10),
                SimulationChoice("Pedir até o fim do dia para olhar sua agenda com calma.", SimulationLayer.NCI, "Limite saudável preserva qualidade das entregas.", 45),
                SimulationChoice("Dizer não de forma seca sem ouvir detalhes.", SimulationLayer.CONSCIENTE, "Rápido, mas pode fechar uma boa oportunidade.", 25)
            ),
            reflection = "O microfreio protege seu tempo e sua palavra."
        ),
        SimulationItem(
            id = 18, number = 18, title = "Procrastinação disfarçada de cansaço",
            context = "Você precisa começar uma tarefa importante, mas surge vontade súbita de ver vídeos curtos.",
            isManuscriptCore = false,
            choices = listOf(
                SimulationChoice("Abrir o feed 'só por 2 minutos'.", SimulationLayer.IMPULSO, "Meia hora depois você está mais cansado e culpado.", 10),
                SimulationChoice("Fazer apenas 5 minutos da tarefa após respirar fundo.", SimulationLayer.NCI, "O polo liberador quebra a inércia com suavidade.", 45),
                SimulationChoice("Planejar uma tabela perfeita de metas para começar amanhã.", SimulationLayer.CONSCIENTE, "Adia a execução disfarçando com planejamento.", 20)
            ),
            reflection = "Muitas vezes a mente não está exausta; está apenas evitando o desconforto inicial."
        )
    )
}
