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
    (when (neg? (tcc-compile-string s c-code))
      (throw (ex-info "TCC compile failed" {})))
    (when (neg? (tcc-relocate s TCC_RELOCATE_AUTO))
      (throw (ex-info "TCC relocate failed" {})))
    s))

;; --- JIT generic helper (Color* -> uint32 value via Color struct) ---
(def tcc-state
  (jit-compile
   "typedef struct Color { unsigned char r, g, b, a; } Color;
    typedef union { Color c; unsigned int u; } ColorVal;
    unsigned int color_val(const Color *p) { ColorVal v; v.c = *p; return v.u; }"))
(def color-val (ffi/cfn (tcc-get-symbol tcc-state "color_val") [:pointer] :uint32))

;; --- raylib ---
(def raylib (ffi/load-system-library "raylib"))
(def InitWindow      (ffi/cfn raylib "InitWindow"      [:int :int :string] :void))
(def SetTargetFPS    (ffi/cfn raylib "SetTargetFPS"    [:int] :void))
(def BeginDrawing    (ffi/cfn raylib "BeginDrawing"    [] :void))
(def EndDrawing      (ffi/cfn raylib "EndDrawing"      [] :void))
(def DrawFPS         (ffi/cfn raylib "DrawFPS"         [:int :int] :void))
(def GetRandomValue  (ffi/cfn raylib "GetRandomValue"  [:int :int] :int))
(def DrawRectangle   (ffi/cfn raylib "DrawRectangle"   [:int :int :int :int :uint32] :void))
(def ClearBackground (ffi/cfn raylib "ClearBackground" [:uint32] :void))
(def DrawText        (ffi/cfn raylib "DrawText"        [:string :int :int :int :uint32] :void))

(def color [:struct [[:r :uint8] [:g :uint8] [:b :uint8] [:a :uint8]]])
(def arena (ffi/confined-arena))
(defn make-color [r g b a]
  (let [p (ffi/alloc arena color)]
    (ffi/write p color {:r r :g g :b b :a a})
    (color-val p)))

(def RAYWHITE (make-color 245 245 245 255))
(def MAGENTA  (make-color 255 0 255 255))
(def BLACK    (make-color 0 0 0 255))

(InitWindow 1280 720 "libtcc JIT benchmark")
(SetTargetFPS 60)

(def n 300000)
(def s (str "Benchmark (libtcc) n = " n))

(loop []
  (BeginDrawing)
  (ClearBackground RAYWHITE)
  (dotimes [_ n]
    (DrawRectangle (GetRandomValue 0 600) (GetRandomValue 0 600) 10 10 MAGENTA))
  (DrawFPS 190 100)
  (DrawText s 190 170 20 BLACK)
  (EndDrawing)
  (recur))
