;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://codeload.github.com/tipsy/j2html/tar.gz/dcc7258c8ea8d5036108e49dc00f1e30a4e6d088")
  (file-name "j2html-1.6.0.tar.gz")
  (sha256 (base32 "1qfnqdp323c1p2ip707za68mqs2fmzbqnq4cxd178gghcz5x0l16")))
