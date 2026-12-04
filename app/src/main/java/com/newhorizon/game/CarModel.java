package com.newhorizon.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Procedural hypercar modelled on the car in the design art: low wedge nose, teardrop glass canopy,
 * high rear haunches, open wheel arches, five-spoke wheels, rear wing, splitter, side intakes and
 * cyan light strips. Units are metres; +X is forward, +Y up, Z across. Pure Java (no Android).
 */
public final class CarModel {
    public static final int PAINT = 0, GLASS = 1, TRIM = 2, TIRE = 3, RIM = 4, CYAN_LIGHT = 5, RED_LIGHT = 6;

    /** One mesh: interleaved position + normal (6 floats per vertex) and triangle indices. */
    public static final class Part {
        public final int material;
        public final float[] vertices;
        public final short[] indices;

        Part(int material, float[] vertices, short[] indices) {
            this.material = material;
            this.vertices = vertices;
            this.indices = indices;
        }
    }

    // Body sections: x, half width, bottom y, top y (rear to front).
    private static final float[][] BODY = {
            {-2.30f, 0.82f, 0.30f, 0.84f}, {-2.24f, 0.93f, 0.22f, 0.93f}, {-1.95f, 0.99f, 0.19f, 0.97f},
            {-1.45f, 1.01f, 0.19f, 0.95f}, {-0.95f, 0.98f, 0.19f, 0.87f}, {-0.30f, 0.95f, 0.19f, 0.80f},
            {0.40f, 0.96f, 0.19f, 0.76f}, {1.00f, 0.98f, 0.19f, 0.73f}, {1.45f, 0.98f, 0.19f, 0.70f},
            {1.90f, 0.93f, 0.17f, 0.57f}, {2.18f, 0.82f, 0.16f, 0.46f}, {2.32f, 0.58f, 0.19f, 0.38f},
    };
    // Canopy sections: x, half width, height above the body top.
    private static final float[][] CANOPY = {
            {-1.45f, 0.30f, 0.00f}, {-1.15f, 0.48f, 0.14f}, {-0.80f, 0.58f, 0.31f}, {-0.40f, 0.64f, 0.42f},
            {0.00f, 0.66f, 0.45f}, {0.40f, 0.65f, 0.38f}, {0.80f, 0.60f, 0.20f}, {1.12f, 0.45f, 0.00f},
    };
    public static final float WHEEL_X = 1.45f, WHEEL_Z = 0.86f, WHEEL_R = 0.36f, WHEEL_W = 0.32f;
    private static final float ARCH_R = 0.45f, ARCH_INSET = 0.66f;

    private CarModel() {}

    public static List<Part> build() {
        List<Part> parts = new ArrayList<>();
        parts.add(body());
        parts.add(canopy(GLASS, CANOPY[0][0], CANOPY[CANOPY.length - 1][0], 1f, 0f));
        parts.add(canopy(PAINT, -0.95f, 0.30f, 0.62f, 0.012f));
        Mesh trim = new Mesh(), cyan = new Mesh(), red = new Mesh(), tire = new Mesh(), rim = new Mesh();
        // Front splitter, rear diffuser, side intakes, wing.
        trim.box(2.00f, 2.36f, 0.12f, 0.16f, -0.78f, 0.78f);
        trim.box(-2.33f, -2.08f, 0.15f, 0.25f, -0.70f, 0.70f);
        for (int s = -1; s <= 1; s += 2) {
            trim.box(-0.95f, -0.45f, 0.38f, 0.58f, s * 0.93f - 0.05f, s * 0.93f + 0.05f);
            trim.box(-2.12f, -2.02f, 0.90f, 1.20f, s * 0.45f - 0.03f, s * 0.45f + 0.03f); // wing struts
            trim.box(0.58f, 0.76f, 0.80f, 0.88f, s * 0.80f - 0.09f, s * 0.80f + 0.09f);   // mirrors
            trim.box(0.64f, 0.70f, 0.70f, 0.82f, s * 0.70f - 0.02f, s * 0.70f + 0.02f);   // mirror stalks
            // Headlights, side light strips, tail lights.
            cyan.box(1.86f, 2.08f, 0.53f, 0.57f, s * 0.62f - 0.16f, s * 0.62f + 0.16f);
            cyan.box(-1.05f, 1.15f, 0.20f, 0.23f, s * 0.985f - 0.02f, s * 0.985f + 0.02f);
            red.box(-2.33f, -2.27f, 0.74f, 0.80f, s * 0.55f - 0.30f, s * 0.55f + 0.30f);
        }
        trim.box(-2.30f, -1.92f, 1.18f, 1.24f, -0.98f, 0.98f);
        cyan.box(1.40f, 1.55f, 0.66f, 0.68f, -0.28f, 0.28f); // hood vent glow
        for (int fx = -1; fx <= 1; fx += 2) {
            for (int s = -1; s <= 1; s += 2) {
                wheel(tire, rim, fx * WHEEL_X, s * WHEEL_Z, s);
            }
        }
        parts.add(trim.part(TRIM));
        parts.add(cyan.part(CYAN_LIGHT));
        parts.add(red.part(RED_LIGHT));
        parts.add(tire.part(TIRE));
        parts.add(rim.part(RIM));
        return parts;
    }

