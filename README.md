# uninter.projeto-desenvolvimento-back-end
Projeto: Desenvolvimento Back-end / Disciplina de projeto multidiscplinar / trilha backend



  - <b>Observações sobre os <i>Design Patterns</i> deste projeto</b>: 
    - seguindo o padrão DDD
    - o básico sobre os controllers e servicess: os Controllers lidam com DTO's, já as Services lidam com as Entidades.
    - DDD não significa colocar todas as regras nas entidades. Algumas regras poderiam pertencer a "serviços de domínio", especialmente quando envolvem mais de uma entidade ou agregado. Porém, não foi o caso deste projeto. 
    - Agregados distintos em <i>Pedido</i> e <i>Produto</i> (conceito DDD)
      - Agregado Pedido
        - Pedido (raiz)
        - ItemPedido (pertence ao Pedido)
      - Agregado Produto
        - Produto (raiz)
    
      Logo, o relacionamento entre ItemPedido e Produto não significa que ambos pertençam ao mesmo agregado. Eles são "orquestrados" em application/service/PedidoService