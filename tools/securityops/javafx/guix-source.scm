;;; Declarative source origin for the experimental JavaFX 11 backport.
;;; This is not an OpenJFX runtime package or a JavaFX build recipe.
(use-modules (guix packages)
             (guix download)
             (guix gexp))

(origin
  (method url-fetch)
  (uri (string-append
        "https://github.com/bell-sw/Liberica/releases/download/11.0.33.1%2B5/"
        "bellsoft-jdk11.0.33.1%2B5-src-full.tar.gz"))
  (file-name "liberica-11.0.33.1-5-src-full.tar.gz")
  (sha256
   (base32 "0n73s95lq89lp7f6z7kykq8yv44qv60183fmjb8vihph554s58dm"))
  (patches (list (local-file "glassscene-8255248.patch")))
  ;; The archive contains the OpenJFX root below the full JDK tree.
  (patch-flags '("-p1" "-d" "openjfx")))
