;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/dampcake/bencode/tar.gz/7aae33c17824f3ac54f2469448ad99db6199861b")
  (file-name "bencode-1.4.1.tar.gz")
  (sha256 (base32 "11y21xwhzjnwmljq4a7hxzd5wlm55brrv8wgaaqhsvrhnqminfzw")))
