# Nexora Sessions Hub

[![build-and-release](https://img.shields.io/github/actions/workflow/status/RedSTwix/Nexora-Sessions-Hub/release.yml?branch=main&label=build-and-release&logo=github)](https://github.com/RedSTwix/Nexora-Sessions-Hub/actions/workflows/release.yml)
[![release](https://img.shields.io/badge/release-v0.8.14-orange)](https://github.com/RedSTwix/Nexora-Sessions-Hub/releases/tag/v0.8.14)
[![licença](https://img.shields.io/github/license/RedSTwix/Nexora-Sessions-Hub?label=licen%C3%A7a&color=yellow)](LICENSE)

Aplicativo Android para organizar várias contas em sessões WebView isoladas. Cada conta mantém
cookies, cache e armazenamento web próprios, permitindo alternar entre perfis sem misturar logins.

> O Nexora Sessions Hub trabalha com dados locais do Android WebView e não os sincroniza com um
> servidor próprio. A exportação manual de backup inclui cookies e dados de sessão em um ZIP sem senha.

## Recursos principais

- **Sessões isoladas** — cada conta utiliza um perfil independente do Android System WebView.
- **Atalhos por perfil** — tela inicial com sites próprios de cada conta, nome, URL e ícone, com edição e organização.
- **Identidade dos novos perfis** — proteção parcial contra fingerprinting, gerada somente ao criar uma conta.
- **Pastas de contas** — organize, renomeie, personalize e reordene pastas e contas.
- **Seleção múltipla** — mova várias contas ou reorganize grupos preservando a ordem relativa.
- **Indicadores de disponibilidade** — controles separados de “Aberto com” e “Perfil usado”, com tempos e pastas próprios.
- **Autenticação direcionada** — escolha a pasta e a conta quando outro aplicativo abrir um login.
- **Arquivos nos sites** — selecione arquivos pelo seletor do Android, incluindo seleção múltipla quando solicitada pelo site.
- **Download de arquivos** — links HTTP(S) são baixados para Downloads pelo gerenciador do Android, usando os cookies do perfil da conta.
- **Arquivos temporários dos sites** — downloads `blob:` são salvos com progresso e cancelamento, incluindo vídeos do Vidogrid e dos controles HTML5.
- **Vídeos em tela cheia** — fullscreen HTML5 no navegador e nos pop-ups, com saída pelo botão Voltar.
- **Teclado ao navegar** — recolhe ao deslizar fora dos campos de texto, preservando a rolagem dentro de caixas de texto e editores.
- **Assistente por site** — painel do Vidogrid com repetição controlada e antecipação de uma próxima verificação para reduzir a espera.
- **Atualizações pelo app** — detecte releases oficiais, baixe com progresso e confirme a instalação no Android.
- **Backup ZIP completo dos perfis** — exporte e restaure contas, pastas, atalhos, configurações e arquivos do WebView, incluindo cookies e armazenamento dos sites.
- **Privacidade local** — sem servidor próprio, telemetria ou sincronização externa.

## Como funciona

1. Crie uma pasta.
2. Adicione uma conta e faça o login manualmente no navegador isolado.
3. Repita o processo para os demais perfis.
4. Ao receber uma solicitação externa de autenticação, escolha o Nexora Sessions Hub.
5. Selecione primeiro a pasta e depois a conta que receberá a URL.

Pastas e contas podem ser renomeadas ou reordenadas sem perder suas sessões. Mover uma conta para
outra pasta também não altera os dados do perfil WebView. Nomes de perfis são únicos em todo o
aplicativo, independentemente da pasta: a criação ou renomeação com um nome já utilizado é recusada,
ignorando diferenças entre maiúsculas/minúsculas e espaços nas extremidades. Perfis existentes,
inclusive os restaurados de backups antigos, são preservados.

## Limites do isolamento e validação

A tela de privacidade (pressione o símbolo do assistente por alguns segundos) inclui um controle geral de cookies de terceiros. Por compatibilidade com logins existentes, eles continuam permitidos até o usuário solicitar o bloqueio. A escolha vale para todos os perfis e janelas; não altera a identidade do aparelho nem remove cookies já armazenados. Alguns logins podem exigir reativação. A geolocalização web é desativada em todos os perfis, incluindo os antigos. O bloqueio de cookies não constitui um bloqueador completo de rastreadores. O painel oferece também um bloqueio opcional e geral de publicidade e análise: uma lista local limitada de domínios conhecidos (4 originais e 23 selecionados do EasyList em `app/src/main/res/raw/commercial_ad_hosts.txt`), aplicada somente a subrecursos HTTP(S) GET/HEAD. A lista incorporada é um recorte comercial revisado, com atribuição e licença CC BY-SA 3.0 ou posterior no próprio arquivo. O atualizador `python docs/update_commercial_ad_hosts.py` consulta a fonte oficial e só mantém regras de domínios previamente aprovados; `--check` verifica sem gravar. O modelo `docs/update-commercial-ad-hosts.yml` deve ser copiado para `.github/workflows/update-commercial-ad-hosts.yml` e publicado para ativar a revisão semanal por pull request (sem merge automático; a política do repositório precisa autorizar o bot a criar PRs). As mudanças incorporadas chegam ao aplicativo em uma nova versão; não há download de regras em tempo de execução. Não bloqueia navegações principais, não modifica identidade, não é uma proteção universal e não intercepta todos os caminhos de rede. Está desativado por padrão para preservar compatibilidade; recarregue a página ao alterar a opção.

O WebView separa dados de navegação por perfil, mas não virtualiza o aparelho nem garante anonimato. A autorização das contas é decidida por cada serviço. Perfis inexistentes ou removidos não são abertos.

Execute `gradlew connectedDebugAndroidTest` em Android compatível com `MULTI_PROFILE` para validar cookies e Local Storage em perfis temporários, sem acessar serviços externos. Testes unitários e Playwright não substituem essa validação.

## Backup e restauração

Em **Configurações → Backup e restauração**, use **Criar backup ZIP** ou **Restaurar backup ZIP**.
O seletor de arquivos do Android permite escolher onde salvar e de onde ler o arquivo, sem novas
permissões de acesso geral ao armazenamento. O ZIP é comum, sem senha e sem criptografia: contém
dados de sessão e deve ser guardado em local privado.

O backup inclui a organização de contas e pastas, fixações, estilos, atalhos e seus ícones, identidades
geradas e configurações/tempos dos dois indicadores. Copia também toda a pasta `app_webview` e as
preferências persistentes do navegador, incluindo bancos de cookies, Local Storage, IndexedDB,
armazenamento de sessões e dados de service workers existentes em disco. Locks de execução e links
simbólicos não são exportados. Downloads públicos, APKs, jobs de atualização e callbacks temporários
de autenticação ficam fora do backup.

A operação usa uma tela em processo separado, com WebView desativado nesse processo quando a API
permite. O processo do navegador é encerrado antes de copiar ou substituir os arquivos. Os cookies
são descarregados em disco ao preparar a operação. Ao terminar, **Voltar ao Nexora** reabre o app.
O progresso mostra o volume processado e a quantidade de arquivos.

Na restauração, o ZIP é extraído em área privada e validado antes da substituição. Formato, caminhos,
IDs, referências entre contas/pastas, versão do app e inventário SHA-256 dos arquivos são conferidos.
O usuário vê a quantidade de contas e pastas e confirma a substituição dos dados atuais. A troca
mantém uma cópia de recuperação dos diretórios anteriores até concluir; falhas e restaurações
interrompidas são revertidas antes de inicializar novamente o navegador. Há limite de 8 GB de dados
extraídos e 100 mil arquivos/diretórios.

O ZIP pode ser restaurado no Nexora oficial ou no Dev, nos dois sentidos, inclusive em outro aparelho,
com versões compatíveis de Android e WebView. A versão de destino do Nexora deve ser igual ou mais
recente que a usada no backup. Downgrades de Android/WebView, mudança do pacote provedor e backups criados em
versão mais nova do Nexora são recusados antes de substituir dados. Chaves do Android Keystore não
são exportáveis por esse mecanismo. Cookies vencidos, sessões invalidadas pelo servidor ou dados
protegidos por chaves vinculadas ao aparelho podem exigir novo login; a cópia dos arquivos não
substitui a autorização de cada site.

## Disponibilidade

O controle de disponibilidade tem dois modos independentes em **Configurações**:

- **Aberto com** registra a escolha de uma conta quando outro aplicativo abre um link no Nexora.
  Seus indicadores aparecem no seletor de pastas e contas desse fluxo. As configurações e os registros
  anteriores permanecem nesse modo.
- **Perfil usado** registra a abertura direta de uma conta, pelo card, menu ou criação dentro do Nexora.
  Seus indicadores aparecem na lista normal de pastas e contas e no botão colorido ao lado da estrela,
  dentro do perfil. O primeiro toque marca amarelo; os seguintes alternam vermelho, verde e amarelo.
  Na lista, tocar no próprio indicador também muda a cor sem abrir a conta e reinicia o mesmo tempo
  ao marcar amarelo ou vermelho. Durante seleção ou organização, o indicador permanece apenas visual.

Cada modo permite definir seu tempo de espera (1–720 horas, inicialmente 12), selecionar pastas e
**Liberar todos agora** somente para aquele modo. Abrir, configurar ou liberar um modo não altera
o outro. Abrir uma conta verde marca vermelho automaticamente. Uma marcação manual amarela ou vermelha
permanece ao reabrir enquanto estiver no prazo. Abrir novamente ou marcar amarelo/vermelho renova o tempo;
marcar verde libera imediatamente. Ao vencer o período, o indicador volta ao verde, inclusive com o app
fechado. As cores e os tempos são salvos por perfil e incluídos no backup. Uma pasta fica verde se há
conta disponível; sem contas verdes, fica amarela se há conta amarela e vermelha nos demais casos. A interface
confere os indicadores a cada minuto enquanto está visível e ao retornar ao app. Os indicadores são
visuais: contas vermelhas continuam acessíveis, e reabri-las renova o tempo somente do modo utilizado.
Sessões, logins, cookies e identidades dos perfis não são alterados por essas configurações.

## Criar pastas e contas

O card com o símbolo **+** ocupa toda a largura da tela e acompanha o contexto: na tela inicial,
**Criar pasta** organiza um novo grupo; dentro de uma pasta, **Adicionar conta** cria uma sessão
isolada que abre na sua própria tela de atalhos. O aplicativo não utiliza serviços de Acessibilidade.

## Atalhos de sites

Ao abrir uma conta pelo Nexora, a tela **Seus sites** substitui a abertura automática do Google.
Cada perfil começa com uma lista vazia e mantém seus próprios atalhos e sua própria ordem.
Use **Adicionar site** para informar nome e endereço HTTP(S), ou a estrela no navegador para
salvar a página aberta. O botão de início retorna aos atalhos. O menu de cada card permite
editar, mover antes/depois e excluir o atalho.

O ícone do site é guardado quando o WebView recebe seu favicon durante uma visita; até lá, o
card mostra a inicial do domínio. Ícones e atalhos ficam apenas no perfil correspondente e
continuam disponíveis ao renomear ou mover a conta. Excluir a conta também remove seus atalhos.
A tela inicial é nativa e não fornece a lista de sites ao JavaScript das páginas. Links recebidos
de outros aplicativos abrem diretamente no endereço solicitado, na conta escolhida.

## Assistente do site

No navegador de um perfil, toque no ícone **◆**, ao lado da estrela, para abrir ou fechar o
assistente da página. A integração atual funciona somente em `https://vidogrid.ai/app/video-gen`
e `https://vidogrid.ai/app/video-gen/grok`, na geração com Grok. Outras páginas continuam sem painel.
Segurar o mesmo ícone abre as informações da identidade do perfil.

O painel começa pausado. **Ativar repetição** usa o botão normal de geração do site, repete após
uma nova falha 503 e inicia outra solicitação após um novo aceite, como **Queued**. Não há intervalo
artificial entre tentativas. A **engrenagem do painel** abre as configurações do perfil: o limite
de solicitações aceitas começa em **5**, e **0** significa infinito. Ao atingir a meta do ciclo,
a repetição pausa e descarta a próxima checagem. O botão **Iniciar novo ciclo** começa uma nova contagem.
Pausar e retomar preserva a contagem do ciclo; um resultado que já existia ao iniciar não conta como
um novo aceite. O assistente reconhece falhas 503 mesmo quando o site reutiliza os elementos do resultado.
Quando disponível, o identificador da geração recebido pelo site distingue cada aceite, inclusive na
tela **Rendering** sem o campo de data. **Retomar repetição** pode iniciar uma nova tentativa manual
mesmo que o erro da geração anterior ainda esteja visível. Tocar no texto ou no fundo do painel não
ativa nem pausa a repetição; somente os controles executam suas ações.
Quando um 503 antigo permanece sem confirmação de nova resposta por 90 segundos, ele pausa por
segurança, sem reenviar uma solicitação incerta. O envio automático exige custo zero e é
pausado se o formulário mudar, a página sair de foco ou o site apresentar outra falha.

Na mesma engrenagem, **Fila de checagens** define quantas ficam antecipadas, separadamente para cada
perfil: de **0 a 10**, com padrão **2**. **0 desliga somente a antecipação**, mantendo a repetição e
a checagem normal do site. A checagem em uso não entra nessa quantidade. Os dois valores são salvos
juntos e acompanham o backup; backups antigos usam a fila padrão de 2. Abrir as configurações pausa
o ciclo e cancela as checagens pendentes; depois de salvar, retome pelo painel.

A primeira verificação do site recebe prioridade e nenhuma antecipada é iniciada até sua aprovação.
Depois, a fila é preenchida progressivamente, criando uma checagem por etapa, sem iniciar novas
preparações durante uma verificação atual pendente. Com o padrão, pode ficar uma em uso e duas
antecipadas. A fila mantém a ordem de criação, mesmo se a segunda ficar pronta antes da primeira,
e repõe gradualmente as posições livres quando uma checagem assume a vez ou expira. O painel
atualiza a quantidade real na fila e quantas estão prontas, sem um contador de checagens utilizadas;
a fila cheia naturalmente volta a mostrar o total configurado. Uma
aprovação nova fica apenas em memória e é entregue uma vez ao próximo envio normal. Aprovações
expiradas ou de outro contexto são descartadas. Se a preparação estiver pronta, sua aprovação é usada
na próxima solicitação. Se ainda estiver pendente quando chegar sua vez, a mesma checagem é exibida
sem mover seu quadro nem reiniciar o progresso; outra preparação entra no fim da fila. Interações
solicitadas pela verificação continuam manuais. Os controles do painel permanecem acessíveis durante
a checagem, e a validação e os limites do site continuam necessários. O painel agrupa as atualizações
e acompanha os elementos relevantes da página para reduzir o trabalho durante as animações.

**Pausar repetição** cancela a checagem em uso e todas as antecipadas do assistente. Fechar pelo **X** ou pelo **◆**
também encerra o painel, descarta toda a fila e remove seus observadores e callbacks. Uma
solicitação já recebida pelo servidor pode continuar. Reabrir o painel ou recarregar a página
começa pausado. O limite configurado fica salvo no Android, separado por perfil, e acompanha o
backup e a restauração; ele não depende dos cookies do site. A contagem do ciclo, as aprovações
e a repetição ativa não são salvas. Abrir as configurações pausa a repetição, que pode ser retomada
pelo painel depois de salvar.

Essa integração depende da interface do Vidogrid e pode precisar de ajustes quando o site mudar.
O pré-carregamento não garante geração bem-sucedida nem elimina erros 503 do servidor.

## Privacidade e dados locais

Os sites podem solicitar arquivos pelo seletor do Android. Somente os arquivos escolhidos são
entregues à página; cancelar a seleção não envia arquivos. Em Android 7–9, o download de arquivos
na pasta pública Downloads requer a permissão legada de armazenamento. Nas versões recentes do
Android, o download usa o gerenciador do sistema sem acesso geral aos arquivos.

Contas criadas a partir da versão 0.7.0 recebem uma identidade aleatória persistente. Ela é mantida
ao reabrir, renomear ou mover a conta. Contas anteriores continuam sem essa proteção adicional:
abrir ou editar uma conta existente não gera uma identidade retroativamente.

Quando o WebView suporta `DOCUMENT_START_SCRIPT`, a proteção é instalada antes dos scripts de cada
documento, incluindo pop-ups de login e frames. Algumas leituras de Canvas, áudio offline e capacidade
do navegador recebem variações estáveis por perfil e origem do site; detalhes da GPU são reduzidos
a informações genéricas. A geolocalização precisa é bloqueada para esses novos perfis. Segurar o
símbolo ◆ no navegador informa se a proteção está ativa, indisponível ou se o perfil é anterior à mudança.

Essa é uma proteção parcial no contexto JavaScript dos documentos. Workers, OffscreenCanvas,
características de rede/TLS, fontes, tela, idioma e fuso horário podem continuar expondo dados reais.
Canvas muito grandes e alguns caminhos de leitura de áudio não são modificados; imagens exportadas
por Canvas podem ter pequenas variações de pixels. Não há VPN, proxy ou mudança de IP. Cada site
calcula sua própria fingerprint, e a diferenciação não impede todas as correlações entre perfis.
O segredo do perfil não é fornecido como identificador público nem enviado a um servidor do app.

A partir da 0.7.2, os perfis com identidade também apresentam um IPv4 privado fictício da faixa
`10.x.x.x` nas leituras WebRTC. O valor é derivado da identidade e da origem do site: permanece
estável ao reabrir e varia entre perfis e sites. São tratadas leituras de candidatos ICE (incluindo
nomes mDNS), SDP e estatísticas locais. Não são gerados candidatos ou eventos de rede falsos.
Essa alteração de metadados JavaScript não muda interfaces, rotas ou o IP público da conexão;
endereços ainda podem ser descobertos por caminhos não cobertos. A sinalização de endereços
fictícios pode impedir chamadas e conexões de dados WebRTC. Perfis anteriores sem identidade não
recebem essa alteração.

Os perfis com identidade usam um User-Agent Android gerado, sem a build real e com a versão do
Chromium limitada ao número principal real. O marcador `wv` continua presente. Na versão 0.7.3,
todos usavam a identificação genérica `Android 10; K`; a seleção por perfil é descrita a seguir.
A configuração é aplicada no WebView antes da navegação e dos pop-ups, tanto ao cabeçalho HTTP
quanto aos metadados de Client Hints quando a API correspondente é suportada. As leituras de
`navigator.userAgent`, `appVersion`, `platform` e `userAgentData` nos documentos são alinhadas:
o modelo e a versão Android seguem a combinação escolhida, enquanto arquitetura e bitness ficam
vazios nos Client Hints e a plataforma JavaScript é `Linux` sem arquitetura. Versões de WebView
sem a API de metadados usam a redução nativa do User-Agent
e a proteção JavaScript disponível; nem toda interface ou contexto do motor pode ser controlado.
A identificação de WebView é mantida. Perfis anteriores sem identidade não recebem a redução.

A partir da 0.7.4, os perfis protegidos de celular selecionam uma combinação fixa do conjunto
versionado Android 10/Pixel 4, Android 11/Pixel 4a, Android 12/Pixel 6, Android 13/Pixel 7 ou Android
14/Pixel 8. A escolha é derivada da identidade persistente do perfil, sem variar a cada abertura
ou site. User-Agent HTTP, JavaScript e Client Hints usam o mesmo modelo e a mesma versão Android
apresentados. A build real continua omitida e o Chromium mantém sua versão principal real.
Esse conjunto é finito: perfis distintos podem compartilhar a identificação de navegador, enquanto
os demais sinais continuam derivados de suas identidades próprias. Tablets mantêm a identificação
genérica para preservar o formato do dispositivo. Isso altera metadados, sem emular os aparelhos,
sem mudar o Android real e sem ocultar fontes, tela, fuso horário ou a conexão. Bateria e informações
da conexão permanecem com o comportamento anterior. Perfis sem identidade não são modificados.

- Cookies e armazenamento web permanecem no perfil privado do Android WebView.
- O aplicativo não armazena senhas em arquivos próprios.
- URLs temporárias de retorno não são exportadas nem sincronizadas.
- Excluir uma conta remove permanentemente o perfil WebView correspondente.
- Desinstalar o aplicativo ou limpar seus dados remove as sessões locais.

## Requisitos

- Android 7.0 ou superior.
- Android System WebView atualizado e com suporte a `MULTI_PROFILE`.
- Para compilar: JDK 17 e Android SDK 36.

## Instalação

Baixe o APK assinado na página de
[releases](https://github.com/RedSTwix/Nexora-Sessions-Hub/releases). Para atualizar sem perder as
sessões, instale a nova versão sobre a anterior e nunca limpe os dados do aplicativo.

### Atualizações no aplicativo

Ao abrir a tela principal, o Nexora consulta a última release estável do GitHub no máximo uma vez
a cada seis horas. Uma nova versão aparece em um aviso na tela inicial. Também é possível consultar
manualmente em **Configurações → Verificar atualizações**.

**Baixar e instalar** inicia o download com percentual e tamanho transferido. O download continua
fora do aplicativo; ao retornar, o progresso ou o arquivo concluído é recuperado. É possível cancelar
e tentar novamente. Antes de instalar, o app confere SHA-256, tamanho, pacote, versão e assinatura
do APK. O Android pode pedir permissão para instalar por essa fonte e sempre exige a confirmação
final do usuário. Se a instalação for cancelada, o botão **Instalar atualização** permite retomá-la.

A consulta acessa somente a API pública do GitHub, e o download usa o APK da release oficial.
Contas, cookies, URLs de login e sessões não são enviados. Não há verificação com o app fechado;
a continuação de um download já solicitado é gerenciada pelo Android.

As atualizações exigem a mesma chave de assinatura e um `versionCode` maior. Builds de desenvolvimento
usam o pacote separado `com.rafael.groksessions.debug`, para testes sem substituir a instalação oficial.
Esses builds não são atualizados pelas releases oficiais.

## Compilar o projeto

No Linux ou macOS:

```bash
./gradlew lintDebug testDebugUnitTest assembleDebug
```

No Windows:

```powershell
.\gradlew.bat lintDebug testDebugUnitTest assembleDebug
```

O APK de desenvolvimento será criado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Os testes da proteção JavaScript rodam em um navegador Chromium real, sem acessar sites externos:

```powershell
npm ci --prefix tests/browser
npm test --prefix tests/browser
```

No Windows, o teste utiliza o Edge instalado. Em outros sistemas, execute
`npx playwright install chromium` dentro de `tests/browser`. A variável `NEXORA_TEST_BROWSER` permite
informar o caminho de outro executável Chromium. Esses testes também são executados pelo CI.

## CI e releases

O workflow `ci` valida lint, testes e build em pushes para `main`, pull requests e execuções
manuais. O APK gerado fica disponível temporariamente como artefato de validação.

Após um push na branch `main`, o workflow `release` aguarda o `ci` terminar com sucesso e:

1. lê `versionName` e `versionCode` do Gradle;
2. exige uma chave de assinatura configurada nos GitHub Secrets;
3. compila e valida o APK assinado;
4. gera `SHA256SUMS.txt`;
5. cria a tag `vX.Y.Z` quando ela ainda não existe;
6. publica automaticamente a release e o atestado de procedência.

Novos commits com o mesmo `versionName` passam pelo CI normalmente, mas não recriam uma release
existente. O disparo manual permanece disponível para recuperação operacional.

As instruções completas estão em [docs/RELEASING.md](docs/RELEASING.md).

## Estrutura do repositório

```text
Nexora-Sessions-Hub/
├── .github/workflows/       # Validação e publicação automatizadas
├── app/src/main/java/       # Aplicação, perfis isolados e atualizações
├── app/src/main/res/        # Tema, ícones e configuração Android
├── docs/RELEASING.md        # Assinatura e processo de release
├── CONTRIBUTING.md          # Padrão de commits e contribuições
├── LICENSE                  # Licença MIT
└── README.md                # Documentação do projeto
```

## Limitações

Downloads `blob:` da página principal são transferidos em blocos e gravados em Downloads no
Android 10 ou superior. No Android 7–9, o seletor do sistema solicita o destino. O WebView precisa
suportar mensagens JavaScript e scripts no início do documento. O app identifica assinaturas de
MP4/MOV, WebM, PNG, JPEG e PDF para corrigir nomes genéricos ou terminados em `.bin`. Em links HTTP(S)
sem tipo definido, consulta no máximo 64 bytes antes de iniciar o download normal com os cookies do
perfil; a consulta não segue redirecionamentos. Downloads `blob:` têm limite de 1 GB por arquivo,
dependem da página aberta e são cancelados ao navegar ou fechar o perfil. Arquivos incompletos são
removidos. A página pode manter o arquivo em memória; o app recebe blocos de no máximo 64 KB com
confirmação entre eles. Não são solicitadas novas permissões de armazenamento nos Androids recentes.
URLs `data:`, blobs em subframes e mídia segmentada/DRM não são tratados por esse fluxo. Downloads
HTTP(S) com cookies do perfil continuam suportados; alguns sites podem exigir mecanismos próprios.

Alguns provedores recusam autenticação dentro de WebViews. A redução do User-Agent mantém a
identificação de Android WebView; as restrições de autenticação desses provedores continuam se aplicando.

## Licença

Este projeto é distribuído sob a [licença MIT](LICENSE).
