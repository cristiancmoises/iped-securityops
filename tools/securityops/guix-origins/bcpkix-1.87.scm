;;; Verified origin only: complete BouncyCastle Guix build pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/org/bouncycastle/bcpkix-jdk18on/1.87/bcpkix-jdk18on-1.87-sources.jar")
  (file-name "bcpkix-jdk18on-1.87-sources.jar")
  (sha256 (base32 "0xwllqrbc253x1c32jamjl232fmhym1bq8ypclsv9di479ki1hbz")))