    private static float[] sample(float[][] table, float x) {
        if (x <= table[0][0]) return table[0].clone();
        for (int i = 1; i < table.length; i++) {
            if (x <= table[i][0]) {
                float[] a = table[i - 1], b = table[i];
                float t = (x - a[0]) / (b[0] - a[0]);
                t = t * t * (3 - 2 * t);
                float[] r = new float[a.length];
                for (int k = 0; k < a.length; k++) r[k] = a[k] + (b[k] - a[k]) * t;
                return r;
            }
        }
        return table[table.length - 1].clone();
    }

    private static float spow(float v, float e) {
        return Math.signum(v) * (float) Math.pow(Math.abs(v), e);
    }

    private static Part body() {
        int rings = 64, around = 48;
        float x0 = BODY[0][0], x1 = BODY[BODY.length - 1][0];
        Mesh m = new Mesh();
        float[][][] grid = new float[rings + 2][around][];
        for (int i = 0; i < rings; i++) {
            float x = x0 + (x1 - x0) * i / (rings - 1);
            float[] s = sample(BODY, x);
            float hw = s[1], bot = s[2], top = s[3];
            float cy = (bot + top) / 2, hh = (top - bot) / 2;
            for (int j = 0; j < around; j++) {
                double a = Math.PI * 2 * j / around;
                float c = (float) Math.cos(a), sn = (float) Math.sin(a);
                float z = hw * spow(c, 0.42f);
                // Flatter bottom, rounder top shoulders.
                float y = cy + hh * (sn < 0 ? spow(sn, 0.25f) : spow(sn, 0.6f));
                if (sn > 0) {
                    // Fenders rise above the hood and engine cover around the wheels.
                    float side = smooth(0.45f, 0.9f, Math.abs(z) / hw);
                    y += side * sn * fender(x);
                }
                float archTop = archHeight(x);
                if (archTop > 0 && Math.abs(z) > ARCH_INSET) {
                    float k = Math.max(0f, Math.min(1f, (archTop - y) / 0.05f));
                    z = Math.signum(z) * (Math.abs(z) + (ARCH_INSET - Math.abs(z)) * k);
                }
                grid[i + 1][j] = new float[] {x, y, z};
            }
        }
        // Close the ends with a shrunken ring.
        grid[0] = shrink(grid[1], -0.03f);
        grid[rings + 1] = shrink(grid[rings], 0.04f);
        m.grid(grid, true);
        return m.part(PAINT);
    }

