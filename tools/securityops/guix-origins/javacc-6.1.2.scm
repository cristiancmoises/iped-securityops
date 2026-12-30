;;; Historical source archive for FreeMarker's parser-generation dependency.
;;; The archive contains generated Java sources; do not use embedded binary
;;; bootstrap or JUnit JARs for the native qualification build.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/net/java/dev/javacc/javacc/6.1.2/javacc-6.1.2-sources.jar")
  (sha256 (base32 "02xw2ndrnwj3i0ydbjwqmy1fgry8s38dj3b7wwl78fxd0d1imkp0")))
