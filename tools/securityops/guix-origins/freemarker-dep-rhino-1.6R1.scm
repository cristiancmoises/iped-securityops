;;; Historical source origin only; license and native build qualification pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://codeload.github.com/mozilla/rhino/tar.gz/adee519f290001d251592f67e8ee84279e31ebaa")
  (file-name "rhino-adee519.tar.gz")
  (sha256 (base32 "1cadym25hs691vwikc9bf10v8xspwyiwp5qfjq2f178qmd9rj0sx")))
