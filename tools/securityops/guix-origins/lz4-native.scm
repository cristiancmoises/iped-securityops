;;; Exact LZ4 C submodule of lz4-java 1.16.0; source origin only.
(use-modules (guix packages) (guix download))

(origin
  (method url-fetch)
  (uri "https://github.com/lz4/lz4/archive/aa4647fad575d01a874aaaadcdbe8e6a40e072f5.tar.gz")
  (file-name "lz4-native-aa4647fad575d01a874aaaadcdbe8e6a40e072f5.tar.gz")
  (sha256 (base32 "1jqypns2qng3dvqvzl0z3qbbrmna4grpjhs9w5i6f3sxs36hssfk")))
