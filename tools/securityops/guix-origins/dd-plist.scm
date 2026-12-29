;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/3breadt/dd-plist/tar.gz/6a36a4e94f5c5b1877e5a4409e7937125dc03db0")
  (file-name "dd-plist-1.26.tar.gz")
  (sha256 (base32 "1f8l5k3ms1p9vgli6hl6wn2l6ld3hg1xz1mikq5y4a7kiddzw6p5")))
