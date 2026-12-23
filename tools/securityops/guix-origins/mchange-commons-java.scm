;;; Verified source origin only; not yet a complete native Guix package.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/com/mchange/mchange-commons-java/0.7.1/mchange-commons-java-0.7.1-sources.jar")
  (file-name "mchange-commons-java-0.7.1-sources.jar")
  (sha256 (base32 "02y3dl6qplcrsw8m7glilmn7b81ksxxi9bh4j5jpp662ly1d6w2i")))
