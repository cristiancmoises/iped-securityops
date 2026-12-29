;;; Historical release source; compile-only JNI interface qualification.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://javabog.dk/jmagick/old_website/web.aanet.com.au/ttey/quickload/JMagick-6.2.4-0.tar.gz")
  (file-name "JMagick-6.2.4-0.tar.gz")
  (sha256 (base32 "1i2bi05pbqyjxw02ks6yg8vzw5gi16v72f481fprdsisy93pdxvw")))
