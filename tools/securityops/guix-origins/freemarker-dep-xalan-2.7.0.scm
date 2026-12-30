;;; Historical source origin, exact Maven checksum confirmed; native build/license closure pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://repo.maven.apache.org/maven2/xalan/xalan/2.7.0/xalan-2.7.0-sources.jar")
  (sha256 (base32 "0n8jysxmpxb3dgx3p5acvkk7csflkvdkyypi3d4x9b5hd7fxngy7")))
