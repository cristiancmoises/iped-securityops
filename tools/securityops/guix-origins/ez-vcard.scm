;;; Exact upstream source origin; full Guix packaging pending.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://codeload.github.com/mangstadt/ez-vcard/tar.gz/e5f0603945dc364abc95ab64a4cde3e98cf03a25")
  (file-name "ez-vcard-0.10.6.tar.gz")
  (sha256 (base32 "01gn2vmz2166ggdx0dn4zw1czpfdmjwr7byni1v0g2ddpsg2z8xn")))
