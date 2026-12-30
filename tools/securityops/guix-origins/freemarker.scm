;;; Verified historical source origin; native qualification pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://archive.apache.org/dist/freemarker/engine/2.3.30/source/apache-freemarker-2.3.30-src.tar.gz")
  (sha256 (base32 "1bgnv3zhbpwd2zmm5ri45sraz1qhrxxjqz3426if7a3ll8nyrpc1")))
