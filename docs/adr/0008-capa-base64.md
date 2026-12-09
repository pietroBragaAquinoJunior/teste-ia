# Capas de livro em base64 no PostgreSQL

A capa do **Livro** é enviada pelo front e armazenada como base64 numa coluna do PostgreSQL, junto com o MIME type. Não há object storage no MVP. Limites: apenas `image/jpeg`, `image/png` ou `image/webp`, até 2 MB depois de decodificada; o front redimensiona antes de enviar.

**Considered Options**: MinIO/S3 (descartado por enquanto: mais um serviço no Compose e mais configuração); URL externa (descartada: o **Dono** teria de hospedar a imagem em outro lugar). O custo aceito é o inchaço do banco (~33% do base64) e backups maiores.
