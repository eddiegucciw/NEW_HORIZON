package com.newhorizon.game;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.List;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Draws the {@link CarModel} hypercar on a coastal road at dusk with glossy paint lighting. */
public class GameRenderer implements GLSurfaceView.Renderer {
    private static final String VERTEX =
            "uniform mat4 uMVP; uniform mat4 uModel;\n"
            + "attribute vec3 aPos; attribute vec3 aNormal;\n"
            + "varying vec3 vN; varying vec3 vW;\n"
            + "void main() {\n"
            + "  vW = (uModel * vec4(aPos, 1.0)).xyz;\n"
            + "  vN = mat3(uModel) * aNormal;\n"
            + "  gl_Position = uMVP * vec4(aPos, 1.0);\n"
            + "}\n";
    private static final String FRAGMENT =
            "precision mediump float;\n"
            + "uniform vec3 uColor; uniform vec3 uEye; uniform vec3 uLight;\n"
            + "uniform float uSpec; uniform float uGloss; uniform float uEmissive;\n"
            + "varying vec3 vN; varying vec3 vW;\n"
            + "void main() {\n"
            + "  if (uEmissive > 0.5) { gl_FragColor = vec4(uColor * 1.4, 1.0); return; }\n"
            + "  vec3 n = normalize(vN); vec3 v = normalize(uEye - vW);\n"
            + "  if (dot(n, v) < 0.0) n = -n;\n"
            + "  vec3 l = normalize(uLight); vec3 h = normalize(l + v);\n"
            + "  float diff = max(dot(n, l), 0.0);\n"
            + "  float spec = pow(max(dot(n, h), 0.0), uGloss) * uSpec;\n"
            + "  vec3 r = reflect(-v, n);\n"
            + "  float t = clamp(r.y * 0.5 + 0.5, 0.0, 1.0);\n"
            + "  vec3 sky = mix(vec3(0.08, 0.10, 0.14), vec3(0.45, 0.55, 0.72), t);\n"
            + "  sky += vec3(0.95, 0.48, 0.18) * exp(-abs(r.y) * 9.0) * 0.6;\n"
            + "  float fres = pow(1.0 - max(dot(n, v), 0.0), 4.0) * 0.8 + 0.06;\n"
            + "  vec3 c = uColor * (0.2 + 0.75 * diff) + vec3(1.0, 0.92, 0.85) * spec + sky * fres * uSpec;\n"
            + "  float fog = clamp(length(uEye - vW) / 140.0, 0.0, 1.0);\n"
            + "  c = mix(c, vec3(0.18, 0.2, 0.28), fog * fog);\n"
            + "  gl_FragColor = vec4(c / (1.0 + c) * 1.35, 1.0);\n"
            + "}\n";

    /** Uploaded mesh with its material. */
    private static final class Gpu {
        int vbo, ibo, count;
        float[] color;
        float spec, gloss;
        boolean emissive;
    }

    private final float[] proj = new float[16], view = new float[16], vp = new float[16];
    private final float[] model = new float[16], mvp = new float[16];
    private final List<Gpu> car = new ArrayList<>();
    private final List<Gpu> wheels = new ArrayList<>();
    private Gpu road, lines, kerb;
    private int program, aPos, aNormal, uMVP, uModel, uColor, uEye, uLight, uSpec, uGloss, uEmissive;

    private volatile float[] carColor = {0.12f, 0.66f, 0.85f};
    private volatile float fov = 60f;
    private volatile float yaw = 0.7f, pitch = 0.22f, distance = 8.5f;
    private boolean userControlled;
    private int width = 1, height = 1;

