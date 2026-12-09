# IF-FOOD

Sistema web acadêmico para divulgação de produtos e gerenciamento de reservas/pedidos.

## Tecnologias identificadas no projeto

- Java 17
- Spring Boot 4.1.2
- Spring MVC / Web
- Thymeleaf
- Spring Data JPA
- Banco de dados H2 em memória
- Maven
- HTML, CSS e Bootstrap nas páginas web

## Organização do código

O código da aplicação está na pasta `demo/`.

- `controller/`: recebe as requisições web e coordena as operações (`AppController`).
- `model/`: contém as entidades `Usuario`, `Produto` e `Pedido`.
- `repository/`: contém os repositórios JPA usados para acessar os dados.
- `resources/templates/`: contém as páginas Thymeleaf (`index.html`, `login.html`, `pedidos.html` e `vendedor.html`).
- `resources/application.properties`: contém as configurações da aplicação e do banco H2.

## Como executar

É necessário ter o Java 17 instalado.

No terminal, entre na pasta `demo/` e execute:

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux/macOS

```bash
./mvnw spring-boot:run
```

Depois, abra `http://localhost:8080` no navegador.

## Banco de dados

O projeto está configurado para utilizar o H2 em memória, com o nome `iffooddb`. A configuração está em `demo/src/main/resources/application.properties`. Como o banco é em memória, os dados não são persistidos depois que a aplicação é encerrada.

O console H2 está habilitado na configuração atual. O endereço configurado é `http://localhost:8080/h2-console`.

## Documentação

- [Arquitetura do sistema](docs/arquitetura.md)
- [Diagrama da arquitetura](docs/diagrama-arquitetura.png)
- [Processo de desenvolvimento](docs/processo-desenvolvimento.md)

## Equipe

- Juliana Damasceno Meneses
- Maria Eduarda
- Letycia Lauanna

Projeto acadêmico desenvolvido em equipe.
