package industries.angelic.adventuraarcanacore.compat.twilightforest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import com.google.common.io.ByteStreams;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Compile once on the render thread. Leave Twilight Forest's renderer in place if the driver rejects the program. */
final class FireflyShader {

    private static int program = -1;

    private FireflyShader() {}

    static boolean available() {
        if (program == -1) program = link();
        return program != 0;
    }

    static void bind() {
        GL20.glUseProgram(program);
    }

    private static int link() {
        int vertex = 0, fragment = 0, id = 0;
        try {
            vertex = compile(GL20.GL_VERTEX_SHADER, "firefly.vert");
            fragment = compile(GL20.GL_FRAGMENT_SHADER, "firefly.frag");
            id = GL20.glCreateProgram();
            GL20.glAttachShader(id, vertex);
            GL20.glAttachShader(id, fragment);
            GL20.glLinkProgram(id);
            if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == GL11.GL_FALSE)
                throw new IOException(GL20.glGetProgramInfoLog(id, 4096));
            return id;
        } catch (IOException | RuntimeException e) {
            if (id != 0) GL20.glDeleteProgram(id);
            AdventuraArcanaCore.LOG.warn("Using Twilight Forest's original firefly glow", e);
            return 0;
        } finally {
            if (vertex != 0) GL20.glDeleteShader(vertex);
            if (fragment != 0) GL20.glDeleteShader(fragment);
        }
    }

    private static int compile(int type, String file) throws IOException {
        String path = "/assets/" + AdventuraArcanaCore.MODID + "/shaders/" + file;
        try (InputStream stream = FireflyShader.class.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("Missing " + path);
            String source = new String(ByteStreams.toByteArray(stream), StandardCharsets.UTF_8);
            int shader = GL20.glCreateShader(type);
            GL20.glShaderSource(shader, source);
            GL20.glCompileShader(shader);
            if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
                String log = GL20.glGetShaderInfoLog(shader, 4096);
                GL20.glDeleteShader(shader);
                throw new IOException(file + ": " + log);
            }
            return shader;
        }
    }
}
