## MotionRemote (Android, Java)

Control de reproducción con gestos y movimiento usando CameraX + ML Kit (Pose) y sensores.

### Arquitectura

```
com.example.motionremote/
 ├─ ui/
 │   ├─ MainActivity (permisos, UI, receivers, inicia servicio)
 │   └─ CameraXFragment (preview + análisis)
 ├─ ml/
 │   └─ HandGestureAnalyzer (Pose wrist>shoulder → PLAY/PAUSE)
 ├─ sensors/
 │   ├─ ShakeDetector (high-pass + ventana)
 │   └─ MotionService (foreground + HandlerThread + NEXT)
 ├─ receivers/
 │   ├─ GestureCommandReceiver (aplica comandos al MiniPlayer)
 │   └─ MotionReceiver (logs opcionales)
 ├─ core/
 │   ├─ GestureEvents (acciones/constantes)
 │   ├─ Debounce (anti-spam)
 │   └─ MiniPlayer (estado playing y pista)
 └─ util/
     └─ PermissionsHelper (runtime CAMERA)
```

### Permisos
- CAMERA
- FOREGROUND_SERVICE
- WAKE_LOCK

### Cómo correr
1. Abrir en Android Studio (JDK 17).
2. Conectar dispositivo real (minSdk 24+), habilitar cámara y sensores.
3. Build & Run. Aceptar permiso de cámara.

### Controles / Pruebas rápidas
- Gesto mano: muñeca derecha por encima del hombro derecho por varias frames (fallback Pose) ⇒ PLAY/PAUSE.
- Sacudir: picos >2.3g durante ~500 ms ⇒ NEXT.

### Hilos y concurrencia
- ML: ExecutorService single-thread en `HandGestureAnalyzer`.
- Sensores: `HandlerThread` en `MotionService` (registro de SensorManager en su Looper).
- UI: main thread; CameraX `STRATEGY_KEEP_ONLY_LATEST`.

### Broadcasts internos
- `ACTION_GESTURE_COMMAND` con `PLAY_PAUSE` y `NEXT` (limitado a la app con setPackage).
- Receivers registrados dinámicamente en `MainActivity`.

### Limitaciones
- Iluminación, framing y variabilidad corporal afectan al gesto (heurística simple).
- Pose on-device: precisión moderada; debounce ≥1200 ms para evitar spam.
- Clasificación de mano abierta/puño no incluida (si ML Kit Hands no está disponible) → se usa fallback Pose.

### Posibles mejoras
- Clasificador de manos dedicado (si el entorno dispone de ML Kit Hand).
- Integración con un reproductor real (MediaSession/ExoPlayer).
- Calibración adaptativa de umbrales de sacudida.

