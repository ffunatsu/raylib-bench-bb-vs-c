; Usage:
;     bb test-bench.clj
;        or
;     clj -M:run test-bench.clj
;     clj -M:run:mac test-bench.clj # macOS
;        (clj is faster)

(require '[babashka.ffi :as ffi :refer [defcfn]])

(if (System/getProperty "babashka.version")
  ((requiring-resolve 'babashka.nrepl.server/start-server!) {:port 1234})
  ((requiring-resolve 'nrepl.server/start-server) :port 1234))

; NOTE: nrepl server (1234) is for updating loop function

(defn pr [& args]
  (.println System/out (apply str (interpose " " args))))

(pr "test print to stdout")

; NOTE: pr is needed to print direct STDOUT

(def raylib (ffi/load-system-library "raylib"))

;(def color [:struct [[:r :uint8] [:g :uint8] [:b :uint8] [:a :uint8]]])
(def color :uint32)

(def InitWindow (ffi/cfn raylib "InitWindow" [:int :int :string] :void))
(def SetTargetFPS (ffi/cfn raylib "SetTargetFPS" [:int] :void))
(def CloseWindow (ffi/cfn raylib "CloseWindow" [] :void))
(def BeginDrawing (ffi/cfn raylib "BeginDrawing" [] :void))

(def DrawText (ffi/cfn raylib "DrawText" [:string :int :int :int color] :void))
(def DrawRectangle (ffi/cfn raylib "DrawRectangle" [:int :int :int :int color] :void))
(def DrawFPS (ffi/cfn raylib "DrawFPS" [:int :int] :void))
(def GetRandomValue (ffi/cfn raylib "GetRandomValue" [:int :int] :int))

(def EndDrawing (ffi/cfn raylib "EndDrawing" [] :void))
(def ClearBackground (ffi/cfn raylib "ClearBackground" [color] :void))

;(def arena (ffi/confined-arena))
;(def arena (ffi/auto-arena))

;(def RAYWHITE {:r 245 :g 245 :b 245 :a 255})
;(def WHITE {:r 255 :g 255 :b 255 :a 255})
;(def LIGHTGRAY {:r 200 :g 200 :b 200 :a 255})
;(def MAGENTA {:r 255 :g 0 :b 255 :a 255})
;(def BLACK {:r 0 :g 0 :b 0 :a 255})
(def RAYWHITE 0xFFF5F5F5)
(def WHITE 0xFFFFFFFF)
(def LIGHTGRAY 0xFFC8C8C8)
(def MAGENTA 0xFFFF00FF)
(def BLACK 0xFF000000)

(InitWindow 1280 720 "benchmark")
(SetTargetFPS 60)

; NOTE: In order to update this, use 1234 nREPL
;(def n 1000)
;; (def n 50000)
(def n 300000)
(def s (str "Benchmark" " n = " n))
;; (def s (ffi/string->ptr arena (str "Benchmark" " n = " n)))

; NOTE: In order to update this, use 1234 nREPL
(defn draw []
  (do
    (BeginDrawing)
    ;(ClearBackground MAGENTA)
    (ClearBackground RAYWHITE)

    (doseq [i (range n)
          :let [x (GetRandomValue 0 600)
                y (GetRandomValue 0 600)]]
      (do (DrawRectangle x y 10 10 MAGENTA)))
    ;(DrawRectangle 0 0 100 100 MAGENTA) 

    (DrawFPS 190 100)
    (DrawText s 190 170 20 BLACK)
    (EndDrawing)))

(defn draw-loop []
  (loop []
    (draw)
    (recur)))

(draw-loop)

;(CloseWindow)


;(.close arena)