    private static float smooth(float a, float b, float v) {
        float t = Math.max(0f, Math.min(1f, (v - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    private static float fender(float x) {
        float f = (x - WHEEL_X) / 0.55f, r = (x + WHEEL_X) / 0.65f;
        return 0.17f * (float) Math.exp(-f * f) + 0.12f * (float) Math.exp(-r * r);
    }

    private static float archHeight(float x) {
        float best = -1;
        for (int k = -1; k <= 1; k += 2) {
            float dx = x - k * WHEEL_X;
            if (Math.abs(dx) < ARCH_R) {
                best = Math.max(best, WHEEL_R + (float) Math.sqrt(ARCH_R * ARCH_R - dx * dx) * 0.95f);
            }
        }
        return best;
    }

    private static float[][] shrink(float[][] ring, float dx) {
        float cx = 0, cy = 0, cz = 0;
        for (float[] p : ring) { cx += p[0]; cy += p[1]; cz += p[2]; }
        cx /= ring.length; cy /= ring.length; cz /= ring.length;
        float[][] r = new float[ring.length][];
        for (int j = 0; j < ring.length; j++) {
            float[] p = ring[j];
            r[j] = new float[] {p[0] + dx, cy + (p[1] - cy) * 0.15f, cz + (p[2] - cz) * 0.15f};
        }
        return r;
    }

    /** Canopy shell between x0 and x1, width scaled (roof panel uses a narrower, raised copy). */
    private static Part canopy(int material, float x0, float x1, float widthScale, float lift) {
        int rings = 40, around = 24;
        float[][][] grid = new float[rings][around + 1][];
        for (int i = 0; i < rings; i++) {
            float x = x0 + (x1 - x0) * i / (rings - 1);
            float[] s = sample(CANOPY, x);
            float deck = sample(BODY, x)[3] - 0.04f;
            for (int j = 0; j <= around; j++) {
                double a = Math.PI * j / around; // upper half only
                float sa = (float) Math.sin(a);
                float z = s[1] * widthScale * spow((float) Math.cos(a), 0.55f);
                float zFull = s[1] * spow((float) Math.cos(a), 0.55f);
                // Roof follows the canopy surface at that width.
                float t = widthScale < 1f ? (float) Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(z) / s[1], 1 / 0.55f * 2))) : sa;
                float y = deck + (s[2] + 0.02f) * spow(widthScale < 1f ? t : sa, 0.7f) + lift;
                if (widthScale >= 1f) z = zFull;
                grid[i][j] = new float[] {x, y, z};
            }
        }
        Mesh m = new Mesh();
        m.grid(grid, false);
        return m.part(material);
    }

    private static void wheel(Mesh tire, Mesh rim, float x, float z, int side) {
        int seg = 28;
        float r = WHEEL_R, hw = WHEEL_W / 2, y = WHEEL_R;
        float[][][] tread = new float[2][seg + 1][];
        for (int j = 0; j <= seg; j++) {
            double a = Math.PI * 2 * j / seg;
            float px = x + r * (float) Math.cos(a), py = y + r * (float) Math.sin(a);
            tread[0][j] = new float[] {px, py, z + hw};
            tread[1][j] = new float[] {px, py, z - hw};
        }
        tire.grid(tread, false);
        // Sidewall ring and rim disc on the outer face.
        float face = z + side * (hw + 0.002f);
        tire.disc(x, y, face, r, r * 0.76f, side, seg);
        rim.disc(x, y, face + side * 0.003f, r * 0.76f, r * 0.62f, side, seg);
        rim.disc(x, y, face - side * 0.06f, r * 0.62f, 0f, side, seg); // dark barrel behind spokes
        rim.disc(x, y, face + side * 0.006f, r * 0.12f, 0f, side, 12);  // hub
        for (int k = 0; k < 5; k++) {
            double a = Math.PI * 2 * k / 5 + 0.3;
            rim.spoke(x, y, face + side * 0.004f, r * 0.1f, r * 0.66f, (float) a, 0.05f, side);
        }
    }

    /** Small indexed-mesh builder with smooth normals on shared vertices. */
    static final class Mesh {
        private final List<float[]> pos = new ArrayList<>();
        private final List<int[]> tris = new ArrayList<>();

        private int vert(float[] p) {
            pos.add(p);
            return pos.size() - 1;
        }

        private void tri(int a, int b, int c) {
            tris.add(new int[] {a, b, c});
        }

        /** Quad grid; wrap joins the last column to the first. */
        void grid(float[][][] g, boolean wrap) {
            int rows = g.length, cols = g[0].length;
            int[][] id = new int[rows][cols];
            for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) id[i][j] = vert(g[i][j]);
            int cmax = wrap ? cols : cols - 1;
            for (int i = 0; i < rows - 1; i++) {
                for (int j = 0; j < cmax; j++) {
                    int j2 = (j + 1) % cols;
                    tri(id[i][j], id[i + 1][j], id[i + 1][j2]);
                    tri(id[i][j], id[i + 1][j2], id[i][j2]);
                }
            }
        }

        void box(float x0, float x1, float y0, float y1, float z0, float z1) {
            float[][] c = {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0},
                    {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
            int[][] faces = {{0, 3, 2, 1}, {4, 5, 6, 7}, {0, 4, 7, 3}, {1, 2, 6, 5}, {3, 7, 6, 2}, {0, 1, 5, 4}};
            for (int[] f : faces) {
                int a = vert(c[f[0]].clone()), b = vert(c[f[1]].clone()), d = vert(c[f[2]].clone()),
                        e = vert(c[f[3]].clone());
                tri(a, b, d);
                tri(a, d, e);
            }
        }

        /** Flat ring (or disc when inner is 0) facing +Z (side 1) or -Z (side -1). */
        void disc(float cx, float cy, float z, float outer, float inner, int side, int seg) {
            int center = inner <= 0 ? vert(new float[] {cx, cy, z}) : -1;
            int prevO = -1, prevI = -1, firstO = -1, firstI = -1;
            for (int j = 0; j <= seg; j++) {
                double a = Math.PI * 2 * j / seg;
                float c = (float) Math.cos(a), s = (float) Math.sin(a);
                int o = j == seg ? firstO : vert(new float[] {cx + outer * c, cy + outer * s, z});
                int in = center >= 0 ? center
                        : (j == seg ? firstI : vert(new float[] {cx + inner * c, cy + inner * s, z}));
                if (j == 0) { firstO = o; firstI = in; }
                if (prevO >= 0) {
                    if (side > 0) { tri(prevO, o, in); if (center < 0) tri(prevO, in, prevI); }
                    else { tri(prevO, in, o); if (center < 0) tri(prevO, prevI, in); }
                }
                prevO = o;
                prevI = in;
            }
        }

        void spoke(float cx, float cy, float z, float r0, float r1, float angle, float halfWidth, int side) {
            float c = (float) Math.cos(angle), s = (float) Math.sin(angle);
            float px = -s * halfWidth, py = c * halfWidth;
            float d = 0.03f * side;
            float[][] pts = {
                    {cx + c * r0 + px, cy + s * r0 + py}, {cx + c * r1 + px * 0.6f, cy + s * r1 + py * 0.6f},
                    {cx + c * r1 - px * 0.6f, cy + s * r1 - py * 0.6f}, {cx + c * r0 - px, cy + s * r0 - py}};
            float[] lo = new float[8], hi = new float[8];
            int[] a = new int[4], b = new int[4];
            for (int k = 0; k < 4; k++) {
                a[k] = vert(new float[] {pts[k][0], pts[k][1], z});
                b[k] = vert(new float[] {pts[k][0], pts[k][1], z - d});
            }
            if (side > 0) { tri(a[0], a[1], a[2]); tri(a[0], a[2], a[3]); }
            else { tri(a[0], a[2], a[1]); tri(a[0], a[3], a[2]); }
            for (int k = 0; k < 4; k++) {
                int k2 = (k + 1) % 4;
                if (side > 0) { tri(a[k], b[k], b[k2]); tri(a[k], b[k2], a[k2]); }
                else { tri(a[k], b[k2], b[k]); tri(a[k], a[k2], b[k2]); }
            }
        }

        Part part(int material) {
            int n = pos.size();
            float[] nrm = new float[n * 3];
            for (int[] t : tris) {
                float[] a = pos.get(t[0]), b = pos.get(t[1]), c = pos.get(t[2]);
                float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
                float vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
                float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
                for (int k : t) { nrm[k * 3] += nx; nrm[k * 3 + 1] += ny; nrm[k * 3 + 2] += nz; }
            }
            float[] v = new float[n * 6];
            for (int i = 0; i < n; i++) {
                float[] p = pos.get(i);
                float nx = nrm[i * 3], ny = nrm[i * 3 + 1], nz = nrm[i * 3 + 2];
                float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (len < 1e-9f) { ny = 1; len = 1; }
                v[i * 6] = p[0]; v[i * 6 + 1] = p[1]; v[i * 6 + 2] = p[2];
                v[i * 6 + 3] = nx / len; v[i * 6 + 4] = ny / len; v[i * 6 + 5] = nz / len;
            }
            short[] idx = new short[tris.size() * 3];
            for (int i = 0; i < tris.size(); i++) {
                idx[i * 3] = (short) tris.get(i)[0];
                idx[i * 3 + 1] = (short) tris.get(i)[1];
                idx[i * 3 + 2] = (short) tris.get(i)[2];
            }
            return new Part(material, v, idx);
        }
    }
}
