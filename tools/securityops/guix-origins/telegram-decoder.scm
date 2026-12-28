;;; Verified source origin only; not yet a complete native Guix package.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/sepinf-inc/telegram-decoder/tar.gz/1410ac070194a239cbf183edef402040f6b78f2f")
  (file-name "telegram-decoder-1.0.14.tar.gz")
  (sha256 (base32 "1za15w3mzva3whjbmq11v2qmw4b77zlqhv8jhcy8bmv8invpawa7")))
