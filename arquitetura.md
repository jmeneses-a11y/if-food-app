# Arquitetura do sistema IF-FOOD

## 1. Visão geral

O IF-FOOD é uma aplicação web desenvolvida em Java com Spring Boot. No código atual, a aplicação está organizada em um único projeto executável (abordagem monolítica), com responsabilidades distribuídas entre controlador, entidades, repositórios e páginas web.

## 2. Diagrama simplificado

![Diagrama da arquitetura do IF-FOOD](diagrama-arquitetura.png)

Fluxo resumido: o usuário interage com as páginas Thymeleaf; as requisições HTTP chegam ao `AppController`; o controlador utiliza as entidades e os repositórios para executar operações e acessar o banco H2; por fim, retorna uma página ao navegador.

## 3. Responsabilidade dos componentes

### Interface web (View)

As páginas ficam em `demo/src/main/resources/templates/` e utilizam Thymeleaf, HTML, CSS e Bootstrap. Os arquivos identificados são `index.html`, `login.html`, `pedidos.html` e `vendedor.html`. Essa parte apresenta as informações e formulários com os quais o usuário interage.

### Controlador (Controller)

A classe `AppController`, localizada em `demo/src/main/java/com/example/demo/controller/`, recebe as requisições web e coordena as operações. Entre os mapeamentos identificados estão página inicial, login, cadastro de usuário, cadastro/atualização/exclusão de produtos, reserva e atualização de status de pedidos.

No código atual, parte da lógica de operação está concentrada diretamente no controlador. Não foi identificada uma camada `Service` separada.

### Modelo (Model)

As classes de modelo representam os principais dados do sistema:

- `Usuario`: dados do usuário, incluindo nome, e-mail institucional, matrícula, telefone e tipo de usuário.
- `Produto`: informações do produto, como nome, sabor, preço, quantidade, estado de atividade, foto e vendedor.
- `Pedido`: informações da reserva/pedido, como comprador, produto, quantidade, horário de retirada, forma de pagamento e status.

### Repositórios (Repository)

Os repositórios utilizam Spring Data JPA e `JpaRepository` para acessar os dados:

- `UsuarioRepository`
- `ProdutoRepository`
- `PedidoRepository`

Eles oferecem operações de persistência e consultas utilizadas pelo controlador.

### Banco de dados

O projeto utiliza H2 em memória, configurado em `demo/src/main/resources/application.properties`, com a URL `jdbc:h2:mem:iffooddb`. O Spring Data JPA/Hibernate faz o mapeamento entre as entidades Java e as tabelas do banco. Como a configuração é em memória, os dados são temporários e normalmente são perdidos quando a aplicação é encerrada.

## 4. Comunicação entre os componentes

1. O usuário acessa uma página pelo navegador.
2. A página envia uma requisição HTTP para uma rota da aplicação.
3. O `AppController` recebe a requisição e coordena a operação solicitada.
4. Quando precisa consultar ou alterar informações, o controlador utiliza o repositório correspondente.
5. O repositório acessa o banco H2 por meio do Spring Data JPA.
6. O controlador prepara os dados de resposta e retorna uma página Thymeleaf ao navegador.

A interface não acessa o banco de dados diretamente; o acesso é feito no backend, por meio dos repositórios.

## 5. Padrão arquitetural e justificativa

O projeto pode ser descrito como uma aplicação **monolítica**, com organização que utiliza conceitos do padrão **MVC (Model-View-Controller)**.

- **Model:** entidades `Usuario`, `Produto` e `Pedido`.
- **View:** páginas Thymeleaf.
- **Controller:** classe `AppController`.

O acesso a dados é realizado por repositórios Spring Data JPA. Essa organização é adequada ao escopo acadêmico e ao tamanho atual do projeto, pois mantém a aplicação em uma estrutura única e permite identificar responsabilidades principais sem acrescentar a complexidade operacional de microsserviços.

**Observação sobre a implementação atual:** embora o projeto utilize conceitos MVC, parte da lógica está concentrada no `AppController`, e não há uma camada de serviços independente identificada no código analisado. Essa separação poderia ser aprimorada futuramente caso o sistema cresça.
