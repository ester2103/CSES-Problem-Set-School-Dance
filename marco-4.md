# Marco 4: Adaptação e integração

**Problema:** Baile Escolar (emparelhamento máximo em grafo bipartido)
**Linguagem:** Java
**Referência:** `FordFulkerson` do algs4 (Sedgewick e Wayne)

## 1. Visão geral da integração

O programa lê a instância do enunciado, monta a rede de fluxo do Marco 1 e entrega essa rede ao `FordFulkerson` de referência, sem modificá-lo. Depois lê o resultado direto das arestas da rede.

```
entrada (n, m, k, pares)
        │
        ▼
BaileEscolar.java  ── monta FlowNetwork (s → meninos → meninas → t, capacidade 1)
        │
        ▼
FordFulkerson (algs4, sem alterações) ── BFS no grafo residual, aumenta o fluxo
        │
        ▼
BaileEscolar.java  ── r = valor do fluxo; duplas = arestas menino→menina com fluxo 1
        │
        ▼
saída (r e as r duplas)
```

**Numeração dos vértices:** `s = 0`, meninos `1..n`, meninas `n+1..n+m`, `t = n+m+1`. Para o exemplo (`n=3`, `m=2`), isso dá `s=0`, meninos 1 a 3, meninas 4 e 5 e `t=6`, a mesma numeração usada no rastreamento do Marco 3.

**Ordem de inserção das arestas:** primeiro `s → menino`, depois os pares na ordem da entrada, depois `menina → t`. Isso reproduz exatamente as arestas e0 a e8 do Marco 3, então o programa percorre os mesmos caminhos do rastreamento manual e produz a saída do exemplo do enunciado.

## 2. Alterações realizadas e justificativas

| # | Alteração | Justificativa |
|---|---|---|
| 1 | **Criado `src/BaileEscolar.java`** (classe adaptadora) | O `main` do `FordFulkerson` de referência gera uma rede aleatória (`new FlowNetwork(V, E)`) e imprime o fluxo em outro formato. O problema exige ler `n m k` e os pares da entrada padrão, modelar o grafo bipartido com `s` e `t`, e imprimir `r` seguido das duplas. Essa lógica é do problema, não do algoritmo, então fica fora da biblioteca. |
| 2 | **`Bag`, `FlowEdge`, `FlowNetwork` e `FordFulkerson` mantidos sem nenhuma alteração** | Preserva a fidelidade à implementação de referência e mantém válido o rastreamento do Marco 3, que se baseia exatamente nesse código. Os arquivos são idênticos aos enviados (conferido com `cmp`; hashes SHA-256 na seção 6). |
| 3 | **Adicionadas as dependências diretas que não vieram no envio:** `Queue`, `StdIn`, `StdOut`, `In`, `StdRandom` | Sem elas o projeto não compila (ver seção 3). Foram mantidas inteiras no repositório, como pede o marco, em vez de reescritas. |
| 4 | **Nas dependências adicionadas, a única mudança é a linha `package`:** `edu.princeton.cs.algs4` → `algs4` | Os arquivos de referência recebidos usam `package algs4;`. Sem essa troca, as classes ficariam em pacotes diferentes e não se enxergariam. O restante do código não foi tocado. |
| 5 | **O adaptador usa `StdIn` e `StdOut` do algs4** para entrada e saída | Reaproveita dependências que já precisam estar no repositório, sem criar um segundo caminho de E/S. Com `k ≤ 1000`, o custo é irrelevante (medido na seção 5). |
| 6 | **`r` é calculado com `(int) Math.round(maxflow.value())`** | `value()` devolve `double`. Com capacidades inteiras o valor é exato, mas o arredondamento evita depender disso para imprimir um inteiro. |
| 7 | **As duplas são lidas das arestas, percorrendo os meninos de 1 a `n`:** `e.from() == a && e.flow() > 0` | Fluxo 1 em `menino → menina` é uma dupla. O filtro `e.from() == a` descarta a aresta `s → a`, que também está em `adj(a)`. Percorrer em ordem de menino torna a saída determinística. |
| 8 | **Execução com `java -ea`** | O `FordFulkerson` só confere a otimalidade (`check`: fluxo viável e valor do corte igual ao fluxo) dentro de um `assert`. Sem `-ea`, essa conferência não roda. |

Os métodos `main` das classes de referência foram deixados como estão. Eles não são usados pelo adaptador.

## 3. Dependências diretas mantidas no repositório

| Arquivo | Quem usa | Para quê |
|---|---|---|
| `FordFulkerson.java` | `BaileEscolar` | Algoritmo de fluxo máximo (referência) |
| `FlowNetwork.java` | `FordFulkerson`, `BaileEscolar` | Rede com listas de adjacência |
| `FlowEdge.java` | `FordFulkerson`, `FlowNetwork`, `BaileEscolar` | Aresta com capacidade e fluxo |
| `Bag.java` | `FlowNetwork` | Lista de adjacência de cada vértice |
| `Queue.java` | `FordFulkerson` | Fila FIFO da BFS (`hasAugmentingPath`) |
| `StdIn.java` | `Bag` (`main`), `BaileEscolar` | Leitura da entrada padrão |
| `StdOut.java` | `Bag`, `FlowEdge`, `FlowNetwork`, `FordFulkerson` (`main`), `BaileEscolar` | Saída padrão |
| `In.java` | `FlowNetwork` (construtor `FlowNetwork(In)`) | Leitura de arquivo |
| `StdRandom.java` | `FlowNetwork` (construtor `FlowNetwork(V, E)`) | Rede aleatória |

