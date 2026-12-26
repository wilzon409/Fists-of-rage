package com.tor.tabletopfighter;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.OpenableColumns;
import android.util.Size;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Fists of Rage v1.5.0 — original fighters, camera area-select, solid ground slab.
 * No third-party assets. v1.1: imported Meshy/Krypto GLB actually renders as the
 * player fighter (dependency-free parser in GlbModel.java, flat-shaded Canvas
 * renderer, no textures/bones). ARCore anchoring is still a documented next step.
 */
public class MainActivity extends Activity implements SensorEventListener {

    // ---------- fighter roster (original) ----------
    static class FighterDef {
        String name, style;
        int skin, hair, top, pants, accent;
        int hp; float speed, power;
        FighterDef(String n, String s, int skin, int hair, int top, int pants, int accent,
                   int hp, float speed, float power) {
            this.name = n; this.style = s; this.skin = skin; this.hair = hair;
            this.top = top; this.pants = pants; this.accent = accent;
            this.hp = hp; this.speed = speed; this.power = power;
        }
    }

    // Stats locked by Tor 2026-12-25 (harder spread; FIGHTER_DEFINITIONS.md).
    // VEXA was direction-only (lower HP / high speed / mid power): numbers below
    // are assigned pending Tor confirmation, NOT locked.
    static final FighterDef[] ROSTER = {
        new FighterDef("KAIRO", "Balanced", 0xFFC98A5E, 0xFF1B1B2F, 0xFF0E7C7B, 0xFF22223B, 0xFFFF8C42, 100, 1.00f, 1.00f),
        new FighterDef("VEXA",  "Fast",     0xFFF0C8A0, 0xFFC9CCD6, 0xFF9E0B20, 0xFF14141A, 0xFFE63946,  90, 1.25f, 1.00f),
        new FighterDef("BRAM",  "Grappler", 0xFF8D5A3B, 0xFF2B2118, 0xFF556B2F, 0xFF2F3B1E, 0xFFFFBA08, 130, 0.70f, 1.40f),
        new FighterDef("SOLA",  "Rushdown", 0xFF8A5A33, 0xFFF2EFE6, 0xFFFFC400, 0xFF2B2D42, 0xFFFFFFFF,  80, 1.40f, 0.80f),
        new FighterDef("NYX",   "Counter",  0xFFE8DCC8, 0xFF0B132B, 0xFF1C2541, 0xFF0B132B, 0xFF8B5CF6,  95, 1.20f, 1.00f),
        new FighterDef("ORIN",  "Kicker",   0xFFB07D4F, 0xFF1B1B2F, 0xFFF5F5F0, 0xFF23232B, 0xFF1E9E5A, 100, 1.00f, 1.05f),
    };

    static final int SCR_SELECT = 0, SCR_PLACE = 1, SCR_FIGHT = 2;

    GameView game;
    TextureView preview;
    CameraDevice camera;
    CameraCaptureSession session;
    HandlerThread camThread;
    Handler camHandler;
    SensorManager sensors;
    float gyroX = 0f, gyroY = 0f;       // parallax offsets (px), fallback not world-lock
    float baseAz = Float.NaN, basePitch = Float.NaN;
    String importedGlbLabel = null;
    volatile GlbModel importedModel = null; // parsed GLB, renders as player fighter
    final GlbModel[] rosterModels = new GlbModel[6]; // bundled GLBs, all six since v1.3.0

    GlbModel modelFor(int rosterIndex, boolean isPlayer) {
        if (isPlayer && importedModel != null) return importedModel;
        return rosterModels[rosterIndex];
    }

