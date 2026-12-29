;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/openjson/openjson/tar.gz/f968008a140414cd9a2505a071b2121688c07ea5")
  (file-name "openjson-1.0.12.tar.gz")
  (sha256 (base32 "00vqix40kskwkkhq181cqnsi4caj1n1ndyrcvpzjzm92mphx8v9c")))
