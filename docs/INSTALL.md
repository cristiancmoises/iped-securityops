# Installation and configuration | IPED + Zupt

[Português (Brasil)](#português-brasil) · [Validation and limitations](../tools/securityops/VALIDATION.md)

> **Current status:** source-only experimental fork. The complete native GNU Guix package, dependency closure and reproducible offline build are still being qualified. The instructions below describe the upstream-compatible build and the independently tested export interface, not a guaranteed production installation. Do not use real evidence until you have validated your own environment and chain-of-custody procedure.

## 1. Prepare a dedicated Linux test environment

This fork is based on IPED 4.3.1. Use a compatible JDK 11 with JavaFX and Maven, the Sleuth Kit Java binding and other native dependencies required by the selected IPED profile. The upstream [Linux guide](https://github.com/sepinf-inc/IPED/wiki/Linux) and the [original README](UPSTREAM-README.md) describe the build requirements. Check versions against the 4.3.1 source rather than blindly following requirements for newer upstream versions.

For the optional report export, install **Python 3.11+**, **Bubblewrap** with supported user namespaces, and **Zupt** from its official distribution. Zupt 5.2.11/5.2.12 support the hybrid archive format used in the lab. Check the exact binaries:

```sh
java -version
mvn -version
python3 --version
bwrap --version
zupt --version
```

Do not run export as root or disable isolation. Keep evidence and the case's writable output on separate, appropriately protected storage. A Guix-native installation manifest will be provided after the complete package has been qualified.

## 2. Obtain and build the source

```sh
git clone https://git.securityops.com.br/cristiancmoises/iped-securityops.git
cd iped-securityops
git log --oneline -8
mvn clean install
```

Once the upstream-compatible dependency set is available, Maven produces a distribution under `target/release/iped-<version>/`. The build may currently fail if required dependencies are missing; see the validation report. Do not assume that a successful build establishes functional or forensic qualification, and do not install proprietary third-party components unless their license permits it.

## 3. Create a synthetic case and enable report export

Use only a synthetic fixture as input for an initial test. With a successfully built distribution, set absolute paths to your own qualified runtime, input and a separate new output directory:

```sh
IPED_BUILD=/absolute/path/to/target/release/iped-4.3.1
SYNTHETIC_INPUT=/absolute/path/to/synthetic-input
CASE_DIR=/absolute/path/to/new-case
java -jar "$IPED_BUILD/iped.jar" -d "$SYNTHETIC_INPUT" -o "$CASE_DIR"
```

Use the generated case's analysis launcher and specify the trusted export script from the same fork revision. Optionally pin the installed Zupt executable:

```sh
FORK_DIR=/absolute/path/to/iped-securityops
export IPED_ZUPT_EXECUTABLE="$(command -v zupt)"
java -Diped.zupt.exporter="$FORK_DIR/tools/securityops/iped-zupt-export" \
  -jar "$CASE_DIR/iped/lib/iped-search-app.jar"
```

Generate and close a HTML report normally. In the IPED results context menu, choose **Export completed report with Zupt**. Select the completed report directory containing `report.htm` and `report/contents.htm`, an independently verified recipient public key, and a new `.zupt` output outside the report. The key's secret counterpart stays with the authorized verifier. The launcher refuses to run without supported isolation; no unsandboxed fallback is provided.

## 4. Command-line export and restore verification

From the trusted cloned source:

```sh
python3 tools/securityops/case_export.py pack \
  --producer iped \
  --source /path/to/finished-report \
  --recipient /path/to/verified-recipient.pub \
  --output /path/to/separate/new-report.zupt

python3 tools/securityops/case_export.py verify \
  --archive /path/to/separate/new-report.zupt \
  --identity /path/to/verifier-private-key
```

A `sealed` receipt does not establish successful restoration. The `verify` command authenticates the archive and compares each restored file's size and SHA-256 with the manifest. Validate recipient identity independently; preserve original evidence and its own hashes and custody records. The current pilot limits are 4,096 files and 512 MiB per completed report; additional free space is required for safe staging.

To run the isolation regression, even in an environment where Bubblewrap is unavailable:

```sh
python3 -B tools/securityops/tests/test_isolation_preflight.py -v
```

Integration tests with a real supported Zupt and Bubblewrap runtime:

```sh
python3 -B -m unittest discover -s tools/securityops/tests -v
```

A separate isolated worker was used in the controlled lab when nested namespaces were unavailable. That operator-mediated transport is not included as an automatic production service in this source fork.

---

## Português (Brasil)

**Status:** código-fonte experimental; a receita nativa GNU Guix e a compilação offline integral continuam em validação. Não é uma distribuição pronta para produção.

1. Prepare um ambiente Linux de testes isolado. Use JDK 11 com JavaFX, Maven e as dependências nativas do IPED 4.3.1, incluindo Sleuth Kit com Java. Consulte o [guia Linux upstream](https://github.com/sepinf-inc/IPED/wiki/Linux), sempre conferindo a versão.
2. Para o exportador opcional, instale Python 3.11+, Bubblewrap com suporte a namespaces de usuário e Zupt com o formato híbrido ML-KEM-1024 + X25519. Não use root nem desative as proteções.
3. Clone o repositório e, após obter as dependências compatíveis, tente `mvn clean install`, conforme a seção [compilação](#2-obtain-and-build-the-source). O build completo ainda não foi homologado.
4. Processe somente uma entrada sintética em um diretório separado, como indicado em [criação do caso](#3-create-a-synthetic-case-and-enable-report-export). Abra a interface gráfica com a propriedade JVM `-Diped.zupt.exporter=/caminho/confiável/iped-zupt-export` apontando para o lançador da mesma revisão.
5. Gere um relatório HTML concluído e, no menu de contexto, escolha **Exportar relatório concluído com Zupt**. Selecione a pasta do relatório, a chave pública verificada e um novo arquivo `.zupt` fora dela.
6. Execute a verificação independente da restauração, conforme os [comandos CLI](#4-command-line-export-and-restore-verification). A mensagem de arquivo cifrado não substitui a conferência do manifesto, SHA-256 e cadeia de custódia.

Preserve evidências originais, mantenha a identidade privada separada e use somente casos autorizados. O worker separado do laboratório não é um serviço automático distribuído nesta versão.
