# Formato Markdown de decks — FlashingCard

Cada arquivo `.md` representa um **deck**. A importação via arquivo é o fluxo principal de criação de conteúdo.

## Frontmatter (opcional)

```yaml
---
title: Nome do Deck
revealDelaySeconds: 3
---
```

| Campo | Descrição |
|-------|-----------|
| `title` | Nome do deck. Se omitido, usa o nome do arquivo. |
| `revealDelaySeconds` | Segundos antes de liberar **Ver resposta** (0–300). Default: `3`. |

## Cards

1. Cards separados por uma linha contendo apenas `---`.
2. Dentro de cada card, frente e verso separados por uma linha contendo apenas `???`.
3. Conteúdo em Markdown; fórmulas com `$...$` (inline) ou `$$...$$` (bloco).

## Exemplo

```markdown
---
title: Geometria Básica
revealDelaySeconds: 5
---

Qual a relação de Pitágoras?

???

Para um triângulo retângulo: $a^2 + b^2 = c^2$

---

Defina o Teorema de Tales.

???

$$
\frac{DE}{BC} = \frac{AD}{AB}
$$
```

## LaTeX na tela

O app renderiza LaTeX com Markwon + JLatexMath. Inline `$...$` e bloco `$$...$$` são suportados.  
Internamente, delimitadores inline são normalizados para bloco quando necessário para garantir renderização estável no Compose (`AndroidView`).

## Reimportação

Ao reimportar um `.md` em um deck existente, **todos os cards do deck são substituídos** pelo conteúdo do arquivo (título e timer do frontmatter também são atualizados).

## Sample

- Repositório: [`sample_decks/geometria.md`](../sample_decks/geometria.md)
- Bundle do app (seed no 1º launch): `app/src/main/assets/geometria.md`
