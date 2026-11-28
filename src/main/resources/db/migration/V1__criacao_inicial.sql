CREATE TABLE `estoque` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `quantidade` int NOT NULL,
  `produto_id` bigint NOT NULL,
  `unidade_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKh201uorwvq9pjj4dsvjyo73ft` (`produto_id`),
  KEY `FKq14urt8skk9ie66pqv2u7aeay` (`unidade_id`),
  CONSTRAINT `FKh201uorwvq9pjj4dsvjyo73ft` FOREIGN KEY (`produto_id`) REFERENCES `produto` (`id`),
  CONSTRAINT `FKq14urt8skk9ie66pqv2u7aeay` FOREIGN KEY (`unidade_id`) REFERENCES `unidade` (`id`),
  CONSTRAINT `estoque_chk_1` CHECK ((`quantidade` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `pagamento` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `data_processamento` datetime(6) NOT NULL,
  `status` enum('APROVADO','PENDENTE','RECUSADO') NOT NULL,
  `transacao_id` varchar(50) DEFAULT NULL,
  `pedido_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKsc46s3wc046ujpdoumidm4cr7` (`pedido_id`),
  CONSTRAINT `FKthad9tkw4188hb3qo1lm5ueb0` FOREIGN KEY (`pedido_id`) REFERENCES `pedido` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `item_pedido` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `preco_unitario` decimal(6,2) NOT NULL,
  `quantidade` int NOT NULL,
  `pedido_id` bigint NOT NULL,
  `produto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK60ym08cfoysa17wrn1swyiuda` (`pedido_id`),
  KEY `FKtk55mn6d6bvl5h0no5uagi3sf` (`produto_id`),
  CONSTRAINT `FK60ym08cfoysa17wrn1swyiuda` FOREIGN KEY (`pedido_id`) REFERENCES `pedido` (`id`),
  CONSTRAINT `FKtk55mn6d6bvl5h0no5uagi3sf` FOREIGN KEY (`produto_id`) REFERENCES `produto` (`id`),
  CONSTRAINT `item_pedido_chk_1` CHECK (((`quantidade` <= 50) and (`quantidade` >= 1)))
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci


CREATE TABLE `log_auditoria` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `acao` enum('CRIACAO_PEDIDO','FIDELIZACAO','MUDANCA_STATUS','RESGATE_PONTOS') NOT NULL,
  `data_hora` datetime(6) NOT NULL,
  `detalhes` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci


CREATE TABLE `pedido` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `canal_pedido` enum('APP','BALCAO','PICKUP','TOTEM','WEB') NOT NULL,
  `data_criacao` datetime(6) NOT NULL,
  `status` enum('AGUARDANDO_PAGAMENTO','CANCELADO','EM_PREPARO','ENTREGUE','PAGO','PRONTO') NOT NULL,
  `valor_total` decimal(6,2) NOT NULL,
  `cliente_id` bigint NOT NULL,
  `unidade_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK37ms39e5dvx6m05hftvx9uavk` (`cliente_id`),
  KEY `FKebwwmc3b2lf1946xq60d71wyd` (`unidade_id`),
  CONSTRAINT `FK37ms39e5dvx6m05hftvx9uavk` FOREIGN KEY (`cliente_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `FKebwwmc3b2lf1946xq60d71wyd` FOREIGN KEY (`unidade_id`) REFERENCES `unidade` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci


CREATE TABLE `produto` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `disponivel` bit(1) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `preco` decimal(6,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKhdot1xprktyi4sf2onvllkmkd` (`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci


CREATE TABLE `unidade` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `endereco` varchar(256) NOT NULL,
  `nome` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKpflv9g7miv2o2a48vyrswctv5` (`endereco`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

CREATE TABLE `usuario` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `consentimento_lgpd` bit(1) NOT NULL,
  `data_consentimento` datetime(6) NOT NULL,
  `email` varchar(255) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `perfil` enum('ADMIN','ATENDENTE','CLIENTE','COZINHA','GERENTE') NOT NULL,
  `senha` varchar(255) NOT NULL,
  `pontos` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5171l57faosmj8myawaucatdw` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
