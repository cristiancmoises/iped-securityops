;;; Verified source origin only; not yet a complete native Guix package.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://github.com/yawkat/lz4-java/archive/2ad243ba626e6f01170e46cfafaada79c0069110.tar.gz")
  (file-name "lz4-java-1.16.0.tar.gz")
  (sha256 (base32 "0xhkv0mb0mpcqh7ckn12w7kvfy4dyvsbs9k0nicmkz38qw7rj80r")))
