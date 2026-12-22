# Exportação de caso com Zupt (piloto)

O IPED permanece responsável pela análise e pelo relatório. Este comando
opcional, externo e offline empacota **uma pasta de exportações encerrada**.
Não lê dispositivos, não altera o formato da evidência e não muda a aquisição.

Requer Linux, Python 3.11+, Bubblewrap com namespaces de usuário e Zupt
5.2.11 testado com ML-KEM-1024 + X25519. Não execute como root. Monte ou
forneça apenas a cópia de exportação, de preferência somente leitura. Não use
relatórios de casos ainda abertos. O piloto admite 512 MiB e 4.096
arquivos, não arquiva diretórios vazios e recusa links.

    python3 tools/securityops/case_export.py pack \
      --producer iped --source /caso-sintetico/exportado \
      --output /saida/iped-caso.zupt --recipient /chaves/destinatario.pub

A resposta `sealed` identifica a cópia cifrada, mas **não confirma uma
restauração**. Valide a chave pública por um canal independente antes de
embalar. O exportador calcula o manifesto dos arquivos e mantém esse
manifesto dentro do arquivo cifrado. Para verificar use apenas arquivos
do próprio fluxo, de procedência conhecida e dentro do limite de armazenamento:

    python3 tools/securityops/case_export.py verify \
      --archive /saida/iped-caso.zupt --identity /chaves/destinatario.key

Para fixar a versão do executável, informe `--zupt /caminho/para/zupt`
tanto em `pack` quanto em `verify`.

A verificação extrai em diretório temporário restrito e compara todos os
caminhos, tamanhos e SHA-256; só então emite `verified`. A chave privada fica
com o verificador. Mesmo num manifesto válido, autenticidade do original e
cadeia de custódia exigem registro pericial separado. Para uso real, a
área de staging e o volume de verificação precisam ser protegidos.

O Evelin não é executado pelo exportador. Uma futura transferência deve ser
expressamente autorizada, usando somente o arquivo cifrado, os metadados
mínimos do recibo e verificação de SHA-256 antes e depois. Não encaminhe
a chave privada, a evidência original ou a pasta de trabalho.

Teste local: `python3 -m unittest discover -s tools/securityops/tests -v`.
Este teste não comprova a interface gráfica do IPED nem a exportação de um
relatório real pelo aplicativo. O fluxo não depende do Zupt para abrir casos.
