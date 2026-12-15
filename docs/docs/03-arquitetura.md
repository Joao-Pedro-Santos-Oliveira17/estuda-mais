PROJETO DE DESENVOLVIMENTO DE SOFTWARE (PDS)

3ª ENTREGA — ARQUITETURA

1.	Diagrama simplificado da arquitetura do sistema

A Plataforma Organizadora de Estudos utiliza uma arquitetura dividida em três componentes principais: interface, servidor e banco de dados.

As tecnologias utilizadas no desenvolvimento são HTML, Java e MySQL.

- Interface (HTML): responsável pela estrutura e apresentação das páginas do sistema, permitindo a interação dos usuários com a plataforma.
- Servidor (Java): responsável pelo processamento das informações, execução das funcionalidades e comunicação com o banco de dados.
- Banco de dados (MySQL): responsável por armazenar e organizar as informações dos usuários, disciplinas, tarefas e avaliações.

2.	Responsabilidade dos principais componentes

Interface — HTML

O HTML é utilizado para estruturar as páginas da plataforma, apresentando as informações e funcionalidades disponíveis para os usuários. Por meio da interface, estudantes, professores e administradores podem acessar o sistema e realizar suas atividades.

Servidor — Java

O Java é responsável pelo processamento das solicitações realizadas pelos usuários. Ele executa as operações do sistema, como cadastro de tarefas, organização de disciplinas e gerenciamento das informações.



Banco de dados — MySQL

O MySQL é utilizado para armazenar os dados da plataforma, incluindo informações dos usuários, disciplinas, tarefas, avaliações e demais registros necessários para o funcionamento do sistema.

3.	Comunicação entre os componentes

A comunicação entre os componentes acontece da seguinte forma:

Primeiramente, o usuário acessa a plataforma por meio da interface desenvolvida em HTML. Ao realizar alguma ação, como cadastrar uma tarefa ou consultar uma disciplina, a solicitação é encaminhada ao servidor desenvolvido em Java.

O Java processa a solicitação e, quando necessário, realiza uma consulta ou atualização no banco de dados MySQL. Após o processamento, o resultado é retornado para a interface, permitindo que o usuário visualize as informações.

Assim, os três componentes trabalham em conjunto para garantir o funcionamento da Plataforma Organizadora de Estudos.

4.	Padrão arquitetural adotado

O padrão arquitetural utilizado como referência para a organização do sistema é o Cliente-Servidor, com separação entre interface, processamento e armazenamento de dados.

Esse padrão permite dividir as responsabilidades entre os componentes, facilitando a organização, a manutenção e futuras melhorias na plataforma.

A escolha é adequada porque o sistema é uma plataforma web que permite aos usuários acessar funcionalidades por meio de uma interface, enquanto o processamento das informações é realizado em Java e os dados são armazenados no MySQL.




5.	Atualização e consolidação das entregas anteriores no GitHub

As entregas de PDS devem ser organizadas no mesmo repositório GitHub utilizado pela equipe na disciplina de Programação para Internet.
