package com.newhorizon.game;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GameRenderer implements GLSurfaceView.Renderer {
    private final float[] projectionMatrix = new float[16];
    private final float[] viewMatrix = new float[16];
    private final float[] vpMatrix = new float[16];
    
    // Simple shader for basic 3D shapes
    private int program;
    private int positionHandle;
    private int colorHandle;
    private int mvpMatrixHandle;

    private FloatBuffer cubeBuffer;
    private volatile float[] carColor = {0.7f, 0.7f, 0.75f};
    private volatile float fov = 45f;
    private float orbit;
    private int width = 1, height = 1;

    public void setCarColor(int argb) {
        carColor = new float[] {((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f, (argb & 255) / 255f};
    }

    public void setFov(float degrees) {
        fov = degrees;
    }
    private FloatBuffer planeBuffer;

    private final String vertexShaderCode =
        "uniform mat4 uMVPMatrix;" +
        "attribute vec4 vPosition;" +
        "void main() {" +
        "  gl_Position = uMVPMatrix * vPosition;" +
        "}";

    private final String fragmentShaderCode =
        "precision mediump float;" +
        "uniform vec4 vColor;" +
        "void main() {" +
        "  gl_FragColor = vColor;" +
        "}";

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.05f, 0.08f, 0.13f, 1.0f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);

        // Compile Shaders
        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode);
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode);
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vertexShader);
        GLES20.glAttachShader(program, fragmentShader);
        GLES20.glLinkProgram(program);
        positionHandle = GLES20.glGetAttribLocation(program, "vPosition");
        colorHandle = GLES20.glGetUniformLocation(program, "vColor");
        mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix");

        // Prepare Cube (Car body, Character body)
        float[] cubeCoords = {
            // Front
            -1, -1,  1,   1, -1,  1,   1,  1,  1,  -1,  1,  1,
            // Back
            -1, -1, -1,  -1,  1, -1,   1,  1, -1,   1, -1, -1,
            // Top
            -1,  1, -1,  -1,  1,  1,   1,  1,  1,   1,  1, -1,
            // Bottom
            -1, -1, -1,   1, -1, -1,   1, -1,  1,  -1, -1,  1,
            // Right
             1, -1, -1,   1,  1, -1,   1,  1,  1,   1, -1,  1,
            // Left
            -1, -1, -1,  -1, -1,  1,  -1,  1,  1,  -1,  1, -1
        };
        float[] tris = new float[36 * 3];
        int[] order = {0, 1, 2, 0, 2, 3};
        for (int face = 0; face < 6; face++) {
            for (int k = 0; k < 6; k++) {
                int v = face * 4 + order[k];
                System.arraycopy(cubeCoords, v * 3, tris, (face * 6 + k) * 3, 3);
            }
        }
        cubeBuffer = createBuffer(tris);

        // Prepare Plane (Road)
        float[] planeCoords = {
            -100, 0, -100,   100, 0, -100,   100, 0, 100,
            -100, 0, -100,   100, 0, 100,   -100, 0, 100
        };
        planeBuffer = createBuffer(planeCoords);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        this.width = width;
        this.height = Math.max(1, height);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        Matrix.perspectiveM(projectionMatrix, 0, fov * 0.75f, (float) width / height, 0.1f, 1000f);
        orbit += 0.004f;
        float ex = (float) Math.sin(orbit) * 12f, ez = (float) Math.cos(orbit) * 12f;
        Matrix.setLookAtM(viewMatrix, 0, ex, 4.5f, ez, 0f, 0.8f, 0f, 0f, 1f, 0f);
        
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0);

        // Draw Scene
        drawRoad();
        drawCar();
        drawCharacter();
    }

    private void drawRoad() {
        float[] modelMatrix = new float[16];
        float[] mvp = new float[16];
        Matrix.setIdentityM(modelMatrix, 0);
        
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMatrix, 0);
        
        GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvp, 0);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, planeBuffer);
        
        // Dark grey road
        GLES20.glUniform4f(colorHandle, 0.1f, 0.1f, 0.12f, 1.0f); 
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);
        GLES20.glDisableVertexAttribArray(positionHandle);
    }

    private void drawCar() {
        float[] modelMatrix = new float[16];
        float[] mvp = new float[16];
        
        // Car Main Body
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.translateM(modelMatrix, 0, 0f, 0.5f, 0f);
        Matrix.scaleM(modelMatrix, 0, 2.5f, 0.5f, 1.2f); // Long, low, wide
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMatrix, 0);
        
        GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvp, 0);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, cubeBuffer);
        
        float[] cc = carColor;
        GLES20.glUniform4f(colorHandle, cc[0], cc[1], cc[2], 1.0f);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36);
        
        // Car Cabin (Windshield)
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.translateM(modelMatrix, 0, -0.2f, 1.0f, 0f);
        Matrix.scaleM(modelMatrix, 0, 1.2f, 0.4f, 1.0f);
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMatrix, 0);
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvp, 0);
        
        // Dark glass
        GLES20.glUniform4f(colorHandle, 0.05f, 0.05f, 0.1f, 1.0f); 
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36);
        
        GLES20.glDisableVertexAttribArray(positionHandle);
    }

    private void drawCharacter() {
        float[] modelMatrix = new float[16];
        float[] mvp = new float[16];
        
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.translateM(modelMatrix, 0, 2.5f, 1.0f, 1.0f); // Standing next to car
        Matrix.scaleM(modelMatrix, 0, 0.3f, 1.0f, 0.3f);
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMatrix, 0);
        
        GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvp, 0);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, cubeBuffer);
        
        // Dark clothing color
        GLES20.glUniform4f(colorHandle, 0.15f, 0.15f, 0.2f, 1.0f); 
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36);
        
        GLES20.glDisableVertexAttribArray(positionHandle);
    }

    // Helper methods
    private FloatBuffer createBuffer(float[] data) {
        ByteBuffer bb = ByteBuffer.allocateDirect(data.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer buffer = bb.asFloatBuffer();
        buffer.put(data);
        buffer.position(0);
        return buffer;
    }

    private int loadShader(int type, String shaderCode) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);
        return shader;
    }
}
