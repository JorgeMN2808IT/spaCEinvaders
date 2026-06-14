# spaCEinvaders

Dependencias necesarias para Windows
JDK 26 Oracle
GCC para UCRT64
Make
Raylib para UCRT64


Commands:

Initialize Java Server (Path: \spaCEinvaders in powershell): 
javac -d core-server/out (Get-ChildItem -Recurse core-server/src/main/java -Filter *.java).FullName
java -cp core-server/out com.spaceinvaders.Launcher

Initialize Launcher Client from C (Path:spaCEinvaders\player-client-c):


cd /c/Users/j2005/OneDrive/Documentos/spaCEinvaders/player-client-c
mkdir -p bin

gcc -Wall -Wextra -std=c11 \
src/main.c \
src/app/client_app.c \
src/net/socket_client.c \
src/protocol/command_builder.c \
src/protocol/state_decoder.c \
src/model/client_state.c \
src/graphics/window_renderer.c \
-o bin/player-client.exe \
-lraylib -lopengl32 -lgdi32 -lwinmm -lws2_32

./bin/player-client.exe

./bin/player-client.exe spectator

