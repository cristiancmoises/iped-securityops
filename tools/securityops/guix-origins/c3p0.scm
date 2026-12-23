;;; Verified source origin only; not yet a complete native Guix package.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/com/mchange/c3p0/0.15.1/c3p0-0.15.1-sources.jar")
  (file-name "c3p0-0.15.1-sources.jar")
  (sha256 (base32 "1ydg53a7q4k8kin01mk783dxw1r3bg6dg8abc33iqs6hl394l274")))
