;;; Historical source origin, exact Maven checksum confirmed; native build/license closure pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/commons-logging/commons-logging/1.1.1/commons-logging-1.1.1-sources.jar")
  (sha256 (base32 "19vcd40sbl0adx5x8zsx12i90h8jq9556n8ifbhl3z9nacvqgkf0")))
