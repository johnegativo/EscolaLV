# Autenticação — etapas 1 a 9

As etapas 1 a 3 adicionam a persistência de usuários. As etapas 4 a 6 acrescentam
cadastro, login com sessão e filtro de acesso. As etapas 7 a 9 acrescentam o menu
com logout e recuperação de senha por e-mail com token temporário de uso único.

## Banco de dados

Selecione o banco `projetolojavirtual` no seu cliente MySQL e execute
`001_autenticacao.sql`. O script cria somente `usuario` e `recuperacao_senha`.
Não execute novamente `script.sql` para instalar a autenticação: ele recria o banco.

Em bancos que receberam a versão anterior de `001_autenticacao.sql`, execute
`002_versao_sessao.sql` uma vez para acrescentar `usuario.versao_sessao`. Na
instalação nova, o primeiro script já inclui essa coluna. Confira sua existência
antes de executar a segunda migração. Ela revoga sessões anteriores à troca de senha.

O nome de usuário e o e-mail são obrigatórios e únicos. A comparação segue
`utf8mb4_unicode_ci`, sem distinguir maiúsculas/minúsculas ou acentos.
O script pode ser reaplicado sem apagar registros. `IF NOT EXISTS` não atualiza
uma tabela já existente com uma estrutura diferente; alterações futuras exigem
uma nova migração.

`recuperacao_senha` armazena usuário, hash SHA-256 do token aleatório, expiração
e utilização, com datas em UTC. O hash do token é diferente do BCrypt da senha.
`RecuperacaoSenhaDao` controla validade, consumo e troca de senha na mesma transação.

## Contrato do DAO

`UsuarioDao` usa a `ConnectionFactory` existente por padrão. O construtor com
`DataSource` permite testes isolados e futura configuração de um pool.

- `cadastrar(Usuario)`: recebe o hash BCrypt já gerado, retorna o ID e preenche
  o ID na entidade somente após a inserção.
- `buscarPorNomeUsuario(String)` e `buscarPorEmail(String)`: retornam a entidade
  completa ou `null` quando não há correspondência.
- `atualizarSenhaHash(int, String)`: retorna `true` se o usuário foi encontrado,
  ou `false` se o ID não existe.
- `atualizarSenhaHash(Connection, int, String)`: permite participar da transação
  do chamador. Não fecha a conexão nem executa commit/rollback. O DAO de
  recuperação usa essa variante para atualizar a senha e consumir o token atomicamente.

O DAO rejeita valores sem o formato BCrypt produzido pelo jBCrypt 0.4. O
controlador de cadastro gera o hash com `BCrypt.hashpw(senha, BCrypt.gensalt())`
e valida os campos. Verificar o formato não comprova a origem do hash:
o navegador nunca deve fornecer o hash pronto. Falhas SQL são propagadas como
`SQLException`; não devem ser apresentadas como sucesso ou usuário inexistente.

A entidade `Usuario` não contém senha original. O cadastro existente de
`Cliente` não foi alterado nem migrado para este novo fluxo.

## Cadastro, login e sessão

Após publicar o WAR atualizado, abra a aplicação: o painel redireciona visitantes
para `/Login.jsp`. Use o link **Criar conta** para abrir `/CadastroUsuario.jsp`.
As rotas são atendidas por `LoginControlador`; os arquivos JSP ficam em
`WEB-INF/usuario`, protegidos de acesso direto. Os links usam o contexto real
da aplicação, inclusive se o WAR for publicado com outro nome.

Os formulários enviam POST para `/LoginControlador`, com `opcao=cadastrar` ou
`opcao=login`. Um token CSRF associado à sessão protege ambos. Campos e mensagens
são escapados no HTML, e senhas nunca são reapresentadas nos formulários.

O cadastro valida nome, e-mail, senha e confirmação no servidor. Aceita nomes
com 3 a 255 letras, números, pontos, hífens e sublinhados; normaliza espaços nas
extremidades do nome e do e-mail e converte o e-mail para minúsculas. A senha
mantém seu conteúdo original, exige pelo menos 8 caracteres e respeita o limite
de 72 bytes UTF-8 do BCrypt, sem truncamento silencioso. Duplicidades são
reportadas sem anunciar sucesso. Cadastro concluído redireciona para o login,
sem autenticar automaticamente.

Após conferir a senha, o controlador renova o identificador da sessão e armazena
`usuarioId`, `usuarioNome` e `versaoSessao`. Não armazena senha ou hash
na sessão. O tempo de inatividade continua sendo 30 minutos, conforme `web.xml`,
com cookie HttpOnly e rastreamento de sessão somente por cookie.

