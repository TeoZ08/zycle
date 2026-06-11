# Zycle

Sistema desktop em Java Swing para apoio à locação de bicicletas.

## Tecnologias

- Java
- Swing
- FlatLaf como Look and Feel moderno, com fallback para Nimbus

## Como executar

Requer um JDK instalado e disponível no PATH.

Compile o projeto:

```sh
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
```

Copie os assets para o diretório compilado, caso execute fora da IDE:

```sh
mkdir -p out/br/ufms/zycle/view/assets
cp src/br/ufms/zycle/view/assets/* out/br/ufms/zycle/view/assets/
```

Execute a aplicação:

```sh
java -cp "out:lib/*" br.ufms.zycle.App
```

## Acesso

Credenciais cadastradas para a primeira iteração:

- Administrador: `admin` / `123`
- Funcionário: `func` / `123`

## Dados iniciais

A base de clientes inicia vazia. Os clientes são cadastrados pelo operador durante o uso do sistema.

A frota inicial de bicicletas e os funcionários de acesso ficam centralizados em `model.dao.GerenciadorBD`, simulando a base de dados da primeira iteração.

## Arquitetura MVC

O projeto segue a separação:

```text
View -> ZycleController -> Model
```

- `view`: telas Swing, componentes visuais, entrada do usuário e mensagens.
- `controller`: contém somente `ZycleController`, responsável por mediar a View, controlar navegação e encaminhar solicitações ao Model.
- `model`: entidades de domínio, regras de negócio, Gerenciadoras GRASP e persistência em memória.

Pacotes principais:

```text
src/br/ufms/zycle/controller/ZycleController.java
src/br/ufms/zycle/model/negocio/GerenciadoraLogin.java
src/br/ufms/zycle/model/negocio/GerenciadoraLocacao.java
src/br/ufms/zycle/model/negocio/GerenciadoraDevolucao.java
src/br/ufms/zycle/model/dao/GerenciadorBD.java
```

## Logo e assets

A logo transparente fica em:

```text
src/br/ufms/zycle/view/assets/zycle_logo_sem_fundo.png
```

O JPG original foi mantido como fallback:

```text
src/br/ufms/zycle/view/assets/zycle_logo.jpg
```

## Funcionalidades

- Login de funcionário
- Troca de usuário sem reiniciar o aplicativo
- Resumo operacional
- Cadastro de clientes
- Consulta da frota
- Registro de locação
- Registro de devolução
