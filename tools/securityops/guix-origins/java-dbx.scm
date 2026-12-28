;;; Verified source origin only; not yet a complete native Guix package.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://codeload.github.com/sepinf-inc/java-dbx/tar.gz/7fc3ca566c2f57b82f574aacf05104862e89328c")
  (file-name "java-dbx-1.1-p6.tar.gz")
  (sha256 (base32 "0b0vhglc9kscv8rn5vbdl5brhsllwrxmw6kczflnb7y3c7v9gmwx")))
