# Sem reservas; disponibilidade binária

Não existe fila de reserva. Um **Livro** está disponível ou indisponível para empréstimo; a indisponibilidade decorre de empréstimo ativo ou de marcação manual do **Dono**. Isso elimina a entidade `Reserva` e evita estados concorrentes entre “emprestado” e “reservado”.

**Considered Options**: fila de reserva para livros emprestados (adiada; com uma cópia por livro, gera esperas longas e exige notificação).
