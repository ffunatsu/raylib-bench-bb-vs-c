(require '[babashka.ffi :as ffi])

;; --- libtcc JIT helper ---
(def tcc (ffi/load-system-library "libtcc"))
(def tcc-new             (ffi/cfn tcc "tcc_new"             [] :pointer))
(def tcc-set-output-type (ffi/cfn tcc "tcc_set_output_type" [:pointer :int] :int))
(def tcc-add-lib-path    (ffi/cfn tcc "tcc_add_library_path" [:pointer :string] :int))
(def tcc-add-lib         (ffi/cfn tcc "tcc_add_library"     [:pointer :string] :int))
(def tcc-compile-string  (ffi/cfn tcc "tcc_compile_string"  [:pointer :string] :int))
(def tcc-relocate        (ffi/cfn tcc "tcc_relocate"        [:pointer :long] :int))
(def tcc-get-symbol      (ffi/cfn tcc "tcc_get_symbol"      [:pointer :string] :pointer))

(def TCC_OUTPUT_MEMORY 1)
(def TCC_RELOCATE_AUTO 1)

(defn jit-compile [c-code]
  (let [s (tcc-new)]
    (tcc-set-output-type s TCC_OUTPUT_MEMORY)
    (tcc-add-lib-path s ".")
    (tcc-add-lib s "raylib")
    (when (neg? (tcc-compile-string s c-code))
      (throw (ex-info "TCC compile failed" {})))
    (when (neg? (tcc-relocate s TCC_RELOCATE_AUTO))
      (throw (ex-info "TCC relocate failed" {})))
    s))

;; --- JIT wrapper ---
(def c-wrapper "
typedef struct Color { unsigned char r, g, b, a; } Color;
void DrawRectangle(int posX, int posY, int width, int height, Color color);
void ClearBackground(Color color);
void DrawText(const char *text, int posX, int posY, int fontSize, Color color);

void DrawRectanglePtr(int x, int y, int w, int h, const Color *c) { DrawRectangle(x, y, w, h, *c); }
void ClearBackgroundPtr(const Color *c) { ClearBackground(*c); }
void DrawTextPtr(const char *t, int x, int y, int fs, const Color *c) { DrawText(t, x, y, fs, *c); }
")

(def tcc-state (jit-compile c-wrapper))

(def DrawRectanglePtr   (ffi/cfn (tcc-get-symbol tcc-state "DrawRectanglePtr")   [:int :int :int :int :pointer] :void))
(def ClearBackgroundPtr (ffi/cfn (tcc-get-symbol tcc-state "ClearBackgroundPtr") [:pointer] :void))
(def DrawTextPtr        (ffi/cfn (tcc-get-symbol tcc-state "DrawTextPtr")        [:string :int :int :int :pointer] :void))

;; --- raylib ---
(def raylib (ffi/load-system-library "raylib"))
(def InitWindow     (ffi/cfn raylib "InitWindow"     [:int :int :string] :void))
(def SetTargetFPS   (ffi/cfn raylib "SetTargetFPS"   [:int] :void))
(def BeginDrawing   (ffi/cfn raylib "BeginDrawing"   [] :void))
(def EndDrawing     (ffi/cfn raylib "EndDrawing"     [] :void))
(def DrawFPS        (ffi/cfn raylib "DrawFPS"        [:int :int] :void))
(def GetRandomValue (ffi/cfn raylib "GetRandomValue" [:int :int] :int))

(def color [:struct [[:r :uint8] [:g :uint8] [:b :uint8] [:a :uint8]]])
(def arena (ffi/confined-arena))
(defn make-color [r g b a]
  (let [p (ffi/alloc arena color)]
    (ffi/write p color {:r r :g g :b b :a a})
    p))

(def RAYWHITE (make-color 245 245 245 255))
(def MAGENTA  (make-color 255 0 255 255))
(def BLACK    (make-color 0 0 0 255))

(InitWindow 1280 720 "libtcc JIT benchmark")
(SetTargetFPS 60)

(def n 300000)
(def s (str "Benchmark (libtcc) n = " n))

(loop []
  (BeginDrawing)
  (ClearBackgroundPtr RAYWHITE)
  (dotimes [_ n]
    (DrawRectanglePtr (GetRandomValue 0 600) (GetRandomValue 0 600) 10 10 MAGENTA))
  (DrawFPS 190 100)
  (DrawTextPtr s 190 170 20 BLACK)
  (EndDrawing)
  (recur))