    void loadBundledModels() {
        final String[] files = {"kairo.glb", "vexa.glb", "bram.glb", "sola.glb", "nyx.glb", "orin.glb"};
        new Thread(new Runnable() { public void run() {
            for (int i = 0; i < files.length; i++) {
                try {
                    java.io.InputStream in = getAssets().open(files[i]);
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[65536]; int n;
                    while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                    in.close();
                    rosterModels[i] = GlbModel.parse(bos.toByteArray(), files[i]);
                } catch (Exception e) { /* fall back to drawn figure */ }
            }
        }}).start();
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        FrameLayout root = new FrameLayout(this);
        preview = new TextureView(this);
        root.addView(preview, new FrameLayout.LayoutParams(-1, -1));
        game = new GameView(this);
        root.addView(game, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        loadBundledModels();

        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        preview.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) { maybeStartCamera(); }
            public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) {}
            public boolean onSurfaceTextureDestroyed(SurfaceTexture st) { stopCamera(); return true; }
            public void onSurfaceTextureUpdated(SurfaceTexture st) {}
        });
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 7);
        }
    }

    @Override public void onRequestPermissionsResult(int rc, String[] p, int[] r) {
        if (rc == 7 && r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED) maybeStartCamera();
        else game.cameraDenied = true;
    }

    void maybeStartCamera() {
        if (camera != null || !preview.isAvailable()) return;
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) return;
        try {
            CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
            String id = null;
            for (String cid : cm.getCameraIdList()) {
                Integer facing = cm.getCameraCharacteristics(cid)
                        .get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) { id = cid; break; }
                if (id == null) id = cid;
            }
            if (id == null) { game.cameraDenied = true; return; }
            StreamConfigurationMap map = cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            Size[] sizes = map.getOutputSizes(SurfaceTexture.class);
            List<Size> list = new ArrayList<Size>(Arrays.asList(sizes));
            Collections.sort(list, new Comparator<Size>() {
                public int compare(Size a, Size b2) {
                    return Long.compare((long) b2.getWidth() * b2.getHeight(),
                                        (long) a.getWidth() * a.getHeight());
                }
            });
            Size pick = list.get(list.size() - 1);
            for (Size s : list) {
                if (s.getWidth() <= 1920 && s.getHeight() <= 1080) { pick = s; break; }
            }
            preview.getSurfaceTexture().setDefaultBufferSize(pick.getWidth(), pick.getHeight());
            camThread = new HandlerThread("cam"); camThread.start();
            camHandler = new Handler(camThread.getLooper());
            cm.openCamera(id, new CameraDevice.StateCallback() {
                public void onOpened(CameraDevice d) {
                    camera = d;
                    try {
                        Surface surf = new Surface(preview.getSurfaceTexture());
                        d.createCaptureSession(Collections.singletonList(surf),
                            new CameraCaptureSession.StateCallback() {
                                public void onConfigured(CameraCaptureSession s) {
                                    session = s;
                                    try {
                                        CaptureRequest.Builder rb =
                                            d.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
                                        rb.addTarget(surf);
                                        rb.set(CaptureRequest.CONTROL_AF_MODE,
                                               CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
                                        s.setRepeatingRequest(rb.build(), null, camHandler);
                                        game.cameraLive = true;
                                    } catch (CameraAccessException e) { game.cameraDenied = true; }
                                }
                                public void onConfigureFailed(CameraCaptureSession s) {
                                    game.cameraDenied = true;
                                }
                            }, camHandler);
                    } catch (CameraAccessException e) { game.cameraDenied = true; }
                }
                public void onDisconnected(CameraDevice d) { d.close(); camera = null; }
                public void onError(CameraDevice d, int e) { d.close(); camera = null; game.cameraDenied = true; }
            }, camHandler);
        } catch (Exception e) {
            game.cameraDenied = true;
        }
    }

    void stopCamera() {
        try { if (session != null) session.close(); } catch (Exception ignored) {}
        try { if (camera != null) camera.close(); } catch (Exception ignored) {}
        session = null; camera = null; game.cameraLive = false;
        if (camThread != null) { camThread.quitSafely(); camThread = null; }
    }

    @Override protected void onResume() {
        super.onResume();
        Sensor rv = sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (rv != null) sensors.registerListener(this, rv, SensorManager.SENSOR_DELAY_GAME);
        if (preview.isAvailable()) maybeStartCamera();
        game.startLoop();
    }

    @Override protected void onPause() {
        super.onPause();
        sensors.unregisterListener(this);
        game.stopLoop();
        stopCamera();
    }

    public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() != Sensor.TYPE_ROTATION_VECTOR) return;
        float[] r = new float[9], o = new float[3];
        SensorManager.getRotationMatrixFromVector(r, e.values);
        SensorManager.getOrientation(r, o);
        float az = o[0], pitch = o[1];
        if (Float.isNaN(baseAz)) { baseAz = az; basePitch = pitch; }
        float dAz = az - baseAz, dPitch = pitch - basePitch;
        while (dAz > Math.PI) dAz -= 2 * (float) Math.PI;
        while (dAz < -Math.PI) dAz += 2 * (float) Math.PI;
        // Small parallax only: scene shifts a few px as the phone moves.
        // This is NOT ARCore world-locking; it just keeps the slab feeling placed.
        gyroX = clamp(-dAz * 140f, -70f, 70f);
        gyroY = clamp(dPitch * 110f, -50f, 50f);
    }
    public void onAccuracyChanged(Sensor s, int a) {}
    void resetGyroBase() { baseAz = Float.NaN; basePitch = Float.NaN; gyroX = 0; gyroY = 0; }
    static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

    // ---------- GLB import: parse + render as the player fighter ----------
    void pickGlb() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, 42);
    }

    @Override protected void onActivityResult(int rc, int res, Intent data) {
        super.onActivityResult(rc, res, data);
        if (rc != 42 || res != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        String name = "render.glb";
        try {
            Cursor c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (ni >= 0 && c.getString(ni) != null) name = c.getString(ni);
                c.close();
            }
        } catch (Exception ignored) {}
        final String fname = name;
        importedGlbLabel = fname + " — loading…";
        game.invalidate();
        new Thread(new Runnable() {
            public void run() {
                try {
                    InputStream in = getContentResolver().openInputStream(uri);
                    if (in == null) throw new Exception("could not open file");
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        bos.write(buf, 0, n);
                        if (bos.size() > 80 * 1024 * 1024)
                            throw new Exception("file over 80 MB — export a smaller GLB");
                    }
                    in.close();
                    final GlbModel model = GlbModel.parse(bos.toByteArray(), fname);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            importedModel = model;
                            importedGlbLabel = fname + " loaded: " + model.vertexCount
                                + " verts, " + model.sourceTriangles + " tris"
                                + (model.sampled
                                    ? " (rendering " + model.triangleCount() + " — triangle cap)"
                                    : "")
                                + " — fights as YOUR fighter";
                            game.invalidate();
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        public void run() {
                            importedGlbLabel = fname + " — " + e.getMessage()
                                + (importedModel != null ? " (previous model kept)"
                                                         : " (placeholder fighter kept)");
                            game.invalidate();
                        }
                    });
                }
            }
        }).start();
    }

    // ================= game view =================
    class GameView extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Random rnd = new Random();
        int screen = SCR_SELECT;
        boolean cameraLive = false, cameraDenied = false;
        int p1Pick = 0, cpuPick = 1, pickStage = 0; // 0 = choosing P1, 1 = choosing CPU
        final PointF[] corners = new PointF[4];     // TL TR BR BL, normalized 0..1
        int cornersSet = 0;
        boolean locked = false;

        // fight state
        class F {
            FighterDef def; float t = 0.3f;       // position along slab 0..1
            float hp, meter = 0; int facing = 1;
            float jumpY = 0, jumpV = 0;
            int state = 0; float stateT = 0;      // 0 idle 1 punch 2 kick 3 block 4 hit 5 ko 6 special
            boolean blocking = false;
            float aiT = 0; int aiMove = 0;
        }
        F a = new F(), b = new F();
        int round = 1, winsA = 0, winsB = 0;
        float timer = 99f, bannerT = 0; String banner = "";
        int phase = 0; // 0 intro, 1 fight, 2 roundEnd, 3 matchEnd
        float projT = -1; int projFrom = 0; float projDmg = 0;
        final boolean[] held = new boolean[8]; // L R J B P K S -
        long lastNs = 0; boolean looping = false;
        final Handler loopH = new Handler();
        final Runnable loopR = new Runnable() {
            public void run() {
                if (!looping) return;
                long now = System.nanoTime();
                float dt = lastNs == 0 ? 0.016f : Math.min(0.05f, (now - lastNs) / 1e9f);
                lastNs = now;
                update(dt);
                invalidate();
                loopH.postDelayed(this, screen == SCR_FIGHT ? 16 : 50); // menus don't need 60fps; keeps input responsive
            }
        };

        GameView(Activity act) { super(act); setFocusable(true); }
        void startLoop() { if (!looping) { looping = true; lastNs = 0; loopH.post(loopR); } }
        void stopLoop() { looping = false; loopH.removeCallbacks(loopR); }

        // ---------- geometry helpers ----------
        PointF[] slabPx(int w, int h) {
            PointF[] out = new PointF[4];
            float[][] def = {{0.18f,0.52f},{0.82f,0.52f},{0.94f,0.82f},{0.06f,0.82f}};
            for (int i = 0; i < 4; i++) {
                PointF c = corners[i];
                float nx = c != null ? c.x : def[i][0];
                float ny = c != null ? c.y : def[i][1];
                out[i] = new PointF(nx * w + gyroX, ny * h + gyroY);
            }
            return out;
        }
        // point on slab at across t, depth d (0 back edge, 1 front edge)
        PointF slabPoint(PointF[] s, float t, float d) {
            float bx = s[0].x + (s[1].x - s[0].x) * t, by = s[0].y + (s[1].y - s[0].y) * t;
            float fx = s[3].x + (s[2].x - s[3].x) * t, fy = s[3].y + (s[2].y - s[3].y) * t;
            return new PointF(bx + (fx - bx) * d, by + (fy - by) * d);
        }
        float fighterScale(PointF[] s, int h) {
            float slabH = Math.abs(s[3].y - s[0].y);
            return clamp(slabH * 0.95f, h * 0.16f, h * 0.46f);
        }

        // Fighter centres stay this far inside the slab ends. The old
        // 0.06..0.94 clamp let the drawn body (half-width + attack lunge)
        // hang past the slab edge under CPU pressure (v1.2 emulator bug).
        static final float SLAB_T_MIN = 0.20f, SLAB_T_MAX = 0.80f;
        float clampSlabT(float t) { return clamp(t, SLAB_T_MIN, SLAB_T_MAX); }
        void enforceSlabBounds() { a.t = clampSlabT(a.t); b.t = clampSlabT(b.t); }

        // ---------- update ----------
        void update(float dt) {
            if (screen != SCR_FIGHT) return;
            if (bannerT > 0) bannerT -= dt;
            if (phase == 0) { // intro
                if (bannerT <= 0) { banner = "FIGHT!"; bannerT = 0.7f; phase = 1; }
                return;
            }
            if (phase == 2 || phase == 3) {
                stepFighter(a, dt); stepFighter(b, dt);
                if (bannerT <= 0) {
                    if (phase == 3) { screen = SCR_SELECT; pickStage = 0; }
                    else startRound();
                }
                return;
            }
            timer -= dt;
            if (timer <= 0) { timer = 0; endRound(a.hp == b.hp ? -1 : (a.hp > b.hp ? 0 : 1), "TIME!"); return; }
            controlPlayer(dt);
            controlCpu(dt);
            stepFighter(a, dt); stepFighter(b, dt);
            // keep separation
            float gap = b.t - a.t;
            if (Math.abs(gap) < 0.085f && a.jumpY == 0 && b.jumpY == 0) {
                float push = (0.085f - Math.abs(gap)) / 2f * Math.signum(gap == 0 ? 1 : gap);
                a.t = clampSlabT(a.t - push);
                b.t = clampSlabT(b.t + push);
            }
            enforceSlabBounds(); // final guard: knockback/separation can't push off-slab
            a.facing = b.t >= a.t ? 1 : -1;
            b.facing = -a.facing;
            // projectile
            if (projT >= 0) {
                projT += dt * 1.15f * (projFrom == 0 ? 1 : -1);
                F target = projFrom == 0 ? b : a;
                if (Math.abs(projT - target.t) < 0.045f && target.jumpY < 0.35f) {
                    applyHit(target, projFrom == 0 ? a : b, projDmg, true);
                    projT = -1;
                } else if (projT < 0.02f || projT > 0.98f) projT = -1;
            }
        }

        void stepFighter(F f, float dt) {
            f.stateT += dt;
            if (f.jumpV != 0 || f.jumpY > 0) {
                f.jumpY += f.jumpV * dt;
                f.jumpV -= 3.4f * dt;
                if (f.jumpY <= 0) { f.jumpY = 0; f.jumpV = 0; }
            }
            float dur = f.state == 1 ? 0.32f : f.state == 2 ? 0.45f : f.state == 4 ? 0.35f
                      : f.state == 6 ? 0.55f : 0f;
            if (dur > 0 && f.stateT > dur && f.state != 5) { f.state = 0; f.stateT = 0; }
            f.meter = clamp(f.meter + dt * 2.2f, 0, 100);
        }

        boolean busy(F f) { return f.state == 1 || f.state == 2 || f.state == 4 || f.state == 5 || f.state == 6; }

        void controlPlayer(float dt) {
            if (busy(a)) return;
            a.blocking = held[3] && a.jumpY == 0;
            if (a.blocking) { a.state = 3; return; }
            if (a.state == 3) a.state = 0;
            float sp = 0.30f * a.def.speed;
            if (held[0]) a.t = clampSlabT(a.t - sp * dt);
            if (held[1]) a.t = clampSlabT(a.t + sp * dt);
            if (held[2] && a.jumpY == 0) { a.jumpV = 1.55f; held[2] = false; }
            if (held[4]) { attack(a, b, 1); held[4] = false; }
            else if (held[5]) { attack(a, b, 2); held[5] = false; }
            else if (held[6]) { special(a, 0); held[6] = false; }
        }

        void controlCpu(float dt) {
            if (busy(b)) return;
            b.aiT -= dt;
            float dist = Math.abs(b.t - a.t);
            if (b.aiT <= 0) {
                b.aiT = 0.25f + rnd.nextFloat() * 0.45f;
                int r = rnd.nextInt(100);
                if (dist > 0.30f) b.aiMove = r < 72 ? 1 : (r < 84 && b.meter >= 50 ? 5 : 0);
                else if (dist > 0.13f) b.aiMove = r < 62 ? 1 : r < 74 ? 2 : r < 84 ? 3 : 0;
                else b.aiMove = r < 38 ? 2 : r < 62 ? 3 : r < 78 ? 4 : r < 88 ? 6 : 0;
                // react to player attacks
                if ((a.state == 1 || a.state == 2) && dist < 0.2f && rnd.nextInt(100) < 45) b.aiMove = 4;
                if (projT >= 0 && projFrom == 0 && rnd.nextInt(100) < 55) b.aiMove = rnd.nextBoolean() ? 4 : 6;
            }
            b.blocking = b.aiMove == 4 && b.jumpY == 0;
            if (b.blocking) { b.state = 3; return; }
            if (b.state == 3) b.state = 0;
            float sp = 0.30f * b.def.speed;
            int toward = a.t > b.t ? 1 : -1;
            switch (b.aiMove) {
                case 1: b.t = clampSlabT(b.t + toward * sp * dt); break;
                case 2: attack(b, a, 1); b.aiMove = 0; break;
                case 3: attack(b, a, 2); b.aiMove = 0; break;
                case 5: special(b, 1); b.aiMove = 0; break;
                case 6: if (b.jumpY == 0) b.jumpV = 1.55f; b.aiMove = 0; break;
                default: break;
            }
        }

        void attack(F atk, F def, int kind) {
            atk.state = kind; atk.stateT = 0;
            float range = kind == 1 ? 0.145f : 0.165f;
            float dist = Math.abs(atk.t - def.t);
            boolean heightOk = Math.abs(atk.jumpY - def.jumpY) < 0.45f;
            if (dist <= range && heightOk) {
                float dmg = (kind == 1 ? 6f : 9f) * atk.def.power;
                applyHit(def, atk, dmg, false);
            }
        }

        void special(F atk, int who) {
            if (atk.meter < 50 || projT >= 0) return;
            atk.meter -= 50;
            atk.state = 6; atk.stateT = 0;
            projT = atk.t + atk.facing * 0.06f;
            projFrom = who;
            projDmg = 13f * atk.def.power;
        }

        void applyHit(F def, F atk, float dmg, boolean projectile) {
            if (def.state == 5) return;
            boolean blocked = def.blocking && def.jumpY == 0;
            float dealt = blocked ? dmg * 0.12f : dmg;
            def.hp -= dealt;
            atk.meter = clamp(atk.meter + dealt * 0.9f, 0, 100);
            def.meter = clamp(def.meter + dealt * 0.6f, 0, 100);
            if (!blocked) {
                def.state = 4; def.stateT = 0;
                def.t = clampSlabT(def.t + atk.facing * (projectile ? 0.05f : 0.028f));
            }
            if (def.hp <= 0) {
                def.hp = 0; def.state = 5; def.stateT = 0;
                endRound(def == a ? 1 : 0, "K.O.!");
            }
        }

        void startMatch() {
            winsA = 0; winsB = 0; round = 1;
            a.def = ROSTER[p1Pick]; b.def = ROSTER[cpuPick];
            startRound();
            screen = SCR_FIGHT;
        }
        void startRound() {
            a.t = 0.30f; b.t = 0.70f;
            a.hp = a.def.hp; b.hp = b.def.hp;
            a.meter = 25; b.meter = 25;
            a.state = 0; b.state = 0; a.jumpY = 0; b.jumpY = 0; a.jumpV = 0; b.jumpV = 0;
            timer = 99f; projT = -1; phase = 0;
            banner = "ROUND " + round; bannerT = 1.15f;
        }
        void endRound(int winner, String text) {
            if (winner == 0) winsA++; else if (winner == 1) winsB++;
            banner = text; bannerT = 1.8f;
            if (winsA >= 2 || winsB >= 2) {
                phase = 3;
                banner = (winsA >= 2 ? a.def.name : b.def.name) + " WINS!";
                bannerT = 2.6f;
            } else {
                phase = 2; round++;
            }
        }

        // ---------- drawing ----------
        @Override protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            if (!cameraLive) { // backdrop when camera denied/unavailable
                p.setShader(new LinearGradient(0, 0, 0, h, 0xFF141A2E, 0xFF05070F, Shader.TileMode.CLAMP));
                p.setStyle(Paint.Style.FILL);
                cv.drawRect(0, 0, w, h, p);
                p.setShader(null);
            }
            if (screen == SCR_SELECT) drawSelect(cv, w, h);
            else if (screen == SCR_PLACE) drawPlace(cv, w, h);
            else drawFight(cv, w, h);
        }

        void text(Canvas cv, String s, float x, float y, float size, int color, Paint.Align al, boolean bold) {
            p.setStyle(Paint.Style.FILL); p.setColor(color); p.setTextSize(size);
            p.setTextAlign(al); p.setFakeBoldText(bold);
            p.setShadowLayer(size * 0.08f, 0, size * 0.04f, 0xAA000000);
            cv.drawText(s, x, y, p);
            p.setShadowLayer(0, 0, 0, 0);
        }

        RectF btnRect(int i, int w, int h) { // fight buttons: 0 L 1 R | 2 J 3 B 4 P 5 K 6 S
            float r = Math.min(w, h) * 0.075f;
            float y = h - r - h * 0.035f;
            float x;
            if (i == 0) x = r + w * 0.03f;
            else if (i == 1) x = r * 3.3f + w * 0.03f;
            else x = w - r - w * 0.03f - (6 - i) * r * 2.25f;
            return new RectF(x - r, y - r, x + r, y + r);
        }
        final String[] BTN = {"◀", "▶", "JMP", "BLK", "PUN", "KCK", "SPC"};

        RectF cardRect(int i, int w, int h) {
            int cols = w > h ? 3 : 2;
            int rows = (6 + cols - 1) / cols;
            float top = h * 0.20f, areaH = h * 0.58f;
            float cw = w * 0.92f / cols, ch = areaH / rows;
            int cx = i % cols, cy = i / cols;
            float x = w * 0.04f + cx * cw, y = top + cy * ch;
            return new RectF(x + 6, y + 6, x + cw - 6, y + ch - 6);
        }
        RectF mainBtnRect(int w, int h) {
            return new RectF(w * 0.24f, h * 0.845f, w * 0.76f, h * 0.945f);
        }
        RectF backBtnRect(int w, int h) {
            // Wide enough for the label at narrow/folded widths; placement
            // title is centred in the space right of this button (no overlap).
            float bw = Math.max(w * 0.17f, h * 0.11f);
            return new RectF(w * 0.03f, h * 0.03f, w * 0.03f + bw, h * 0.09f);
        }
        RectF glbBtnRect(int w, int h) {
            return new RectF(w * 0.24f, h * 0.775f, w * 0.76f, h * 0.835f);
        }

        void drawSelect(Canvas cv, int w, int h) {
            p.setStyle(Paint.Style.FILL); p.setColor(0xB005070F);
            cv.drawRect(0, 0, w, h, p);
            text(cv, "FISTS OF RAGE v1.5.0", w / 2f, h * 0.075f, h * 0.045f, 0xFFFFFFFF, Paint.Align.CENTER, true);
            text(cv, pickStage == 0 ? "Choose YOUR fighter" : "Choose the CPU fighter",
                 w / 2f, h * 0.135f, h * 0.032f, 0xFF2EE6A8, Paint.Align.CENTER, true);
            text(cv, ROSTER[p1Pick].name + "  vs  " + ROSTER[cpuPick].name,
                 w / 2f, h * 0.175f, h * 0.026f, 0xFFB8C4DE, Paint.Align.CENTER, false);
            for (int i = 0; i < 6; i++) {
                RectF r = cardRect(i, w, h);
                boolean sel = (pickStage == 0 && i == p1Pick) || (pickStage == 1 && i == cpuPick);
                p.setStyle(Paint.Style.FILL);
                p.setColor(sel ? 0xE61E3A5F : 0xCC121A30);
                cv.drawRoundRect(r, 18, 18, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sel ? 5 : 2);
                p.setColor(sel ? 0xFF2EE6A8 : 0xFF3A4A73);
                cv.drawRoundRect(r, 18, 18, p);
                float fh = r.height() * 0.62f;
                GlbModel cardModel = modelFor(i, i == p1Pick);
                if (cardModel != null) {
                    drawModel(cv, cardModel, r.centerX(), r.bottom - r.height() * 0.30f,
                              fh, 1, 0, 0, 0f);
                } else {
                    drawFigure(cv, ROSTER[i], r.centerX(), r.bottom - r.height() * 0.30f, fh, 1, 0, 0, 0f, false);
                }
                text(cv, ROSTER[i].name, r.centerX(), r.bottom - r.height() * 0.16f,
                     r.height() * 0.13f, 0xFFFFFFFF, Paint.Align.CENTER, true);
                text(cv, ROSTER[i].style + "  HP " + ROSTER[i].hp, r.centerX(), r.bottom - r.height() * 0.045f,
                     r.height() * 0.095f, 0xFF9FB2D8, Paint.Align.CENTER, false);
            }
            RectF g = glbBtnRect(w, h);
            p.setStyle(Paint.Style.FILL); p.setColor(0xCC1A2440);
            cv.drawRoundRect(g, 16, 16, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(0xFF4CC9F0);
            cv.drawRoundRect(g, 16, 16, p);
            text(cv, importedModel != null ? "GLB loaded ✓ — tap to replace model"
                 : "Import my Meshy/Krypto GLB", g.centerX(), g.centerY() + h * 0.011f,
                 h * 0.024f, 0xFFBFE9FF, Paint.Align.CENTER, false);
            if (importedGlbLabel != null) {
                float ls = h * 0.019f;
                p.setTextSize(ls);
                float tw = p.measureText(importedGlbLabel);
                if (tw > w * 0.94f) ls = ls * (w * 0.94f) / tw;
                text(cv, importedGlbLabel, w / 2f, h * 0.765f, ls, 0xFFFFD166, Paint.Align.CENTER, false);
            }
            RectF m = mainBtnRect(w, h);
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF0E7C7B);
            cv.drawRoundRect(m, 20, 20, p);
            text(cv, pickStage == 0 ? "NEXT: CPU FIGHTER" : "SELECT FIGHT AREA →",
                 m.centerX(), m.centerY() + h * 0.016f, h * 0.034f, 0xFFFFFFFF, Paint.Align.CENTER, true);
        }

        void drawSlab(Canvas cv, PointF[] s, boolean placing) {
            // solid slab body (thickness)
            float th = 14f;
            Path side = new Path();
            side.moveTo(s[3].x, s[3].y); side.lineTo(s[2].x, s[2].y);
            side.lineTo(s[2].x, s[2].y + th); side.lineTo(s[3].x, s[3].y + th); side.close();
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF0B2E4F);
            cv.drawPath(side, p);
            Path top = new Path();
            top.moveTo(s[0].x, s[0].y); top.lineTo(s[1].x, s[1].y);
            top.lineTo(s[2].x, s[2].y); top.lineTo(s[3].x, s[3].y); top.close();
            p.setShader(new LinearGradient(0, s[0].y, 0, s[3].y, 0xE61B3A5C, 0xE60E2238, Shader.TileMode.CLAMP));
            cv.drawPath(top, p);
            p.setShader(null);
            // grid
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.5f); p.setColor(0x5538B6FF);
            for (int i = 1; i < 6; i++) {
                PointF p1 = slabPoint(s, i / 6f, 0), p2 = slabPoint(s, i / 6f, 1);
                cv.drawLine(p1.x, p1.y, p2.x, p2.y, p);
            }
            for (int i = 1; i < 3; i++) {
                PointF p1 = slabPoint(s, 0, i / 3f), p2 = slabPoint(s, 1, i / 3f);
                cv.drawLine(p1.x, p1.y, p2.x, p2.y, p);
            }
            // glowing edge
            p.setStrokeWidth(placing ? 4 : 5);
            p.setColor(placing ? 0xFFFFD166 : 0xFF2EE6A8);
            cv.drawPath(top, p);
            // corner markers
            for (int i = 0; i < 4; i++) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(corners[i] != null ? 0xFF2EE6A8 : 0x88FFD166);
                cv.drawCircle(s[i].x, s[i].y, placing ? 16 : 9, p);
                if (placing) text(cv, String.valueOf("ABCD".charAt(i)), s[i].x, s[i].y + 7, 22,
                                  0xFF06121F, Paint.Align.CENTER, true);
            }
        }

        void drawPlace(Canvas cv, int w, int h) {
            p.setStyle(Paint.Style.FILL); p.setColor(0x4005070F);
            cv.drawRect(0, 0, w, h, p);
            PointF[] s = slabPx(w, h);
            drawSlab(cv, s, true);
            RectF back = backBtnRect(w, h);
            // Title centred right of BACK and sized to width: no overlap
            // at 720px or folded cover-screen widths (v1.2 UI bug).
            float titleCx = (back.right + w) / 2f;
            float titleSize = Math.min(h * 0.04f, w * 0.052f);
            text(cv, "SELECT THE FIGHT AREA", titleCx, h * 0.07f, titleSize, 0xFFFFFFFF, Paint.Align.CENTER, true);
            float msgSize = Math.min(h * 0.022f, w * 0.034f);
            if (cameraLive) {
                text(cv, "Tap 4 corners on your table:", w / 2f, h * 0.112f, msgSize, 0xFFE8F2FF, Paint.Align.CENTER, false);
                text(cv, "A back-left · B back-right · C front-right · D front-left",
                     w / 2f, h * 0.142f, msgSize, 0xFFE8F2FF, Paint.Align.CENTER, false);
            } else {
                text(cv, cameraDenied ? "Camera unavailable — place the arena on screen instead"
                                      : "Starting camera…",
                     w / 2f, h * 0.127f, msgSize, 0xFFE8F2FF, Paint.Align.CENTER, false);
            }
            text(cv, "Corners set: " + cornersSet + " / 4   (or just lock the default arena)",
                 w / 2f, h * 0.175f, msgSize, 0xFF2EE6A8, Paint.Align.CENTER, false);
            RectF m = mainBtnRect(w, h);
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF0E7C7B);
            cv.drawRoundRect(m, 20, 20, p);
            text(cv, "🔒 LOCK ARENA & FIGHT", m.centerX(), m.centerY() + h * 0.016f,
                 h * 0.034f, 0xFFFFFFFF, Paint.Align.CENTER, true);
            p.setStyle(Paint.Style.FILL); p.setColor(0xCC121A30); cv.drawRoundRect(back, 14, 14, p);
            text(cv, "← BACK", back.centerX(), back.centerY() + h * 0.011f,
                 Math.min(h * 0.024f, back.width() * 0.22f),
                 0xFFFFFFFF, Paint.Align.CENTER, true);
        }

        void drawFight(Canvas cv, int w, int h) {
            p.setStyle(Paint.Style.FILL); p.setColor(0x3005070F);
            cv.drawRect(0, 0, w, h, p);
            PointF[] s = slabPx(w, h);
            drawSlab(cv, s, false);
            float fs = fighterScale(s, h);
            float depth = 0.42f;
            // shadows
            for (F f : new F[]{a, b}) {
                PointF gp = slabPoint(s, f.t, depth);
                p.setStyle(Paint.Style.FILL); p.setColor(0x66000000);
                float sw = fs * 0.30f * (1f - f.jumpY * 0.35f);
                cv.drawOval(new RectF(gp.x - sw, gp.y - fs * 0.045f, gp.x + sw, gp.y + fs * 0.045f), p);
            }
            // projectile
            if (projT >= 0) {
                PointF pp = slabPoint(s, projT, depth);
                float r = fs * 0.11f;
                p.setStyle(Paint.Style.FILL);
                p.setColor(projFrom == 0 ? a.def.accent : b.def.accent);
                cv.drawCircle(pp.x, pp.y - fs * 0.55f, r, p);
                p.setColor(0xFFFFFFFF);
                cv.drawCircle(pp.x, pp.y - fs * 0.55f, r * 0.45f, p);
            }
            drawFighter(cv, a, s, depth, fs);
            drawFighter(cv, b, s, depth, fs);
            drawHud(cv, w, h);
            // buttons
            for (int i = 0; i < 7; i++) {
                RectF r = btnRect(i, w, h);
                p.setStyle(Paint.Style.FILL);
                p.setColor(held[i] ? 0xCC2EE6A8 : 0x99121A30);
                cv.drawOval(r, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f); p.setColor(0xCC8FB8FF);
                cv.drawOval(r, p);
                text(cv, BTN[i], r.centerX(), r.centerY() + r.height() * 0.11f,
                     r.height() * 0.30f, 0xFFFFFFFF, Paint.Align.CENTER, true);
            }
            if (bannerT > 0 && banner.length() > 0) {
                float sc = 1f + Math.max(0f, bannerT - 0.9f) * 0.25f;
                text(cv, banner, w / 2f, h * 0.42f, h * 0.085f * sc, 0xFFFFD166, Paint.Align.CENTER, true);
            }
            RectF quit = new RectF(w * 0.03f, h * 0.115f, w * 0.13f, h * 0.165f);
            p.setStyle(Paint.Style.FILL); p.setColor(0x99121A30);
            cv.drawRoundRect(quit, 12, 12, p);
            text(cv, "EXIT", quit.centerX(), quit.centerY() + h * 0.010f, h * 0.022f,
                 0xFFFFFFFF, Paint.Align.CENTER, true);
        }

        void drawHud(Canvas cv, int w, int h) {
            float barY = h * 0.035f, barH = h * 0.032f, barW = w * 0.38f;
            // P1 bar (left, drains right-to-left visually from center)
            drawBar(cv, w * 0.04f, barY, barW, barH, a.hp / a.def.hp, false);
            drawBar(cv, w * 0.96f - barW, barY, barW, barH, b.hp / b.def.hp, true);
            text(cv, a.def.name, w * 0.04f, barY + barH + h * 0.032f, h * 0.026f,
                 0xFFFFFFFF, Paint.Align.LEFT, true);
            if (importedModel != null) {
                String gn = importedModel.name;
                if (gn.length() > 26) gn = gn.substring(0, 25) + "…";
                text(cv, "GLB: " + gn, w * 0.04f, barY + barH + h * 0.112f, h * 0.018f,
                     0xFF8FE3FF, Paint.Align.LEFT, false);
            }
            text(cv, b.def.name + " (CPU)", w * 0.96f, barY + barH + h * 0.032f, h * 0.026f,
                 0xFFFFFFFF, Paint.Align.RIGHT, true);
            // meter
            drawMeter(cv, w * 0.04f, barY + barH + h * 0.045f, barW * 0.7f, h * 0.014f, a.meter / 100f, false);
            drawMeter(cv, w * 0.96f - barW * 0.7f, barY + barH + h * 0.045f, barW * 0.7f, h * 0.014f, b.meter / 100f, true);
            // timer + rounds
            text(cv, String.valueOf((int) Math.ceil(timer)), w / 2f, barY + barH * 1.15f,
                 h * 0.052f, timer < 10 ? 0xFFFF5D5D : 0xFFFFFFFF, Paint.Align.CENTER, true);
            text(cv, dots(winsA, true), w * 0.04f,
                 barY + barH + h * 0.085f, h * 0.024f, 0xFFFFD166, Paint.Align.LEFT, false);
            text(cv, dots(winsB, false), w * 0.96f,
                 barY + barH + h * 0.085f, h * 0.024f, 0xFFFFD166, Paint.Align.RIGHT, false);
        }
        String dots(int wins, boolean left) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 2; i++) sb.append(i < wins ? "\u25CF" : "\u25CB");
            return left ? sb.toString() : sb.reverse().toString();
        }
        void drawBar(Canvas cv, float x, float y, float bw, float bh, float frac, boolean flip) {
            frac = clamp(frac, 0, 1);
            p.setStyle(Paint.Style.FILL); p.setColor(0xCC3A0D12);
            cv.drawRoundRect(new RectF(x, y, x + bw, y + bh), 8, 8, p);
            float fw = bw * frac;
            p.setColor(frac > 0.35f ? 0xFF2EE6A8 : 0xFFFF5D5D);
            RectF fr = flip ? new RectF(x + bw - fw, y, x + bw, y + bh)
                            : new RectF(x, y, x + fw, y + bh);
            cv.drawRoundRect(fr, 8, 8, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f); p.setColor(0xFFFFFFFF);
            cv.drawRoundRect(new RectF(x, y, x + bw, y + bh), 8, 8, p);
        }
        void drawMeter(Canvas cv, float x, float y, float bw, float bh, float frac, boolean flip) {
            p.setStyle(Paint.Style.FILL); p.setColor(0xAA101A30);
            cv.drawRect(x, y, x + bw, y + bh, p);
            p.setColor(frac >= 0.5f ? 0xFF4CC9F0 : 0xFF2A6FA8);
            float fw = bw * clamp(frac, 0, 1);
            cv.drawRect(flip ? x + bw - fw : x, y, flip ? x + bw : x + fw, y + bh, p);
        }

        void drawFighter(Canvas cv, F f, PointF[] s, float depth, float fs) {
            PointF gp = slabPoint(s, f.t, depth);
            float gy = gp.y - f.jumpY * fs * 0.55f;
            float anim = (System.nanoTime() / 1e9f);
            GlbModel fm = modelFor(f == a ? p1Pick : cpuPick, f == a);
            if (fm != null) {
                drawModel(cv, fm, gp.x, gy, fs, f.facing, f.state, f.stateT, anim);
            } else {
                drawFigure(cv, f.def, gp.x, gy, fs, f.facing, f.state, f.stateT, anim, f.blocking);
            }
        }

        // Flat-shaded GLB renderer: yaw to a 3/4 profile facing the opponent,
        // painter's-algorithm triangles, fixed light. The model moves/bobs/
        // lunges/falls as one rigid body — no skeletal animation (see notes).
        float[] mRx, mRy, mRz, mSx, mSy, triDepth;
        Integer[] triOrder;
        final Path triPath = new Path();

        void drawModel(Canvas cv, GlbModel m, float cx, float gy, float fh,
                       int facing, int state, float stateT, float anim) {
            int nv = m.pos.length / 3;
            int nt = m.triangleCount();
            if (mRx == null || mRx.length < nv) {
                mRx = new float[nv]; mRy = new float[nv]; mRz = new float[nv];
                mSx = new float[nv]; mSy = new float[nv];
            }
            if (triOrder == null || triOrder.length != nt) {
                triOrder = new Integer[nt];
                triDepth = new float[nt];
                for (int i = 0; i < nt; i++) triOrder[i] = i;
            }
            float bob = state == 0 ? (float) Math.sin(anim * 6f) * 0.012f : 0f;
            float lunge = 0f, lean = 0f, crouch = 1f;
            if (state == 1) { float k = Math.min(1f, stateT / 0.10f); lunge = 0.10f * k; lean = 0.14f * k; }
            else if (state == 2) { float k = Math.min(1f, stateT / 0.15f); lunge = 0.13f * k; lean = -0.10f * k; }
            else if (state == 3) { crouch = 0.93f; lean = 0.05f; }
            else if (state == 4) { lean = -0.18f; lunge = -0.04f; }
            else if (state == 6) { lean = 0.10f; lunge = 0.05f; }
            float ko = state == 5 ? Math.min(1f, stateT / 0.4f) : 0f;
            float theta = facing * (ko > 0 ? ko * 1.35f : -lean); // screen-plane rotation
            float cosT = (float) Math.cos(theta), sinT = (float) Math.sin(theta);
            double yaw = Math.toRadians(55.0) * facing;
            float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw);
            for (int i = 0; i < nv; i++) {
                float x = m.pos[i * 3], y = m.pos[i * 3 + 1] * crouch, z = m.pos[i * 3 + 2];
                float rx = x * cosY + z * sinY;
                float rz = -x * sinY + z * cosY;
                mRx[i] = rx; mRy[i] = y; mRz[i] = rz;
                float sx = rx * cosT - y * sinT + facing * lunge;
                float sy = rx * sinT + y * cosT + bob;
                mSx[i] = cx + sx * fh;
                mSy[i] = gy - sy * fh;
            }
            for (int t = 0; t < nt; t++) {
                triDepth[t] = (mRz[m.idx[t * 3]] + mRz[m.idx[t * 3 + 1]] + mRz[m.idx[t * 3 + 2]]) / 3f;
            }
            final float[] depthRef = triDepth;
            Arrays.sort(triOrder, new Comparator<Integer>() {
                public int compare(Integer A, Integer B) {
                    return Float.compare(depthRef[A], depthRef[B]); // far first
                }
            });
            // v1.5.0 two-light rig: warm key + cool fill + rim, so models
            // read sculpted instead of flat (Canvas path, no GLES yet)
            final float lx = 0.30f, ly = 0.64f, lz = 0.73f;   // key
            final float fx = -0.55f, fy = 0.25f, fz = 0.45f;  // fill
            // contact shadow ellipse under the fighter
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x55000000);
            float shW = fh * 0.34f, shH = fh * 0.055f;
            cv.drawOval(cx - shW, gy - shH, cx + shW, gy + shH, p);
            boolean flash = state == 4 && stateT < 0.22f;
            p.setStyle(Paint.Style.FILL);
            p.setStrokeCap(Paint.Cap.BUTT);
            for (int oi = 0; oi < nt; oi++) {
                int t = triOrder[oi];
                int i0 = m.idx[t * 3], i1 = m.idx[t * 3 + 1], i2 = m.idx[t * 3 + 2];
                float ax = mRx[i1] - mRx[i0], ay = mRy[i1] - mRy[i0], az = mRz[i1] - mRz[i0];
                float bx = mRx[i2] - mRx[i0], by = mRy[i2] - mRy[i0], bz = mRz[i2] - mRz[i0];
                float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
                if (nz <= 0f) continue; // backface cull: ~half the tris, keeps Canvas renderer responsive
                float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                float inv = nl > 1e-9f ? 1f / nl : 0f;
                float dot = (nx * lx + ny * ly + nz * lz) * inv;
                float fill = Math.max(0f, (nx * fx + ny * fy + nz * fz) * inv);
                float rim = Math.max(0f, 1f - Math.abs(nz * inv)); // silhouette edge glow
                rim = rim * rim * 0.22f;
                float shade = 0.34f + 0.62f * Math.max(0f, dot) + 0.20f * fill;
                int base = m.triColor[t];
                int r = Math.min(255, (int) (((base >> 16) & 0xFF) * shade + 70f * rim));
                int g = Math.min(255, (int) (((base >> 8) & 0xFF) * shade + 95f * rim));
                int b = Math.min(255, (int) ((base & 0xFF) * shade + 130f * rim));
                if (flash) { r += (255 - r) * 3 / 5; g += (255 - g) * 3 / 5; b += (255 - b) * 3 / 5; }
                p.setColor(0xFF000000 | (r << 16) | (g << 8) | b);
                triPath.reset();
                triPath.moveTo(mSx[i0], mSy[i0]);
                triPath.lineTo(mSx[i1], mSy[i1]);
                triPath.lineTo(mSx[i2], mSy[i2]);
                triPath.close();
                cv.drawPath(triPath, p);
            }
            if (state == 6) { // special charge glow, same cue as placeholder
                p.setColor(0xAA4CC9F0);
                float pulse = (0.7f + 0.3f * (float) Math.sin(anim * 30f)) * fh * 0.10f;
                cv.drawCircle(cx + facing * fh * 0.32f, gy - fh * 0.62f, pulse, p);
            }
        }

        // Stylized articulated 2.5D figure. gy = ground line, fh = figure height px.
        void drawFigure(Canvas cv, FighterDef d, float cx, float gy, float fh,
                        int facing, int state, float stateT, float anim, boolean blocking) {
            float u = fh / 100f;
            float bounce = state == 0 ? (float) Math.sin(anim * 6f + cx * 0.01f) * 2.2f * u : 0;
            float lean = 0;
            if (state == 1) lean = 10f * u * facing * Math.min(1f, stateT / 0.12f);
            if (state == 2) lean = -6f * u * facing;
            if (state == 4) lean = -12f * u * facing;
            if (state == 6) lean = 8f * u * facing;
            float hipY = gy - 46f * u + bounce;
            float shY = gy - 78f * u + bounce;
            float hipX = cx, shX = cx + lean;
            if (state == 5) { // KO: fallen
                float k = Math.min(1f, stateT / 0.4f);
                hipY = gy - 46f * u * (1 - k) - 8f * u * k;
                shY = gy - 78f * u * (1 - k) - 10f * u * k;
                shX = cx - facing * 55f * u * k;
                hipX = cx - facing * 8f * u * k;
            }
            // legs
            float[] footF = {cx + facing * 16f * u, gy};
            float[] footB = {cx - facing * 18f * u, gy};
            if (state == 2) { // kick: front leg extended
                float k = Math.min(1f, stateT / 0.15f);
                footF = new float[]{cx + facing * (16f + 34f * k) * u, gy - 42f * u * k};
            }
            if (state == 5) { footF = new float[]{cx + facing * 30f * u, gy - 4f * u};
                              footB = new float[]{cx + facing * 12f * u, gy - 2f * u}; }
            limb(cv, hipX, hipY, footB[0], footB[1], 11f * u, d.pants);
            limb(cv, hipX, hipY, footF[0], footF[1], 11f * u, d.pants);
            // shoes
            p.setStyle(Paint.Style.FILL); p.setColor(d.accent);
            cv.drawCircle(footF[0], footF[1] - 3f * u, 6f * u, p);
            cv.drawCircle(footB[0], footB[1] - 3f * u, 6f * u, p);
            // torso
            p.setStrokeCap(Paint.Cap.ROUND);
            limb(cv, hipX, hipY, shX, shY, 21f * u, d.top);
            // belt
            limb(cv, hipX - 9f * u, hipY - 2f * u, hipX + 9f * u, hipY - 2f * u, 6f * u, d.accent);
            // arms
            float[] handF, handB;
            float guardY = shY + 12f * u;
            if (state == 1) { // punch
                float k = Math.min(1f, stateT / 0.10f);
                handF = new float[]{shX + facing * (14f + 30f * k) * u, shY + 6f * u};
                handB = new float[]{shX - facing * 4f * u, guardY};
            } else if (state == 6) { // special charge: both hands forward
                handF = new float[]{shX + facing * 26f * u, shY + 14f * u};
                handB = new float[]{shX + facing * 20f * u, shY + 22f * u};
                p.setStyle(Paint.Style.FILL); p.setColor(d.accent);
                float pulse = (0.7f + 0.3f * (float) Math.sin(anim * 30f)) * 10f * u;
                cv.drawCircle(shX + facing * 32f * u, shY + 17f * u, pulse, p);
            } else if (blocking || state == 3) {
                handF = new float[]{shX + facing * 13f * u, shY + 4f * u};
                handB = new float[]{shX + facing * 13f * u, shY + 20f * u};
            } else if (state == 4) {
                handF = new float[]{shX + facing * 6f * u, shY + 26f * u};
                handB = new float[]{shX - facing * 14f * u, shY + 18f * u};
            } else if (state == 5) {
                handF = new float[]{shX + facing * 10f * u, gy - 6f * u};
                handB = new float[]{shX - facing * 16f * u, gy - 4f * u};
            } else {
                float sway = (float) Math.sin(anim * 6f + cx * 0.01f) * 3f * u;
                handF = new float[]{shX + facing * 15f * u, guardY + sway};
                handB = new float[]{shX + facing * 7f * u, guardY + 10f * u - sway};
            }
            limb(cv, shX, shY + 4f * u, handB[0], handB[1], 9f * u, d.skin);
            limb(cv, shX, shY + 4f * u, handF[0], handF[1], 9f * u, d.skin);
            p.setStyle(Paint.Style.FILL); p.setColor(d.accent); // gloves
            cv.drawCircle(handF[0], handF[1], 7f * u, p);
            cv.drawCircle(handB[0], handB[1], 7f * u, p);
            // head
            float headX = shX + lean * 0.3f, headY = shY - 13f * u;
            if (state == 5) headY = gy - 12f * u;
            p.setColor(d.skin);
            cv.drawCircle(headX, headY, 11f * u, p);
            p.setColor(d.hair); // hair cap
            cv.drawArc(new RectF(headX - 11f * u, headY - 12f * u, headX + 11f * u, headY + 8f * u),
                       180, 180, true, p);
            // headband
            p.setColor(d.accent);
            cv.drawRect(headX - 11f * u, headY - 6f * u, headX + 11f * u, headY - 2.5f * u, p);
            // eye
            p.setColor(0xFF14141F);
            cv.drawCircle(headX + facing * 5f * u, headY + 2f * u, 1.8f * u, p);
            if (state == 4) { // hit flash
                p.setColor(0x55FFFFFF);
                cv.drawCircle(cx, gy - 50f * u, 42f * u, p);
            }
        }
        void limb(Canvas cv, float x1, float y1, float x2, float y2, float width, int color) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(width);
            p.setStrokeCap(Paint.Cap.ROUND); p.setColor(color);
            cv.drawLine(x1, y1, x2, y2, p);
        }

        // ---------- touch ----------
        final int[] pointerBtn = new int[10];
        { Arrays.fill(pointerBtn, -1); }

        @Override public boolean onTouchEvent(MotionEvent e) {
            int w = getWidth(), h = getHeight();
            int action = e.getActionMasked();
            int idx = e.getActionIndex();
            int pid = e.getPointerId(idx);
            float x = e.getX(idx), y = e.getY(idx);
            if (screen == SCR_FIGHT) {
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                    RectF quit = new RectF(w * 0.03f, h * 0.115f, w * 0.13f, h * 0.165f);
                    if (quit.contains(x, y)) {
                        screen = SCR_SELECT; pickStage = 0;
                        Arrays.fill(held, false);
                        return true;
                    }
                    for (int i = 0; i < 7; i++) {
                        if (btnRect(i, w, h).contains(x, y)) {
                            if (pid < 10) pointerBtn[pid] = i;
                            held[i] = true;
                            break;
                        }
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP
                        || action == MotionEvent.ACTION_CANCEL) {
                    if (action == MotionEvent.ACTION_CANCEL) {
                        Arrays.fill(held, false); Arrays.fill(pointerBtn, -1);
                    } else if (pid < 10 && pointerBtn[pid] >= 0) {
                        held[pointerBtn[pid]] = false;
                        pointerBtn[pid] = -1;
                    }
                }
                return true;
            }
            if (action != MotionEvent.ACTION_DOWN) return true;
            if (screen == SCR_SELECT) {
                if (glbBtnRect(w, h).contains(x, y)) { pickGlb(); return true; }
                if (mainBtnRect(w, h).contains(x, y)) {
                    if (pickStage == 0) pickStage = 1;
                    else { screen = SCR_PLACE; }
                    return true;
                }
                for (int i = 0; i < 6; i++) {
                    if (cardRect(i, w, h).contains(x, y)) {
                        if (pickStage == 0) p1Pick = i; else cpuPick = i;
                        return true;
                    }
                }
            } else if (screen == SCR_PLACE) {
                RectF back = backBtnRect(w, h);
                if (back.contains(x, y)) { screen = SCR_SELECT; pickStage = 1; return true; }
                if (mainBtnRect(w, h).contains(x, y)) {
                    locked = true;
                    resetGyroBase();
                    startMatch();
                    return true;
                }
                // set next corner (cycle A B C D, then restart)
                if (cornersSet >= 4) { Arrays.fill(corners, null); cornersSet = 0; }
                corners[cornersSet] = new PointF(clamp(x / w, 0.02f, 0.98f),
                                                 clamp(y / h, 0.05f, 0.95f));
                cornersSet++;
            }
            return true;
        }
    }
}
