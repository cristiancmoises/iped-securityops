;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/stleary/JSON-java/tar.gz/24fafcffebf2f217fe7aa2d60438019893a0a509")
  (file-name "json-java-20250517.tar.gz")
  (sha256 (base32 "1xj2l6gihyj15wvviwnkjjhpxac2r1pips10wnak5839cly71bz4")))
