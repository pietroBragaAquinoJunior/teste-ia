# Conta única: Dono e Leitor são relações, não papéis

Existe um único tipo de conta, o **Usuário**. **Dono** e **Leitor** não são papéis nem tipos de conta: são relações — o usuário que criou uma biblioteca e o usuário que pegou um livro emprestado. Decidimos isso para não duplicar identidade: a mesma pessoa pode criar uma biblioteca e também pegar livros emprestados em outras.

**Considered Options**: contas separadas para Dono e Leitor (rejeitado: a mesma pessoa precisaria de duas contas e de dois logins).
