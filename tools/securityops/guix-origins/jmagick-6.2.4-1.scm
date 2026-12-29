;;; Historical release source; compile-only JNI interface qualification.
(use-modules (guix packages) (guix download))
(origin
  (method url-fetch)
  (uri "https://javabog.dk/jmagick/old_website/web.aanet.com.au/ttey/quickload/JMagick-6.2.4-1.tar.gz")
  (file-name "JMagick-6.2.4-1.tar.gz")
  (sha256 (base32 "0w2sgvpdblx9z62hd6kba02vhwaj3v89mpyrbxmqvff3wvcff0gp")))
