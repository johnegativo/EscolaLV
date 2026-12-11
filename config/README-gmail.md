# Envio de recuperação pelo Gmail

O código usa Jakarta Mail do GlassFish, com `smtp.gmail.com`, porta `587` e
STARTTLS obrigatório. O envio real depende da configuração de uma conta remetente.
Não há credenciais embutidas no projeto nem senha padrão.

## Conta Google

Ative a verificação em duas etapas e crie uma **senha de app** para a Loja Virtual.
Use essa senha de app, sem os espaços de apresentação, e não a senha normal da conta.
A opção pode não estar disponível em contas com restrições administrativas.

Referências oficiais:

- [Senhas de app da Conta Google](https://support.google.com/accounts/answer/185833?hl=pt-BR)
- [SMTP do Gmail](https://developers.google.com/workspace/gmail/imap/imap-smtp)

## Configuração do servidor

O processo do GlassFish deve receber estas variáveis de ambiente. Também são
aceitas propriedades Java com os mesmos nomes; propriedades têm precedência.

| Variável | Valor |
|---|---|
| `LOJA_SMTP_USUARIO` | Endereço completo do Gmail remetente |
| `LOJA_SMTP_SENHA` | Senha de app dessa conta |
| `LOJA_BASE_URL` | URL da aplicação, incluindo o contexto do WAR, sem barra final |
| `LOJA_SMTP_HOST` | Opcional; padrão `smtp.gmail.com` |
| `LOJA_SMTP_PORTA` | Opcional; padrão `587` |
| `LOJA_SMTP_SEGURANCA` | Opcional; padrão `starttls`; aceita `ssl` com porta 465 |
| `LOJA_SMTP_REMETENTE` | Opcional; padrão igual a `LOJA_SMTP_USUARIO` |

Exemplo de URL local: `http://localhost:8080/LojaVirtual-1.0-SNAPSHOT`.
Confira o contexto realmente usado pelo seu servidor. Em publicação externa,
use HTTPS. Um link com `localhost` só abre a aplicação na própria máquina do
destinatário; para acessar em outro dispositivo, configure uma URL HTTPS acessível.
O código nunca monta o link a partir do cabeçalho Host enviado pelo navegador.

Para fornecer os dados sem gravar a senha em um arquivo do projeto, abra um
PowerShell e execute:

```powershell
$env:LOJA_SMTP_USUARIO = Read-Host 'Gmail remetente'
$taskSenhaGmail = Read-Host 'Senha de app do Gmail (sem espaços)' -AsSecureString
$env:LOJA_SMTP_SENHA = [System.Net.NetworkCredential]::new('', $taskSenhaGmail).Password
$env:LOJA_BASE_URL = Read-Host 'URL completa da aplicação'
```

Inicie o GlassFish **a partir desse mesmo terminal**, usando o `asadmin.bat` da
sua instalação e o domínio correto. Se o domínio já estiver rodando, pare-o
antes e inicie-o novamente nesse ambiente. Um servidor iniciado anteriormente
pelo NetBeans não recebe as novas variáveis. Depois publique o WAR atualizado.
Alterações na configuração exigem reiniciar o servidor quando forem variáveis
de ambiente; a aplicação mantém a configuração de envio durante sua execução.

Após o servidor iniciar, remova a cópia das credenciais do terminal:

```powershell
Remove-Item Env:LOJA_SMTP_SENHA
Remove-Variable taskSenhaGmail
```

Não coloque senhas em `pom.xml`, código Java, documentos versionados ou capturas
de tela. O exemplo acima usa o campo de senha protegido do terminal.

## Verificação manual após configurar

1. Cadastre uma conta da loja com um e-mail que você possa consultar.
2. Abra **Esqueci minha senha** e informe esse e-mail.
3. Consulte a caixa de entrada e o spam. O link expira em 30 minutos.
4. Abra o link, escolha uma senha e confirme.
5. Entre com a nova senha; a anterior deve falhar.
6. Tente abrir o mesmo link novamente; ele deve ser recusado.

A mensagem pública é igual para e-mails cadastrados e não cadastrados. O envio
é processado em segundo plano pelo executor gerenciado do GlassFish. Uma resposta
aceita não comprova entrega. Se não chegar, confira as configurações do servidor,
a senha de app, a conectividade SMTP e o spam. Falhas são registradas sem expor
endereço, senha ou token; o token de uma tentativa de envio com falha é invalidado.

Os testes usam GreenMail local, que não encaminha mensagens para a internet.
Eles validam envio e conteúdo SMTP, mas não verificam as credenciais, a reputação
de entrega nem a caixa de entrada real do seu Gmail.
