# uninter.projeto-desenvolvimento-back-end
Projeto: Desenvolvimento Back-end / Disciplina de projeto multidiscplinar / trilha backend




# Raízes do Nordeste - API Back-end

API REST desenvolvida em Spring Boot para o projeto multidisciplinar do curso de ADS da UNINTER. O sistema é um "mock" que simula a operação de uma rede de franquias de culinária do nordeste, contemplando multicanalidade, controle de estoque, fidelização, auditoria e pagamentos simulado via 'mock'.


## 🚀 Tecnologias Utilizadas
* linugagem Java 17
* Spring Boot 3 (Web, Data JPA, Security)
* banco de dados MySQL 8
* JWT (Autenticação)
* Swagger/OpenAPI (Documentação)
* Docker e Docker Compose para rodar a aplicação


## ⚙️ Como Executar o Projeto

### Opção 1: Usando Docker (RECOMENDADO)
Certifique-se de ter o Docker e o Docker Compose instalados.
1. Certifique-se de não estar com as portas 8080 e 3306 ocupadas ou se preferir altere as portas no docker compose.
2. Na raiz do projeto, executar: `docker compose up --build`. 
- Versão do docker compose utilizada: Docker Compose version v2.35.1 (para verificar utilize: `docker compose version` ou `docker-compose version`)
- Obs: versões antigas do docker compose usavam o comando com hífen  `docker-compose up --build`
3. O Docker irá compilar o projeto automaticamente e subir a API e o banco.
-  para verificar se o banco 'uninter_projeto_back_end' foi criado: `docker exec -it raizes-nordeste-mysql mysql -uroot -proot -e "SHOW DATABASES;`"
- em caso de problemas, analise e execute:
   - `docker compose down`   : remove os containers, mas preserva os dados do volume.
   - `docker compose down -v`: remove os containers e os volumes, apagando os dados persistidos.
   - `docker compose up --build`: reconstrói novamente a imagem da API e inicia os serviços.
4. A API estará disponível em: `http://localhost:8080/api` e a documentação em `http://localhost:8080/api/swagger-ui.html`


### Opção 2: Execução Local (Manual)
1. Certifique-se de ter o MySQL rodando na porta `3307` e crie o banco `uninter_backend`.
2. Configure as credenciais no arquivo `src/main/resources/application.properties`.
3. Rode a aplicação pela sua IDE ou via terminal: `mvn spring-boot:run`


## 🔑 Acesso Inicial (Seed)
Ao iniciar a aplicação pela primeira vez, um usuário administrador é criado automaticamente para facilitar os testes:
* **E-mail:** admin@raizes.com
* **Senha:** admin123
Este usuário e senha deve ser utilizado na rota /api/auth/login, que está disponível no swagger


## 📖 Documentação da API (Swagger)
Com a aplicação rodando, acesse o Swagger para visualizar e testar todos os endpoints:
* URL: `http://localhost:8080/api/swagger-ui.html`


## 🧪 Testes (Postman)
A coleção de serviços Rest está disponível no arquivo [docs/swagger/Uninter-ADS-Projeto-BackEnd.postman_collection.json](docs/swagger/Uninter-ADS-Projeto-BackEnd.postman_collection.json) 
Esta coleção de serviços contam com os cenários de "testes positivos e negativos", conforme um dos requisitos descritos para este trabalho.


## 📌 Principais Funcionalidades
* **Autenticação:** Login com JWT e controle de acesso por perfis (ADMIN, CLIENTE, COZINHA).
* **Multicanalidade:** Registro da origem do pedido (APP, TOTEM, BALCAO, PICKUP, WEB).
* **Pedidos e Pagamentos:** Fluxo completo com integração a gateway de pagamento simulado (Mock) e rollback de estoque em caso de recusa.
* **Cardápio por Unidade:** Consulta de produtos disponíveis com base no estoque local.
* **Fidelização:** Acúmulo e resgate de pontos.
* **Auditoria:** Registro de ações sensíveis em banco de dados.

### 👨‍💻 Autor
Herbert Souza



### Padrões: 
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