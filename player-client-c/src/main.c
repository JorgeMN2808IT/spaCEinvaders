#include <stdio.h>
#include <string.h>

#include "app/client_app.h"

int main(int argc, char *argv[]) {
    int spectatorMode = 0;
    const char *serialPortName = NULL;

    if (argc > 1) {
        if (strcmp(argv[1], "spectator") == 0) {
            spectatorMode = 1;
        } else {
            serialPortName = argv[1];
        }
    }

    if (argc > 2) {
        if (strcmp(argv[1], "spectator") == 0) {
            serialPortName = argv[2];
        }
    }

    run_client_app(spectatorMode, serialPortName);

    return 0;
}