;;; Verified origin only: complete BouncyCastle Guix build pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/org/bouncycastle/bcprov-jdk18on/1.87/bcprov-jdk18on-1.87-sources.jar")
  (file-name "bcprov-jdk18on-1.87-sources.jar")
  (sha256 (base32 "1nqmk8s8hz740nqyidkibafzrc5rbigkvinia07zkzilv20ixw40")))