`In`, `StdRandom`, `StdIn`, `StdOut` e `Queue` não dependem de outras classes do algs4, então esse conjunto é suficiente para compilar.

**Origem dos cinco arquivos adicionados:** `https://raw.githubusercontent.com/kevin-wayne/algs4/master/src/main/java/edu/princeton/cs/algs4/<Classe>.java`, baixados em 01/12/2026 (branch `master`). O hash do commit não foi registrado, porque a consulta à API do GitHub falhou durante o trabalho. O algs4 é distribuído sob GPL v3, e os avisos de copyright foram mantidos nos arquivos.

## 4. Estrutura do repositório

```
.
├── README.md
├── run.sh                  compila e executa o exemplo
├── src/
│   ├── BaileEscolar.java   adaptador (código novo)
│   └── algs4/              referência e dependências
│       ├── FordFulkerson.java  FlowNetwork.java  FlowEdge.java  Bag.java   (sem alterações)
│       └── Queue.java  StdIn.java  StdOut.java  In.java  StdRandom.java    (só a linha package)
├── tests/
│   ├── exemplo.in          exemplo do enunciado
│   ├── exemplo.out         saída esperada
│   └── verificar.py        verificação automática (semente fixa)
└── docs/
    ├── marco-4.md          este documento
    └── execucao.log        execução registrada
```

## 5. Execução reproduzível

**Requisitos:** Java 17 ou superior (testado com OpenJDK 21) e Python 3 (só para `verificar.py`).

**Exemplo do enunciado:**

```bash
./run.sh
```

Se houver `javac`, o script usa o `javac`. Se o ambiente tiver só o JRE, usa o módulo `jdk.compiler` (`java -m jdk.compiler/com.sun.tools.javac.Main`), que foi o caso do ambiente em que isto foi registrado.

Comandos equivalentes, passo a passo:

```bash
mkdir out
javac -d out src/algs4/*.java src/BaileEscolar.java
java -ea -cp out BaileEscolar < tests/exemplo.in
```

**Saída obtida:**

```
2
1 2
3 1
```

É idêntica ao exemplo do enunciado e a `tests/exemplo.out`.

**Verificação automática:**

```bash
python3 tests/verificar.py
```

Com semente fixa (2026), o script gera 152 instâncias: 120 pequenas (com pares repetidos), 30 médias, o caso mínimo `1 1 1` e o caso máximo `n = m = 500`, `k = 1000`. Para cada uma, executa o programa Java e confere:

1. as duplas existem na entrada;
2. nenhum menino nem menina se repete;
3. o número de linhas é igual a `r`;
4. `r` é igual ao emparelhamento máximo calculado por um algoritmo independente (Kuhn, em Python).

**Resultado registrado** (`docs/execucao.log`, 01/12/2026, OpenJDK 21.0.13, Python 3.12.3):

```
caso maximo (n=m=500, k=1000): r = 386, tempo = 0.27 s
152 instancias verificadas: todas validas e otimas.
maior tempo de execucao observado (inclui JVM): 0.27 s
```

O maior tempo, já incluindo a inicialização da JVM, é bem menor que o limite de 1 s. Como o programa roda com `-ea`, o `check` do `FordFulkerson` também foi executado em todas as instâncias, e nenhuma falhou.

## 6. Conferência dos arquivos de referência

`cmp` contra os arquivos enviados: `Bag`, `FlowEdge`, `FlowNetwork` e `FordFulkerson` sem alterações. SHA-256:

```
c45f3d23dfac9cd29b808c737a8edfffe3069ba512ae749aeb09bfcca24f8c25  Bag.java
49588623687ad23c7d2a36f8f35554b45ddf7f6c1e4892df8b65dc02669ca881  FlowEdge.java
38bc0665917e4aa29f451b808f0a3185607d1ca83c83a52ca2028a906310de0d  FlowNetwork.java
22fcd03b44dede3791d78e7c5d351707ec58040c10fb2e907e9e956210ef313b  FordFulkerson.java
```

Para conferir no repositório: `sha256sum src/algs4/{Bag,FlowEdge,FlowNetwork,FordFulkerson}.java`.

## 7. Complexidade da solução integrada

Mesma análise do Marco 2, com a BFS do algs4: no máximo `F ≤ min(n, m) ≤ 500` aumentos, cada um com custo `O(V + E)`, sendo `V = n + m + 2 ≤ 1002` e `E = n + k + m ≤ 2000`. Isso dá cerca de `1,5 · 10⁶` operações no pior caso. O espaço é `O(V + E)`. O tempo medido no caso máximo (0,27 s com a JVM) confirma o limite com folga.
