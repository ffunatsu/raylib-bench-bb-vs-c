#include <stdio.h>
#include "raylib.h"

// compile (example): gcc test-bench.c -O3 -lraylib -L. -o test-bench
//    (on macOS, for example): brew install raylib; gcc test-bench.c -O3 -lraylib -L/opt/homebrew/lib -I/opt/homebrew/include -o test-bench

int main(){
    InitWindow(1280, 720, "benchmark");
    SetTargetFPS(60);

    int n = 300000;
    char s[100];
    sprintf(s, "Benchmark n = %d", n);

    while(true){
        BeginDrawing();
        // ClearBackground(MAGENTA);
        ClearBackground(RAYWHITE);

        for(int i=0; i<n; ++i){
            int x = GetRandomValue(0, 600);
            int y = GetRandomValue(0, 600);
            DrawRectangle(x,y,10,10,MAGENTA);
        }

        // DrawRectangle(0,0,100,100,MAGENTA);

        DrawFPS(190,100);

        DrawText(s,190,170,20,BLACK);
        EndDrawing();
    }

    return 0;
}
