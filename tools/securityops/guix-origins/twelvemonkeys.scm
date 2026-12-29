;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://codeload.github.com/haraldk/TwelveMonkeys/tar.gz/447ef6b8eb4864d4a68a25472bd03f9cac33d4bb")
  (file-name "twelvemonkeys-3.8.2.tar.gz")
  (sha256 (base32 "04zlwkcrwss2rw6fxgp3qswbn076yf5ds02zamkss7mlx607jsw9")))
