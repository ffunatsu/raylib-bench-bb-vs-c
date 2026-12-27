# raylib-bench-bb-vs-c

Currently, with babashka ffi:

- Clojure is as almost fast enough as C/C++ (or slightly slower)
- Babashka is 6x slower than Clojure

## C

```bash
# compile (example)
$ gcc test-bench.c -O3 -lraylib -L. -I. -o test-bench

# (on macOS, for example)
$ brew install raylib
$ gcc test-bench.c -O3 -lraylib -L/opt/homebrew/lib -I/opt/homebrew/include -o test-bench
```

## Babashka, Clojure

NOTE: Clojure is much faster than babashka (while babashka is easier to use)

```bash
# babashka
$ bb test-bench.clj

# clojure
$ clj -M:run test-bench.clj
$ clj -M:run:mac test-bench.clj # macOS
```
