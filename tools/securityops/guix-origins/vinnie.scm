;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/mangstadt/vinnie/tar.gz/406f6cfcf87e8b03b50ab249fe4c4a5df36a7b2c")
  (file-name "vinnie-2.0.2.tar.gz")
  (sha256 (base32 "1ia5f6lvypfxxx0yq36cgdav2j9bw1rn0dhcmhi2rsvd4zn8nrly")))
