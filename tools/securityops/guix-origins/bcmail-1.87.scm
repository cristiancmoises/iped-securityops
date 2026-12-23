;;; Verified origin only: complete BouncyCastle Guix build pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/org/bouncycastle/bcmail-jdk18on/1.87/bcmail-jdk18on-1.87-sources.jar")
  (file-name "bcmail-jdk18on-1.87-sources.jar")
  (sha256 (base32 "0406j3zzmw2is30zbsq7hh79529y47smnhrncpmf0sif1sjqgqd4")))