    public void setCarColor(int argb) {
        carColor = new float[] {((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f, (argb & 255) / 255f};
    }

    public void setFov(float degrees) {
        fov = degrees;
    }

    /** Drag to orbit; pinch handled by caller through zoom(). */
    public void orbit(float dYaw, float dPitch) {
        userControlled = true;
        yaw += dYaw;
        pitch = Math.max(0.03f, Math.min(1.2f, pitch + dPitch));
    }

    public void zoom(float factor) {
        distance = Math.max(4.5f, Math.min(18f, distance / factor));
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.18f, 0.2f, 0.28f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        program = link(VERTEX, FRAGMENT);
        aPos = GLES20.glGetAttribLocation(program, "aPos");
        aNormal = GLES20.glGetAttribLocation(program, "aNormal");
        uMVP = GLES20.glGetUniformLocation(program, "uMVP");
        uModel = GLES20.glGetUniformLocation(program, "uModel");
        uColor = GLES20.glGetUniformLocation(program, "uColor");
        uEye = GLES20.glGetUniformLocation(program, "uEye");
        uLight = GLES20.glGetUniformLocation(program, "uLight");
        uSpec = GLES20.glGetUniformLocation(program, "uSpec");
        uGloss = GLES20.glGetUniformLocation(program, "uGloss");
        uEmissive = GLES20.glGetUniformLocation(program, "uEmissive");

        car.clear();
        wheels.clear();
        for (CarModel.Part p : CarModel.build()) {
            Gpu g = upload(p);
            switch (p.material) {
                case CarModel.PAINT: g.color = null; g.spec = 0.9f; g.gloss = 70f; break;
                case CarModel.GLASS: g.color = new float[] {0.02f, 0.03f, 0.05f}; g.spec = 1f; g.gloss = 110f; break;
                case CarModel.TRIM: g.color = new float[] {0.04f, 0.045f, 0.05f}; g.spec = 0.35f; g.gloss = 30f; break;
                case CarModel.TIRE: g.color = new float[] {0.025f, 0.025f, 0.028f}; g.spec = 0.08f; g.gloss = 8f; break;
                case CarModel.RIM: g.color = new float[] {0.11f, 0.12f, 0.14f}; g.spec = 0.8f; g.gloss = 50f; break;
                case CarModel.CYAN_LIGHT: g.color = new float[] {0.3f, 0.9f, 1f}; g.emissive = true; break;
                default: g.color = new float[] {1f, 0.08f, 0.08f}; g.emissive = true; break;
            }
            car.add(g);
        }
        CarModel.Mesh ground = new CarModel.Mesh();
        ground.box(-400, 400, -0.05f, 0f, -6.5f, 6.5f);
        road = upload(ground.part(0));
        road.color = new float[] {0.07f, 0.075f, 0.085f};
        road.spec = 0.25f;
        road.gloss = 20f;
        CarModel.Mesh dash = new CarModel.Mesh();
        for (float x = -400; x < 400; x += 9f) dash.box(x, x + 4.5f, 0f, 0.006f, -0.08f, 0.08f);
        dash.box(-400, 400, 0f, 0.006f, 6.0f, 6.18f);
        dash.box(-400, 400, 0f, 0.006f, -6.18f, -6.0f);
        lines = upload(dash.part(0));
        lines.color = new float[] {0.75f, 0.75f, 0.72f};
        lines.spec = 0.1f;
        lines.gloss = 10f;
        CarModel.Mesh verge = new CarModel.Mesh();
        verge.box(-400, 400, -0.06f, -0.01f, 6.5f, 60f);
        verge.box(-400, 400, -0.06f, -0.01f, -60f, -6.5f);
        kerb = upload(verge.part(0));
        kerb.color = new float[] {0.05f, 0.08f, 0.06f};
        kerb.spec = 0.05f;
        kerb.gloss = 8f;
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        GLES20.glViewport(0, 0, w, h);
        width = w;
        height = Math.max(1, h);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        if (!userControlled) yaw += 0.0035f;
        Matrix.perspectiveM(proj, 0, fov * 0.62f, (float) width / height, 0.1f, 500f);
        float ex = (float) (Math.cos(pitch) * Math.cos(yaw) * distance);
        float ey = (float) (Math.sin(pitch) * distance) + 0.6f;
        float ez = (float) (Math.cos(pitch) * Math.sin(yaw) * distance);
        Matrix.setLookAtM(view, 0, ex, ey, ez, 0f, 0.55f, 0f, 0f, 1f, 0f);
        Matrix.multiplyMM(vp, 0, proj, 0, view, 0);

        GLES20.glUseProgram(program);
        GLES20.glUniform3f(uEye, ex, ey, ez);
        GLES20.glUniform3f(uLight, -0.5f, 0.7f, 0.45f);
        Matrix.setIdentityM(model, 0);
        draw(road, null);
        draw(lines, null);
        draw(kerb, null);
        float[] paint = carColor;
        for (Gpu g : car) draw(g, paint);
    }

    private void draw(Gpu g, float[] paint) {
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0);
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(uModel, 1, false, model, 0);
        float[] c = g.color != null ? g.color : paint;
        GLES20.glUniform3f(uColor, c[0], c[1], c[2]);
        GLES20.glUniform1f(uSpec, g.spec);
        GLES20.glUniform1f(uGloss, g.gloss);
        GLES20.glUniform1f(uEmissive, g.emissive ? 1f : 0f);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, g.vbo);
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aNormal);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 24, 0);
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, 24, 12);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, g.ibo);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, g.count, GLES20.GL_UNSIGNED_SHORT, 0);
    }

    private static Gpu upload(CarModel.Part p) {
        Gpu g = new Gpu();
        int[] ids = new int[2];
        GLES20.glGenBuffers(2, ids, 0);
        g.vbo = ids[0];
        g.ibo = ids[1];
        FloatBuffer fb = ByteBuffer.allocateDirect(p.vertices.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        fb.put(p.vertices).position(0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, g.vbo);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, p.vertices.length * 4, fb, GLES20.GL_STATIC_DRAW);
        ShortBuffer sb = ByteBuffer.allocateDirect(p.indices.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        sb.put(p.indices).position(0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, g.ibo);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, p.indices.length * 2, sb, GLES20.GL_STATIC_DRAW);
        g.count = p.indices.length;
        return g;
    }

    private static int link(String vs, String fs) {
        int program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, compile(GLES20.GL_VERTEX_SHADER, vs));
        GLES20.glAttachShader(program, compile(GLES20.GL_FRAGMENT_SHADER, fs));
        GLES20.glLinkProgram(program);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) throw new RuntimeException("Shader link failed: " + GLES20.glGetProgramInfoLog(program));
        return program;
    }

    private static int compile(int type, String code) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, code);
        GLES20.glCompileShader(shader);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) throw new RuntimeException("Shader compile failed: " + GLES20.glGetShaderInfoLog(shader));
        return shader;
    }
}
