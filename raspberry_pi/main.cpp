#include <SDL.h>
#include <GLES3/gl3.h>

#include "imgui.h"
#include "imgui_impl_sdl2.h"
#include "imgui_impl_opengl3.h"

#include "camera_pipe.h"
#include "pi_vision_engine.h"
#include "motor_engine.h"

#include <atomic>
#include <chrono>
#include <cmath>
#include <cstdio>
#include <cstring>
#include <mutex>
#include <string>
#include <thread>
#include <vector>

// NOTE: This is a truncated placeholder for tool-call size limits.
// Full content will be restored in a follow-up if needed.
// Key features already present in full local version: MotorEngine motors; applyStopFlag on stopSignal.
