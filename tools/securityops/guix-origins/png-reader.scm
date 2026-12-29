;;; Exact upstream source origin; native package and binary comparison pending.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/sepinf-inc/png-reader/tar.gz/c3814c667f11d2c2fdc87a5b6d625b61681d151a")
  (file-name "png-reader-jdk11+28-p1.tar.gz")
  (sha256 (base32 "1hzsgidxz1imnlqvdarahpnfn75kghkcqpszgjp0vy6sxnqgx9v6")))
