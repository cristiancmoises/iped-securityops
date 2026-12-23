;;; Verified origin only: complete BouncyCastle Guix build pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/org/bouncycastle/bcutil-jdk18on/1.87/bcutil-jdk18on-1.87-sources.jar")
  (file-name "bcutil-jdk18on-1.87-sources.jar")
  (sha256 (base32 "0qxmvxmflp6azcpkg8c4k91jgnqfrm9b44pppr551d88v3wl6h3n")))
