;;; Verified source origin only; complete package and dependency closure pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/io/minio/minio/8.6.0/minio-8.6.0-sources.jar")
  (file-name "minio-8.6.0-sources.jar")
  (sha256 (base32 "1p2d92ir8pxdr713s2l0dkgqx43zj0yi61d2r2100xh88lbs7l4z")))
