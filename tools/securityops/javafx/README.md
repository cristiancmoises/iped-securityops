# JavaFX 11 scene disposal regression

This is a **laboratory backport of the GlassScene hunk only** from
[OpenJFX JDK-8255248](https://github.com/openjdk/jfx/commit/33abf5d4b3d2b90f66581c4e25c542adf285fadd).
The upstream change also modifies JFXPanel itself and adds a system test;
those changes are not included here. This is not a complete upstream
backport or a native Guix package.

The exact source tested came from the GPLv2 + Classpath Exception
OpenJFX tree in the official [Liberica 11.0.33.1+5 full sources](https://github.com/bell-sw/Liberica/releases/tag/11.0.33.1%2B5).
The archive SHA-256 is
b5a1a24929f0c2b8d192d50d1480d99890ed119e7e9e6fdcb934214c4bd2e358.
Use the patch within the extracted OpenJFX source directory
(patch -p1). Do not replace or redistribute the complete runtime
based on this experiment alone.

The standalone Swing/JFXPanel test uses six WebViews with inert,
synthetic HTML. Run it in an isolated Linux graphical test environment
with the matching JavaFX runtime and Java 17. With the same JavaFX
classes on the classpath, compile the original GlassScene and the patched
GlassScene separately using javac --release 11. Run PanelLifecycle
with the ordinary and detach arguments, with the respective output
directory first on the classpath. The test returns nonzero if an
uncaught JavaFX exception occurs. Confirm actual class loading via
-Xlog:class+load=info. Do not use real evidence in these tests.

See [validation notes](../../../docs/JACKSON-VALIDATION.md) for the
controlled laboratory results and remaining limitations.

## Guix source origin

The companion `guix-source.scm` evaluates to the pinned source origin
with the patch applied within the archive's `openjfx` directory.
Evaluate the derivation without building or installing anything:

```sh
guix build -d -f tools/securityops/javafx/guix-source.scm --no-substitutes
```

This is a source-origin expression, not a package ready to install.
The complete source repack and JavaFX build still need to be carried out
and tested in an isolated build environment, including the native
WebKit and other JavaFX modules.
