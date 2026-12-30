;;; Historical Apache source archive for source-only compatibility checks.
;;; Detached signature not validated: historical public key absent from the
;;; retrieved Apache KEYS file. Do not treat this origin as a modern upgrade.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://archive.apache.org/dist/commons/logging/source/commons-logging-1.1.1-src.tar.gz")
  (sha256 (base32 "1clyj0ck97b0aj6529cac2mr8szf9wag1rkaqify3ypbg3x7k6ml")))
