# IPED + Zupt: experimental validation

## Scope and reproducibility

Independent GPL-3.0-or-later fork of IPED 4.3.1. The changes preserve upstream history and notices. The export action is opt-in and targets **completed report copies**; it does not replace the acquisition, original evidence, or forensic chain-of-custody process. The local exporter requires Bubblewrap isolation and will refuse to run if that isolation is unavailable. Do not weaken container or system isolation to run it.

| Validation | Outcome |
| --- | --- |
| Signature detection | 13 synthetic tests passed, including named Windows Recycle Bin index formats and negative cases; the input stream position was preserved. |
| GUI command construction and isolation failure | Java 11-compatible sources compiled and smoke checks passed. Invalid selections and existing destinations were rejected; an unavailable sandbox returns a specific failure. |
| Exporter isolation preflight | Regression passed; cancellation happens before staging when sandbox creation fails. |
| Controlled offline integration pilot | The actual optional IPED menu requested export by a dedicated isolated worker; Zupt 5.2.12 sealed a finished synthetic report. The result was returned to the GUI after independent restore and SHA-256 comparison. The transfer was operator-mediated, not an autonomous service included here. |
| Full report pilot | 1,158 report files, 278,733,767 input bytes; 257,075,821 encrypted archive bytes using VaptVupt level 7, hybrid ML-KEM-1024 + X25519 and authenticated format 1.7. The 1,158 restored files and the manifest matched; the 12 original RAW/E01 input hashes remained unchanged. |

These are acceptance checks, not performance benchmarks and not a claim that all upstream parsers or the entire newly built distribution have been qualified. Only owner-authorized synthetic test inputs were used. The smaller GUI pilot was also repeated for screenshots. The experimental worker implementation and private laboratory data are **not** shipped by this source branch.

**Pending:** native GNU Guix package build and full dependency/license review, reproducible offline build of the complete application, automated transport between isolated environments, broader parser and production qualification. No binary release is provided by this fork at this stage.

## Português

Fork independente e experimental do IPED 4.3.1, preservando a licença, os avisos e o histórico original. O exportador é opcional e trabalha apenas com cópias de relatórios HTML concluídos. Exige isolamento Bubblewrap, não altera as evidências de origem e não promete, por si só, a cadeia de custódia.

Os 13 testes sintéticos de detecção, a verificação do menu Java e a regressão do isolamento passaram. Em um piloto offline controlado, o menu real solicitou a exportação ao Zupt 5.2.12 em um worker isolado, com transferência mediada pelo operador. O relatório completo tinha 1.158 arquivos (278.733.767 bytes); o arquivo cifrado ficou com 257.075.821 bytes, usando VaptVupt nível 7 e ML-KEM-1024 + X25519. Todos os arquivos restaurados e o manifesto foram conferidos; os 12 hashes RAW/E01 de origem não mudaram.

Não é uma versão oficial do IPED nem uma homologação para produção. O empacotamento nativo para GNU Guix, a revisão integral das dependências/licenças, a automação da transferência e a validação ampla de parsers continuam em desenvolvimento. Nenhuma evidência real ou material privado do laboratório integra o repositório.
