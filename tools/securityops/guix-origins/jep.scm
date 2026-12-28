;;; Verified source origin only; not yet a complete native Guix package.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/ninia/jep/tar.gz/ea9493b07637f939a8e0099a5f54a5aba1790940")
  (file-name "jep-4.0.3.tar.gz")
  (sha256 (base32 "1qswbxqkpiyxwgkwiwj0l3nrgz337ip9z2d2lm3hcam1q1902wlk")))
