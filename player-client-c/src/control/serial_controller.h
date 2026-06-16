#ifndef SERIAL_CONTROLLER_H
#define SERIAL_CONTROLLER_H

typedef enum {
    CONTROL_ACTION_NONE = 0,
    CONTROL_ACTION_LEFT,
    CONTROL_ACTION_RIGHT,
    CONTROL_ACTION_SHOOT
} ControlAction;

typedef struct {
    int connected;
    void *handle;
    char lineBuffer[64];
    int lineLength;
} SerialController;

void serial_controller_init(SerialController *controller);
int serial_controller_open(SerialController *controller, const char *portName);
ControlAction serial_controller_poll(SerialController *controller);
void serial_controller_close(SerialController *controller);

#endif