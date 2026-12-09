# Empréstimo por solicitação e aprovação, sem cadastro de leitores

Um **Usuário** solicita o empréstimo de um **Livro** e o **Dono** aprova ou recusa. Não existe cadastro prévio de leitores nem *membership*: o vínculo nasce no próprio **Empréstimo**. O **Dono** não pode emprestar para si mesmo; quando quer tirar um **Livro** de circulação, apenas o marca como indisponível. O **Empréstimo** percorre `solicitado → ativo → devolvido`, ou `recusado`/`cancelado`.

**Considered Options**: exigir que o Dono pré-cadastrasse leitores antes de qualquer solicitação (rejeitado: atrito desnecessário e uma entidade "membro" que não agrega ao domínio); permitir que o Dono emprestasse para si com aprovação automática (rejeitado: confunde disponibilidade com empréstimo e distorce o histórico).
