;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://codeload.github.com/hsiafan/apk-parser/tar.gz/e10eeb198d028c49e09a0fca6a25bdb3998a282c")
  (file-name "apk-parser-2.6.10.tar.gz")
  (sha256 (base32 "0nsy0bsb65c9bb8niapv7aww4454x95dfs5gdvng8jfy6ikk246w")))
