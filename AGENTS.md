# PampaTickets Mobile

## Escopo e tarefas

O app é o trabalho final da disciplina, feito por Marco e Igor. O escopo, as tarefas e quem faz cada uma estão no [ROADMAP.md](ROADMAP.md).

- **Leia o ROADMAP.md antes de começar** qualquer implementação e confira a qual tarefa (ID) o pedido corresponde.
- **Não mude a API.** O app usa só o que o backend já oferece. Se algo depender de endpoint novo, avise em vez de contornar.
- Não implemente o que está em "Fora do escopo da disciplina" sem pedido explícito.
- Ao pegar uma tarefa, troque o status dela para `Em andamento`. No merge, marque `Feita`.
- Telas novas ficam em arquivos novos (`ui/fotos/`). Nos arquivos que já existem, mexa só no necessário para ligar a tela.

## Estilo de código

O código precisa ser explicado na apresentação do trabalho. Escreva pensando em quem vai ler e explicar depois.

- **Simples antes de esperto.** Prefira a solução mais direta que funcione: sem abstrações, camadas ou bibliotecas novas que a tarefa não exija. Siga os padrões que já existem no projeto (ViewModel + `StateFlow`, repositórios em `data/`, telas em Compose).
- **Nomes que explicam.** Variáveis, funções e parâmetros com nomes descritivos em português, como no resto do código (`eventoSelecionado`, `carregarFotos`, `enviandoFoto`). Nada de abreviações ou nomes genéricos como `x`, `tmp`, `data`, `res`.
- **Comente o que não é óbvio.** Cada tela, ViewModel e repositório novo começa com um comentário curto dizendo para que serve. Dentro do código, comente o porquê de decisões e regras de negócio (ex.: por que a galeria exige login). Não comente o óbvio linha a linha.
- **Funções pequenas e com uma responsabilidade.** Se uma função de tela ficar longa, separe em funções menores com nomes claros.
- Evite construções de Kotlin difíceis de explicar quando uma forma simples resolve (cadeias longas de `let`/`also`/`run`, operadores sobrecarregados, extensões genéricas).
- Comentários e nomes novos seguem essas regras. Não reescreva código antigo só para comentar; melhore o que você estiver mexendo.

## Commits e pull requests

Esta regra vale para qualquer assistente de IA (Claude, Grok, Copilot, Codex, Gemini ou outro modelo):

- **Não adicione co-autoria nos commits.** Nada de `Co-Authored-By:` ou trailer equivalente citando um modelo ou ferramenta de IA.
- **Não adicione assinatura de IA** nas mensagens de commit nem na descrição de pull requests (por exemplo, "Generated with ...").
- O autor do commit é sempre a pessoa dona do repositório, usando a configuração de git dela.
