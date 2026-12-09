# Biblioteca Particular

Plataforma multi-dono para administrar bibliotecas particulares de livros físicos.
Existe um único tipo de conta — o **Usuário** —, que pode criar no máximo uma **Biblioteca** e/ou pegar **Livros** emprestados.
O **Acervo** de toda **Biblioteca** é público para consulta; o empréstimo exige aprovação do **Dono**.

## Language

**Usuário**:
Conta global na plataforma. É o único tipo de pessoa no sistema; não há distinção de tipo entre quem cria uma **Biblioteca** e quem pega **Livros** emprestados.
_Avoid_: conta, pessoa, cliente

**Biblioteca**:
Coleção de **Livros** físicos criada por um **Usuário**. É a unidade de isolamento de dados da plataforma.
_Avoid_: acervo, coleção, estante

**Dono**:
O **Usuário** que criou uma **Biblioteca**; no máximo uma por usuário. Não é um papel nem um tipo de conta.
_Avoid_: proprietário, administrador, bibliotecário

**Leitor**:
O **Usuário** que retira um **Livro** emprestado de uma **Biblioteca** que não é a sua. Qualquer **Usuário** pode ser **Leitor**; não é um papel nem um tipo de conta.
_Avoid_: cliente, membro

**Acervo**:
Conjunto de **Livros** de uma **Biblioteca**.
_Avoid_: catálogo, coleção

**Livro**:
Obra física de uma **Biblioteca**, identificada por título e autor, com número de páginas e estado de conservação. Sua disponibilidade é binária: disponível ou indisponível para empréstimo.
_Avoid_: exemplar, título, obra

**Empréstimo**:
Cessão temporária de um **Livro** a um **Leitor**, com prazo e devolução. Nasce como solicitação e só se torna ativo após aprovação do **Dono**. O **Dono** não pode emprestar para si mesmo; para tirar um **Livro** de circulação, ele o marca como indisponível.
_Avoid_: aluguel, locação, retirada

**Estado de conservação**:
Condição física de um **Livro** (por exemplo, novo, bom, regular, danificado).
_Avoid_: condição, qualidade
