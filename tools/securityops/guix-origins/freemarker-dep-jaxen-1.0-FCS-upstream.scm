;;; Historic official release for source-only compatibility analysis.
;;; The archive includes bundled JARs. Never use them as native build inputs;
;;; EXML source/license unresolved; exclude optional adapters until reviewed.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://downloads.sourceforge.net/project/jaxen/jaxen/1-0-FCS/jaxen-1.0-FCS.tar.gz")
  (sha256 (base32 "0xv3nzira2xqr2wk75jgfrdi3g8j3i10r3sfdgz4xpp9cms9kdnf")))