O `AuthFilter` protege todas as rotas por padrão, inclusive `/`, `/Index.jsp`,
JSPs de cadastro dos módulos e seus controladores. As exceções são login,
cadastro de usuário, logout, recuperação e GET/HEAD de CSS/JS em `/css/` e `/vendor/`.
Uma requisição protegida não autenticada redireciona para o login sem criar
sessão. Respostas dinâmicas usam `Cache-Control: no-store`.

O escopo atual é o painel acadêmico: todas as contas cadastradas têm o mesmo
acesso aos módulos. Não há distinção comprador/administrador, aprovação de contas
ou vínculo automático com `Cliente`. O cadastro público não deve ser tratado
como cadastro de compradores em um ambiente de produção com esse mesmo acesso.

## Logout e recuperação

O menu mostra o nome do usuário e **Sair**. Logout aceita somente POST com token
CSRF válido, invalida a sessão e redireciona ao login. GET não encerra sessões.

O link **Esqueci minha senha** abre `/EsqueciSenha.jsp`. O formulário envia POST
com `opcao=solicitar` para `/RecuperacaoSenhaControlador`. O envio SMTP ocorre em
segundo plano; a mensagem e o status públicos são iguais para contas existentes
e inexistentes. Há limites locais de 5 solicitações por e-mail e 20 por IP a cada
10 minutos, com armazenamento limitado. Em múltiplas instâncias, esses limites
precisam de um armazenamento compartilhado ou controle no proxy.

O token tem 32 bytes aleatórios gerados com SecureRandom, é enviado em Base64URL
e somente seu hash SHA-256 é persistido. Expira após 30 minutos. Nova solicitação
revoga links anteriores. Falha no envio invalida o token daquela tentativa.

`/RedefinirSenha.jsp?token=...` valida o link e apresenta senha e confirmação.
POST com `opcao=redefinir` valida novamente, grava o BCrypt e invalida os tokens
do usuário na mesma transação. O bloqueio por usuário impede reutilização em
requisições simultâneas. A versão da sessão é incrementada; sessões antigas são
recusadas pelo filtro na próxima requisição. A recuperação não autentica automaticamente.

As páginas de recuperação usam `no-store` e `Referrer-Policy: no-referrer`.
Senha, token, link e e-mail não são registrados nos logs da aplicação. Configure
também o servidor/proxy para não registrar query strings das URLs de recuperação.

Veja [configuração do Gmail](../config/README-gmail.md). SMTP requer endereço,
senha de app e URL base da aplicação, fornecidos fora do código.

## Testes

Execute `mvn test` para rodar a suíte em H2, sem depender do MySQL local.
Execute `mvn verify` para testar e gerar o WAR. JUnit e H2 são dependências
somente de teste e não são incluídos no WAR. Tomcat embutido e a implementação
JSTL usada no teste também não são incluídos no WAR; o servidor de publicação
continua sendo o Jakarta EE/GlassFish do projeto. GreenMail e seus provedores de
e-mail também são somente de teste; no GlassFish é usado o Jakarta Mail do servidor.

`UsuarioDaoTest` cobre os contratos de persistência. `AutenticacaoHttpTest` sobe
um servidor local em porta aleatória, renderiza os JSPs reais e verifica por
HTTP cadastro, mensagens, validação, login, cookies, rotação/expiração de sessão,
CSRF, acesso direto, recursos estáticos, logins concorrentes, logout, envio SMTP
local, recuperação e revogação das sessões. O DAO também testa a expiração,
consumo concorrente do token e rollback após falha durante a troca de senha.
Os dados HTTP ficam sempre em H2 temporário; nenhum cadastro é feito no banco
da loja. O endpoint usado para inspecionar/expirar a sessão existe apenas no teste.

Para executar a mesma suíte no MySQL, configure no ambiente:

- `LOJA_TEST_MYSQL=1`
- `LOJA_TEST_MYSQL_USER` e `LOJA_TEST_MYSQL_PASSWORD`
- Opcionalmente, `LOJA_TEST_MYSQL_HOST` (padrão `127.0.0.1`) e
  `LOJA_TEST_MYSQL_PORT` (padrão `3306`).

Depois execute `mvn verify`. Essa opção muda somente os testes do DAO para MySQL;
os testes HTTP continuam isolados em H2. A conta de teste precisa poder criar e remover
bancos. Cada teste cria um banco exclusivo `loja_auth_test_<identificador>` e
remove apenas esse banco ao terminar. A suíte não usa o banco da aplicação.
Remova essas variáveis do ambiente ao terminar para voltar aos testes em H2.
O modo MySQL de teste foi preparado para um servidor local.

H2 ignora as opções MySQL de engine, charset e collation; a execução no MySQL
valida o script original. A suíte cobre persistência e verificação BCrypt,
buscas, duplicidades, campos obrigatórios, rejeição de senha original,
atualização seletiva, rollback, consultas parametrizadas, propagação de erros,
reaplicação do script e restrições da tabela de recuperação.
