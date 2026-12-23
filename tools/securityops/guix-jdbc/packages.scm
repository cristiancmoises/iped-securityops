;;; Experimental Guix package candidates.  No installation or publication.
;;; The two libraries are built from source.  The fixed Maven compiler
;;; classpath is a bootstrap input, not a complete source-only Java closure.
(use-modules (guix packages)
             (guix download)
             (guix gexp)
             (guix modules)
             (guix build-system trivial)
             ((guix licenses) #:prefix license:)
             (gnu packages base)
             (gnu packages bash)
             (gnu packages java))

(define (maven-jar coordinate filename hash)
  (origin
    (method url-fetch)
    (uri (string-append "https://repo.maven.apache.org/maven2/"
                        coordinate "/" filename))
    (file-name filename)
    (sha256 (base32 hash))))

(define mchange-source
  (maven-jar "com/mchange/mchange-commons-java/0.7.1"
             "mchange-commons-java-0.7.1-sources.jar"
             "02y3dl6qplcrsw8m7glilmn7b81ksxxi9bh4j5jpp662ly1d6w2i"))
(define c3p0-source
  (maven-jar "com/mchange/c3p0/0.15.1"
             "c3p0-0.15.1-sources.jar"
             "1ydg53a7q4k8kin01mk783dxw1r3bg6dg8abc33iqs6hl394l274"))

;; Explicit, checksum-pinned bootstrap classpath; no dependency download from
;; javac or Maven, and no bundled copies of these JARs in either output.
(define config-jar
  (maven-jar "com/typesafe/config/1.3.4" "config-1.3.4.jar"
             "0f0l7yxapmn89lqxz7262r7qhyi0z9faim4ksf34y5a3h4fr7a4a"))
(define bridge-jar
  (maven-jar "org/apache/logging/log4j/log4j-1.2-api/2.25.6"
             "log4j-1.2-api-2.25.6.jar"
             "1ds6khgh04v5g9j700fcsmqyhva14f5g478m6hxphb7np8l57h4m"))
(define log4j-api-jar
  (maven-jar "org/apache/logging/log4j/log4j-api/2.25.6"
             "log4j-api-2.25.6.jar"
             "0m2a8akjv95ycyr94d8z427x2z10yy4g8w3sj53zbym0yr91q7v0"))
(define log4j-core-jar
  (maven-jar "org/apache/logging/log4j/log4j-core/2.25.6"
             "log4j-core-2.25.6.jar"
             "1j3hd5krkmd71r25y8cj0dkdj70a6v17616vwscmf8bz11kj2fkl"))
(define slf4j-jar
  (maven-jar "org/slf4j/slf4j-api/1.7.25"
             "slf4j-api-1.7.25.jar"
             "0yavwayiv5pkbzvlvmqaaqpxsa9xn9xpcbjr2ywac7awbl4s1i0q"))
(define build-script
  (local-file (string-append (dirname (current-filename)) "/build-jar.sh")
              "build-jdbc-jar.sh"))

(define (build-arguments source filename extra-classpath)
  (list
   #:modules '((guix build utils) (srfi srfi-13))
   #:builder
   (with-imported-modules (source-module-closure '((guix build utils)))
     #~(begin
         (use-modules (guix build utils) (srfi srfi-13))
         (setenv "PATH"
                 (string-append #$openjdk17:jdk "/bin:" #$openjdk17 "/bin:"
                                #$coreutils "/bin:" #$findutils "/bin:"
                                #$bash-minimal "/bin"))
         (let ((target (string-append #$output "/share/java/" #$filename))
               (license-directory (string-append #$output "/share/licenses")))
           (mkdir-p (dirname target))
           (mkdir-p license-directory)
           (invoke (string-append #$bash-minimal "/bin/sh") #$build-script
                   #$source target
                   (string-join
                    (append (list #$config-jar #$bridge-jar #$log4j-api-jar
                                  #$log4j-core-jar #$slf4j-jar)
                            (list #$@extra-classpath))
                    ":"))
           (for-each
            (lambda (name)
              (copy-file (string-append "classes/" name)
                         (string-append license-directory "/" name)))
            '("LICENSE" "LICENSE-LGPL" "LICENSE-EPL")))))))

(define-public java-mchange-commons-java-iped
  (package
    (name "java-mchange-commons-java-iped")
    (version "0.7.1")
    (source mchange-source)
    (build-system trivial-build-system)
    (arguments
     (build-arguments mchange-source "mchange-commons-java-0.7.1.jar" '()))
    (home-page "https://github.com/swaldman/mchange-commons-java")
    (synopsis "Java utility library for c3p0")
    (description "Common Java utility classes built from the pinned upstream
source archive for IPED.  This experimental recipe preserves upstream licenses
and compiles against an explicitly pinned bootstrap classpath.")
    (license (list license:lgpl2.1+ license:epl1.0))))

(define-public java-c3p0-iped
  (package
    (name "java-c3p0-iped")
    (version "0.15.1")
    (source c3p0-source)
    (build-system trivial-build-system)
    (propagated-inputs (list java-mchange-commons-java-iped))
    (arguments
     (build-arguments c3p0-source "c3p0-0.15.1.jar"
                      (list (file-append java-mchange-commons-java-iped
                                         "/share/java/mchange-commons-java-0.7.1.jar"))))
    (home-page "https://www.mchange.com/projects/c3p0/")
    (synopsis "JDBC connection pool")
    (description "JDBC connection pooling library built from the pinned
upstream source archive for the IPED validation candidate.")
    (license (list license:lgpl2.1+ license:epl1.0))))

(list java-mchange-commons-java-iped java-c3p0-iped)
