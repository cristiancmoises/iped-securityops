;;; Experimental x86_64-linux source build.  Maven/OSGi release parity and
;;; the complete source-only build-tool dependency closure are not established.
(use-modules (guix packages) (guix download) (guix gexp) (guix modules)
             (guix build-system trivial)
             ((guix licenses) #:prefix license:)
             (gnu packages base) (gnu packages bash) (gnu packages compression)
             (gnu packages commencement) (gnu packages java) (gnu packages linux))

(define java-source
  (origin
    (method url-fetch)
    (uri "https://github.com/yawkat/lz4-java/archive/2ad243ba626e6f01170e46cfafaada79c0069110.tar.gz")
    (file-name "lz4-java-1.16.0.tar.gz")
    (sha256 (base32 "0xhkv0mb0mpcqh7ckn12w7kvfy4dyvsbs9k0nicmkz38qw7rj80r"))))

(define native-source
  (origin
    (method url-fetch)
    (uri "https://github.com/lz4/lz4/archive/aa4647fad575d01a874aaaadcdbe8e6a40e072f5.tar.gz")
    (file-name "lz4-native-aa4647fad575d01a874aaaadcdbe8e6a40e072f5.tar.gz")
    (sha256 (base32 "1jqypns2qng3dvqvzl0z3qbbrmna4grpjhs9w5i6f3sxs36hssfk"))))

;; This fixed build-only bootstrap artifact supplies the upstream template
;; generator.  It is not shipped in the output.
(define mvel-generator
  (origin
    (method url-fetch)
    (uri "https://repo.maven.apache.org/maven2/org/mvel/mvel2/2.6.0.Final/mvel2-2.6.0.Final.jar")
    (file-name "mvel2-2.6.0.Final.jar")
    (sha256 (base32 "0a95bzv6c02bi5rxdk1ainq5w3dnaqd8s9sj660db96fjgnm7fs5"))))

(define build-script
  (local-file (string-append (dirname (current-filename)) "/build-lz4.sh")
              "build-lz4.sh"))

(define-public java-lz4-iped
  (package
    (name "java-lz4-iped")
    (version "1.16.0")
    (source java-source)
    (build-system trivial-build-system)
    (supported-systems '("x86_64-linux"))
    (arguments
     (list
      #:modules '((guix build utils))
      #:builder
      (with-imported-modules (source-module-closure '((guix build utils)))
        #~(begin
            (use-modules (guix build utils))
            (setenv "PATH"
                    (string-append #$gcc-toolchain-14 "/bin:"
                                   #$openjdk17:jdk "/bin:" #$openjdk17 "/bin:"
                                   #$coreutils "/bin:" #$findutils "/bin:"
                                   #$tar "/bin:" #$gzip "/bin:" #$bash-minimal "/bin"))
            (setenv "JAVA_HOME" #$openjdk17:jdk)
            (setenv "LINUX_UAPI" (string-append #$linux-libre-headers "/include"))
            (let ((target (string-append #$output "/share/java/lz4-java-1.16.0.jar"))
                  (licenses (string-append #$output "/share/licenses")))
              (mkdir-p (dirname target))
              (mkdir-p licenses)
              (invoke (string-append #$bash-minimal "/bin/sh") #$build-script
                      #$java-source #$native-source #$mvel-generator target)
              (for-each
               (lambda (name)
                 (copy-file (string-append "classes/" name)
                            (string-append licenses "/" name)))
               '("LICENSE.txt" "LICENSE-lz4.txt")))))))
    (home-page "https://github.com/yawkat/lz4-java")
    (synopsis "LZ4 and XXHash for Java with Linux amd64 JNI")
    (description "Experimental IPED dependency built from immutable Java and
native LZ4 sources, with a reproducibly ordered multi-release JAR, JNI
implementation and license texts.  The generator is a fixed bootstrap input.")
    (license (list license:asl2.0 license:bsd-2))))

java-lz4-iped
