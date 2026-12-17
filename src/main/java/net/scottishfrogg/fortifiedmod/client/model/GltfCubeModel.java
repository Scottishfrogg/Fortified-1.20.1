package net.scottishfrogg.fortifiedmod.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GltfCubeModel {
    private static final float PX = 16.0F;
    public record Cube(float x, float y, float z, float w, float h, float d, int u, int v, boolean mirror, float grow) {}
    public record Bone(String name, @Nullable String parent, float px, float py, float pz,
                       float rx, float ry, float rz, List<Cube> cubes) {}
    private record RawCube(float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
                           int u, int v, boolean mirror, float grow) {}
    private record Temp(int node, String name, float px, float py, float pz,
                        float rx, float ry, float rz, List<Cube> cubes) {}
    private final List<Bone> bones;
    private final int texWidth;
    private final int texHeight;
    private GltfCubeModel(List<Bone> bones, int texWidth, int texHeight) {
        this.bones = bones;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }
    public List<Bone> bones() {
        return bones;
    }
    public LayerDefinition toLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        Map<String, PartDefinition> parts = new HashMap<>();
        List<Bone> pending = new ArrayList<>(bones);
        while (!pending.isEmpty()) {
            boolean progressed = false;
            for (int i = 0; i < pending.size(); i++) {
                Bone bone = pending.get(i);
                if (bone.parent() == null) {
                    parts.put(bone.name(), addPart(root, bone));
                } else if (parts.containsKey(bone.parent())) {
                    parts.put(bone.name(), addPart(parts.get(bone.parent()), bone));
                } else {
                    continue;
                }
                pending.remove(i--);
                progressed = true;
            }
            if (!progressed) throw new IllegalStateException("glTF parts have a missing parent: " + pending);
        }
        return LayerDefinition.create(mesh, texWidth, texHeight);
    }
    private static PartDefinition addPart(PartDefinition parent, Bone bone) {
        CubeListBuilder builder = CubeListBuilder.create();
        for (Cube c : bone.cubes()) {
            builder.texOffs(c.u(), c.v()).mirror(c.mirror());
            float g = c.grow();
            if (g > 0.0F) {
                builder.addBox(c.x() + g, c.y() + g, c.z() + g, c.w() - 2 * g, c.h() - 2 * g, c.d() - 2 * g,
                        new CubeDeformation(g));
            } else {
                builder.addBox(c.x(), c.y(), c.z(), c.w(), c.h(), c.d());
            }
        }
        return parent.addOrReplaceChild(bone.name(), builder,
                PartPose.offsetAndRotation(bone.px(), bone.py(), bone.pz(), bone.rx(), bone.ry(), bone.rz()));
    }
    public static boolean exists(String resourcePath) {
        return GltfCubeModel.class.getResource(resourcePath) != null;
    }
    public static GltfCubeModel load(String resourcePath) {
        return load(resourcePath, false, Map.of());
    }
    public static GltfCubeModel loadHierarchy(String resourcePath, Map<String, String> renames) {
        return load(resourcePath, true, renames);
    }
    private static GltfCubeModel load(String resourcePath, boolean hierarchy, Map<String, String> renames) {
        try (InputStream in = GltfCubeModel.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("glTF model not found: " + resourcePath);
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            return parse(root, hierarchy, renames);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    private static GltfCubeModel parse(JsonObject root, boolean hierarchy, Map<String, String> renames) {
        JsonArray nodes = root.getAsJsonArray("nodes");
        int count = nodes.size();
        int[] parent = new int[count];
        Arrays.fill(parent, -1);
        float[][] local = new float[count][3];
        for (int i = 0; i < count; i++) {
            JsonObject node = nodes.get(i).getAsJsonObject();
            if (node.has("scale")) {
                FortifiedMod.LOGGER.warn("glTF node '{}' has a scale, which is ignored", name(node));
            }
            if (node.has("translation")) {
                JsonArray t = node.getAsJsonArray("translation");
                for (int k = 0; k < 3; k++) local[i][k] = t.get(k).getAsFloat();
            }
            if (node.has("children")) {
                for (var child : node.getAsJsonArray("children")) parent[child.getAsInt()] = i;
            }
        }
        float[][] abs = new float[count][3];
        for (int i = 0; i < count; i++) {
            for (int p = i; p != -1; p = parent[p]) {
                for (int k = 0; k < 3; k++) abs[i][k] += local[p][k];
            }
        }
        ByteBuffer data = decodeBuffer(root.getAsJsonArray("buffers").get(0).getAsJsonObject());
        int texW = 64;
        int texH = 64;
        if (root.has("images")) {
            int[] size = pngSize(root.getAsJsonArray("images").get(0).getAsJsonObject());
            if (size != null) {
                texW = size[0];
                texH = size[1];
            }
        }
        Map<Integer, List<RawCube>> byBone = new LinkedHashMap<>();
        JsonArray meshes = root.getAsJsonArray("meshes");
        for (int i = 0; i < count; i++) {
            JsonObject node = nodes.get(i).getAsJsonObject();
            if (!node.has("mesh")) continue;
            JsonObject attrs = meshes.get(node.get("mesh").getAsInt()).getAsJsonObject()
                    .getAsJsonArray("primitives").get(0).getAsJsonObject().getAsJsonObject("attributes");
            float[][] pos = readFloats(root, data, attrs.get("POSITION").getAsInt(), 3);
            float[][] uv = readFloats(root, data, attrs.get("TEXCOORD_0").getAsInt(), 2);
            float[][] nor = readFloats(root, data, attrs.get("NORMAL").getAsInt(), 3);
            float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
            float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (float[] p : pos) {
                for (int k = 0; k < 3; k++) {
                    float v = (p[k] + abs[i][k]) * PX;
                    min[k] = Math.min(min[k], v);
                    max[k] = Math.max(max[k], v);
                }
            }
            float frontMinU = Float.MAX_VALUE;
            float frontMaxU = -Float.MAX_VALUE;
            float frontMinV = Float.MAX_VALUE;
            float sideMinU = Float.MAX_VALUE;
            float sideMaxU = -Float.MAX_VALUE;
            for (int k = 0; k < pos.length; k++) {
                if (Math.round(nor[k][2]) == -1) {
                    frontMinU = Math.min(frontMinU, uv[k][0] * texW);
                    frontMaxU = Math.max(frontMaxU, uv[k][0] * texW);
                    frontMinV = Math.min(frontMinV, uv[k][1] * texH);
                }
                if (Math.round(nor[k][0]) == 1) {
                    sideMinU = Math.min(sideMinU, uv[k][0] * texW);
                    sideMaxU = Math.max(sideMaxU, uv[k][0] * texW);
                }
            }
            int uvWidth = Math.round(frontMaxU - frontMinU);
            int uvDepth = Math.round(sideMaxU - sideMinU);
            int u = Math.round(frontMinU - uvDepth);
            int v = Math.round(frontMinV - uvDepth);
            boolean mirror = Math.abs(sideMinU - u) > 0.5F;
            float grow = ((max[0] - min[0]) - uvWidth) / 2.0F;
            if (grow < 0.01F) grow = 0.0F;
            int bone = parent[i] != -1 && !nodes.get(parent[i]).getAsJsonObject().has("mesh") ? parent[i] : i;
            byBone.computeIfAbsent(bone, k -> new ArrayList<>())
                    .add(new RawCube(min[0], min[1], min[2], max[0], max[1], max[2], u, v, mirror, grow));
        }
        if (hierarchy) {
            for (Integer bone : new ArrayList<>(byBone.keySet())) {
                for (int p = parent[bone]; p != -1; p = parent[p]) {
                    byBone.computeIfAbsent(p, k -> new ArrayList<>());
                }
            }
        }
        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        for (List<RawCube> cubes : byBone.values()) {
            for (RawCube c : cubes) {
                minX = Math.min(minX, c.minX());
                maxX = Math.max(maxX, c.maxX());
            }
        }
        float cx = (minX + maxX) / 2.0F;
        float cz = 0.0F;
        boolean centred = false;
        for (Map.Entry<Integer, List<RawCube>> entry : byBone.entrySet()) {
            if (partName(name(nodes.get(entry.getKey()).getAsJsonObject()), 0.0F).equals("body")) {
                float lo = Float.MAX_VALUE;
                float hi = -Float.MAX_VALUE;
                for (RawCube c : entry.getValue()) {
                    lo = Math.min(lo, c.minZ());
                    hi = Math.max(hi, c.maxZ());
                }
                cz = (lo + hi) / 2.0F;
                centred = true;
                break;
            }
        }
        if (!centred) {
            for (int bone : byBone.keySet()) cz += abs[bone][2] * PX;
            cz /= Math.max(1, byBone.size());
        }
        List<Temp> temps = new ArrayList<>();
        Set<String> used = new HashSet<>();
        for (Map.Entry<Integer, List<RawCube>> entry : byBone.entrySet()) {
            int b = entry.getKey();
            JsonObject boneNode = nodes.get(b).getAsJsonObject();
            float px = -(abs[b][0] * PX - cx);
            float py = 24.0F - abs[b][1] * PX;
            float pz = abs[b][2] * PX - cz;
            String name = partName(name(boneNode), px);
            name = renames.getOrDefault(name, name);
            String unique = name;
            for (int n = 2; !used.add(unique); n++) unique = name + n;
            float rx = 0.0F;
            float ry = 0.0F;
            float rz = 0.0F;
            if (boneNode.has("rotation")) {
                JsonArray r = boneNode.getAsJsonArray("rotation");
                Vector3f euler = new Vector3f();
                new Quaternionf(-r.get(0).getAsFloat(), -r.get(1).getAsFloat(), r.get(2).getAsFloat(), r.get(3).getAsFloat())
                        .getEulerAnglesZYX(euler);
                rx = euler.x;
                ry = euler.y;
                rz = euler.z;
            }
            List<Cube> cubes = new ArrayList<>();
            for (RawCube c : entry.getValue()) {
                float x = -(c.maxX() - cx) - px;
                float y = 24.0F - c.maxY() - py;
                float z = c.minZ() - cz - pz;
                cubes.add(new Cube(x, y, z, c.maxX() - c.minX(), c.maxY() - c.minY(), c.maxZ() - c.minZ(),
                        c.u(), c.v(), c.mirror(), c.grow()));
            }
            if (unique.endsWith("_arm")) {
                float top = Float.MAX_VALUE;
                boolean allAbove = true;
                for (Cube c : cubes) {
                    top = Math.min(top, c.y());
                    if (c.y() + c.h() > 0.01F) allAbove = false;
                }
                if (allAbove && top < 0.0F) {
                    List<Cube> moved = new ArrayList<>();
                    for (Cube c : cubes) {
                        moved.add(new Cube(c.x(), c.y() - top, c.z(), c.w(), c.h(), c.d(), c.u(), c.v(), c.mirror(), c.grow()));
                    }
                    cubes = moved;
                    py += top;
                }
            }
            temps.add(new Temp(b, unique, px, py, pz, rx, ry, rz, cubes));
        }
        List<Bone> bones = new ArrayList<>();
        if (hierarchy) {
            Map<Integer, Temp> byNode = new HashMap<>();
            for (Temp t : temps) byNode.put(t.node(), t);
            for (Temp t : temps) {
                int p = parent[t.node()];
                while (p != -1 && !byNode.containsKey(p)) p = parent[p];
                Temp up = p == -1 ? null : byNode.get(p);
                if (up == null) {
                    bones.add(new Bone(t.name(), null, t.px(), t.py(), t.pz(), t.rx(), t.ry(), t.rz(), t.cubes()));
                } else {
                    bones.add(new Bone(t.name(), up.name(), t.px() - up.px(), t.py() - up.py(), t.pz() - up.pz(),
                            t.rx(), t.ry(), t.rz(), t.cubes()));
                }
            }
            return new GltfCubeModel(bones, texW, texH);
        }
        Temp head = null;
        for (Temp t : temps) {
            if (t.name().equals("head")) head = t;
        }
        for (Temp t : temps) {
            if (head != null && t != head && isDescendant(t.node(), head.node(), parent)) {
                bones.add(new Bone(t.name(), head.name(), t.px() - head.px(), t.py() - head.py(), t.pz() - head.pz(),
                        t.rx(), t.ry(), t.rz(), t.cubes()));
            } else {
                bones.add(new Bone(t.name(), null, t.px(), t.py(), t.pz(), t.rx(), t.ry(), t.rz(), t.cubes()));
            }
        }
        return new GltfCubeModel(bones, texW, texH);
    }
    private static boolean isDescendant(int node, int ancestor, int[] parent) {
        for (int p = parent[node]; p != -1; p = parent[p]) {
            if (p == ancestor) return true;
        }
        return false;
    }
    private static String partName(String raw, float pivotX) {
        String s = raw.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("_?\\d+$", "").replaceAll("^_|_$", "");
        if (s.endsWith("arm") || s.endsWith("leg")) {
            String limb = s.substring(s.length() - 3);
            if (Math.abs(pivotX) < 0.5F) return limb + "s";
            return (pivotX < 0 ? "right_" : "left_") + limb;
        }
        return s.isEmpty() ? "part" : s;
    }
    private static String name(JsonObject node) {
        return node.has("name") ? node.get("name").getAsString() : "part";
    }
    private static ByteBuffer decodeBuffer(JsonObject buffer) {
        String uri = buffer.has("uri") ? buffer.get("uri").getAsString() : "";
        int comma = uri.indexOf(',');
        if (!uri.startsWith("data:") || comma < 0) {
            throw new IllegalStateException("The glTF must have its buffer embedded (export as .gltf, not .glb/.bin)");
        }
        return ByteBuffer.wrap(Base64.getDecoder().decode(uri.substring(comma + 1))).order(ByteOrder.LITTLE_ENDIAN);
    }
    private static float[][] readFloats(JsonObject root, ByteBuffer data, int accessorIndex, int comps) {
        JsonObject accessor = root.getAsJsonArray("accessors").get(accessorIndex).getAsJsonObject();
        JsonObject view = root.getAsJsonArray("bufferViews").get(accessor.get("bufferView").getAsInt()).getAsJsonObject();
        int offset = optInt(view, "byteOffset", 0) + optInt(accessor, "byteOffset", 0);
        int stride = optInt(view, "byteStride", comps * 4);
        int count = accessor.get("count").getAsInt();
        float[][] out = new float[count][comps];
        for (int k = 0; k < count; k++) {
            for (int c = 0; c < comps; c++) {
                out[k][c] = data.getFloat(offset + k * stride + c * 4);
            }
        }
        return out;
    }
    private static int optInt(JsonObject obj, String key, int fallback) {
        return obj.has(key) ? obj.get(key).getAsInt() : fallback;
    }
    private static int[] pngSize(JsonObject image) {
        if (!image.has("uri")) return null;
        String uri = image.get("uri").getAsString();
        int comma = uri.indexOf(',');
        if (!uri.startsWith("data:image/png") || comma < 0) return null;
        ByteBuffer png = ByteBuffer.wrap(Base64.getDecoder().decode(uri.substring(comma + 1)));
        return new int[]{png.getInt(16), png.getInt(20)};
    }
}
