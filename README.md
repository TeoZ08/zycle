# Zycle

Sistema desktop em Java Swing para apoio à locação de bicicletas.

## Tecnologias

- Java
- Swing
- FlatLaf como Look and Feel moderno, com fallback para Nimbus
- SQLite via JDBC (`lib/sqlite-jdbc-3.53.2.0.jar`)

## Como executar

Requer um JDK instalado e disponível no PATH.

Compile o projeto:

```sh
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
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

No Windows, use:

```bat
java -cp "out;lib/*" br.ufms.zycle.App
```

## Acesso

Credenciais cadastradas para a primeira iteração:

- Administrador: `admin` / `123`
- Funcionário: `func` / `123`

## Dados iniciais

A base de clientes inicia vazia. Os clientes são cadastrados pelo operador durante o uso do sistema.

Na primeira execução, o banco SQLite é criado automaticamente em `data/zycle.db`. Os funcionários e as bicicletas iniciais são inseridos somente quando as respectivas tabelas estão vazias; clientes começam sem registros. O arquivo do banco não é versionado.

O driver utilizado é `sqlite-jdbc-3.53.2.0.jar` (Xerial SQLite JDBC). As senhas dos usuários iniciais são protegidas com PBKDF2WithHmacSHA256, salt aleatório e comparação segura.

Os valores monetários são persistidos como `NUMERIC` e enviados ao JDBC como `BigDecimal`. As entidades legadas ainda expõem os valores como `double` para evitar uma mudança ampla fora do escopo desta iteração; por isso, uma futura evolução pode migrar o domínio para `BigDecimal` de ponta a ponta.

## Arquitetura MVC

O projeto segue a separação:

```text
View -> ZycleController -> Model
```

- `view`: telas Swing, componentes visuais, entrada do usuário e mensagens.
- `controller`: contém somente `ZycleController`, responsável por mediar a View, controlar navegação e encaminhar solicitações ao Model.
- `model`: entidades de domínio, regras de negócio, Gerenciadoras GRASP, DAOs JDBC e persistência SQLite.

Pacotes principais:

```text
src/br/ufms/zycle/controller/ZycleController.java
src/br/ufms/zycle/model/negocio/GerenciadoraLogin.java
src/br/ufms/zycle/model/negocio/GerenciadoraLocacao.java
src/br/ufms/zycle/model/negocio/GerenciadoraDevolucao.java
src/br/ufms/zycle/model/negocio/GerenciadoraBicicleta.java
src/br/ufms/zycle/model/negocio/GerenciadoraManutencao.java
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
- Cadastro, edição e remoção de bicicletas sem histórico
- Registro de locação
- Registro de devolução
- Registro e conclusão de manutenção
