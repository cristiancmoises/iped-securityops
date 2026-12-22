# IPED + Zupt | Security Ops

**Fork experimental de perícia digital com exportação opcional pós-quântica de relatórios.**

[English](README.md) · [Guia de instalação (PT-BR)](docs/INSTALL.md#português-brasil) · [Validação e limitações](tools/securityops/VALIDATION.md) · [Documentação original](docs/UPSTREAM-README.md)

Este é um fork independente baseado no [IPED 4.3.1](https://github.com/sepinf-inc/IPED/tree/4.3.1), ferramenta de código aberto desenvolvida originalmente por especialistas em perícia digital da Polícia Federal brasileira. Mantemos a licença, os avisos e o histórico completo do projeto original. Não se trata de uma versão oficial do IPED.

## Melhorias

- Exportação opcional de relatórios HTML concluídos com o Zupt, acessível pelo menu de contexto.
- Criptografia híbrida ML-KEM-1024 + X25519, com arquivo autenticado e manifesto SHA-256.
- Verificação de isolamento Bubblewrap antes da exportação: se indisponível, a execução é recusada.
- Verificação independente da restauração, sem alterar os arquivos de evidência original.
- Detecção estrutural de índices da Lixeira do Windows (`$I` e INFO2 Unicode), com testes sintéticos positivos e negativos.
- Preparação da futura integração declarativa com GNU Guix; pacote nativo e build offline integral ainda em desenvolvimento.

## Integração em funcionamento

![Caso sintético na interface do IPED](docs/screenshots/01-iped-caso-sintetico.png)

![Menu opcional de exportação com Zupt](docs/screenshots/02-menu-exportar-zupt.png)

![Confirmação da exportação](docs/screenshots/03-confirmacao-zupt.png)

![Confirmação de arquivo cifrado](docs/screenshots/04-arquivo-cifrado.png)

Capturas reais de laboratório offline, com dados sintéticos. O worker do Zupt ficava em ambiente separado e a transferência foi mediada pelo operador.

| Teste | Resultado observado |
| --- | ---: |
| Arquivos do relatório | 1.158 |
| Tamanho original | 278.733.767 bytes (265,8 MiB) |
| Arquivo cifrado | 257.075.821 bytes (245,2 MiB) |
| Arquivos restaurados com SHA-256 idêntico | 1.158 / 1.158 |
| Hashes RAW/E01 sintéticos preservados | 12 / 12 |
| Testes de detecção estrutural | 13 / 13 |

O piloto utilizou Zupt 5.2.12, VaptVupt nível 7 e criptografia híbrida autenticada. Os resultados descrevem apenas o cenário testado; não são benchmarks generalizáveis nem homologação para produção.

## Instalação

```sh
git clone https://git.securityops.com.br/cristiancmoises/iped-securityops.git
cd iped-securityops
```

Consulte o [guia de instalação](docs/INSTALL.md#português-brasil) para compilar a partir do código-fonte, habilitar a ação opcional e realizar verificações com dados sintéticos. O pacote nativo Guix e a transferência automática entre ambientes ainda não foram homologados. Não há binários publicados pelo fork nesta etapa.

## Remotos e licença

[Forgejo](https://git.securityops.com.br/cristiancmoises/iped-securityops) · [Codeberg](https://codeberg.org/berkeley/iped-securityops) · [GitHub](https://github.com/cristiancmoises/iped-securityops)

GPL-3.0-or-later, com as permissões adicionais e os avisos de terceiros do [IPED original](LICENSE.txt). O Zupt é uma ferramenta externa opcional, sob licença própria. Use apenas evidências autorizadas e preserve o registro da cadeia de custódia.
