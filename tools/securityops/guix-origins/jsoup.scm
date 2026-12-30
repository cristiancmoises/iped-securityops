;;; Exact historical source origin; bounded native qualification, not upgrade.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://codeload.github.com/jhy/jsoup/tar.gz/dcf3c8ba5a0963260999f463ee80b6a787928bb9")
  (file-name "jsoup-1.13.1.tar.gz")
  (sha256 (base32 "12hysyq2r2p5crjli6fjs0yxq2j2xkz32yrghh2kizbnyrl9yxva")))
