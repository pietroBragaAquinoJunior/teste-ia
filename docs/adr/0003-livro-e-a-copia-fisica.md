# O Livro é a cópia física

Não modelamos `Livro` (obra) separado de `Exemplar` (cópia). Como cada título tem exatamente uma cópia, o **Livro** é a própria cópia física e carrega estado de conservação e disponibilidade binária (`disponível` ou `indisponível` para empréstimo). Duas cópias do mesmo título são cadastradas como dois **Livros**.

**Considered Options**: separar obra e exemplar numa relação 1:1 (rejeitado: indireção sem benefício enquanto a regra de uma cópia por título valer).
