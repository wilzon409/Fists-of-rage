package com.tor.tabletopfighter;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dependency-free GLB (binary glTF 2.0) parser, pure Java so it can be
 * unit-tested on a desktop JVM. Parses the scene graph (node TRS/matrix
 * transforms), every mesh primitive reachable from the default scene,
 * POSITION accessors (float32 VEC3) and indices (uint8/16/32 or
 * non-indexed), honouring bufferView/accessor byteOffset and byteStride.
 * Material baseColorFactor is kept per triangle for flat shading.
 * Textures, skins/bones and morphs are intentionally not handled.
 */
public class GlbModel {
    public String name;
    public float[] pos;        // normalized: centred on XZ, feet y=0, height 1.0
    public int[] idx;          // triangle indices into pos/3
    public int[] triColor;     // ARGB base colour per triangle
    public int vertexCount;    // vertices in the source model
    public int sourceTriangles;
    public boolean sampled;    // true if triangle cap stride-sampled the mesh
    public static final int MAX_TRIANGLES = 15000;

    // ---------------- public entry ----------------
    public static GlbModel parse(byte[] data, String name) throws Exception {
        if (data == null || data.length < 20) throw new Exception("file too small to be a GLB");
        if (!(data[0] == 'g' && data[1] == 'l' && data[2] == 'T' && data[3] == 'F'))
            throw new Exception("not a GLB header — export .glb from Meshy/Krypto");
        int version = u32(data, 4);
        if (version != 2) throw new Exception("unsupported GLB version " + version + " (need glTF 2.0)");
        int totalLen = u32(data, 8);
        if (totalLen > data.length) throw new Exception("GLB truncated (" + data.length + " of " + totalLen + " bytes)");

        String json = null;
        byte[] bin = null;
        int off = 12;
        while (off + 8 <= data.length) {
            int chunkLen = u32(data, off);
            int chunkType = u32(data, off + 4);
            if (chunkLen < 0 || off + 8 + chunkLen > data.length)
                throw new Exception("corrupt GLB chunk at offset " + off);
            if (chunkType == 0x4E4F534A) { // JSON
                json = new String(data, off + 8, chunkLen, StandardCharsets.UTF_8);
            } else if (chunkType == 0x004E4942) { // BIN\0
                bin = new byte[chunkLen];
                System.arraycopy(data, off + 8, bin, 0, chunkLen);
            }
            off += 8 + chunkLen;
        }
        if (json == null) throw new Exception("GLB has no JSON chunk");
        Object rootObj = new Json(json).parseValue();
        if (!(rootObj instanceof Map)) throw new Exception("GLB JSON root is not an object");
        @SuppressWarnings("unchecked") Map<String, Object> root = (Map<String, Object>) rootObj;

        List<Object> buffers = arr(root.get("buffers"));
        if (!buffers.isEmpty()) {
            Map<String, Object> b0 = obj(buffers.get(0));
            if (b0 != null && b0.get("uri") instanceof String
                    && !((String) b0.get("uri")).startsWith("data:"))
                throw new Exception("GLB uses an external .bin buffer — re-export as a single .glb");
        }
        if (bin == null) throw new Exception("GLB has no binary buffer chunk");

        Collector c = new Collector(root, bin);

        // Walk the default scene's node tree, accumulating transforms.
        List<Object> scenes = arr(root.get("scenes"));
        List<Object> nodes = arr(root.get("nodes"));
        boolean walked = false;
        if (!scenes.isEmpty() && !nodes.isEmpty()) {
            int sceneIdx = (int) num(root.get("scene"), 0);
            if (sceneIdx < 0 || sceneIdx >= scenes.size()) sceneIdx = 0;
            Map<String, Object> scene = obj(scenes.get(sceneIdx));
            if (scene != null) {
                for (Object n : arr(scene.get("nodes"))) {
                    c.walkNode((int) num(n, -1), identity());
                    walked = true;
                }
            }
        }
        if (!walked && !nodes.isEmpty()) {
            Set<Integer> children = new HashSet<Integer>();
            for (Object no : nodes) {
                Map<String, Object> node = obj(no);
                if (node == null) continue;
                for (Object ch : arr(node.get("children"))) children.add((int) num(ch, -1));
            }
            for (int i = 0; i < nodes.size(); i++)
                if (!children.contains(i)) c.walkNode(i, identity());
            walked = true;
        }
        if (!walked) { // no nodes at all: take every mesh at identity
            List<Object> meshes = arr(root.get("meshes"));
            for (int i = 0; i < meshes.size(); i++) c.addMesh(i, identity());
        }
        if (c.triangles == 0)
            throw new Exception("no triangle meshes found in GLB (mode=TRIANGLES primitives only)");

        GlbModel m = new GlbModel();
        m.name = name;
        m.vertexCount = c.vertexCount;
        m.sourceTriangles = c.triangles;

        // Normalize: centre XZ, feet at y=0, scale so height = 1.
        float minX = 1e30f, maxX = -1e30f, minY = 1e30f, maxY = -1e30f, minZ = 1e30f, maxZ = -1e30f;
        for (int i = 0; i < c.pos.size(); i += 3) {
            float x = c.pos.get(i), y = c.pos.get(i + 1), z = c.pos.get(i + 2);
            if (x < minX) minX = x; if (x > maxX) maxX = x;
            if (y < minY) minY = y; if (y > maxY) maxY = y;
            if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
        }
        float height = maxY - minY;
        float scaleBase = height > 1e-6f ? height
                : Math.max(maxX - minX, Math.max(maxZ - minZ, 1e-6f));
        float s = 1f / scaleBase;
        float cx = (minX + maxX) / 2f, cz = (minZ + maxZ) / 2f;
        m.pos = new float[c.pos.size()];
        for (int i = 0; i < c.pos.size(); i += 3) {
            m.pos[i] = (c.pos.get(i) - cx) * s;
            m.pos[i + 1] = (c.pos.get(i + 1) - minY) * s;
            m.pos[i + 2] = (c.pos.get(i + 2) - cz) * s;
        }

        // Triangle cap for Canvas rendering: stride-sample, say so honestly.
        int step = 1;
        if (c.triangles > MAX_TRIANGLES) {
            step = (c.triangles + MAX_TRIANGLES - 1) / MAX_TRIANGLES;
            m.sampled = true;
        }
        List<Integer> keptIdx = new ArrayList<Integer>();
        List<Integer> keptCol = new ArrayList<Integer>();
        for (int t = 0; t < c.triangles; t += step) {
            keptIdx.add(c.idx.get(t * 3));
            keptIdx.add(c.idx.get(t * 3 + 1));
            keptIdx.add(c.idx.get(t * 3 + 2));
            keptCol.add(c.triColor.get(t));
        }
        m.triColor = new int[keptCol.size()];
        for (int i = 0; i < keptCol.size(); i++) m.triColor[i] = keptCol.get(i);
        // Compact vertices to only those the kept triangles use, so the
        // per-frame projection cost follows the triangle cap, not source size.
        int[] remap = new int[m.pos.length / 3];
        java.util.Arrays.fill(remap, -1);
        List<Float> compact = new ArrayList<Float>();
        m.idx = new int[keptIdx.size()];
        for (int i = 0; i < keptIdx.size(); i++) {
            int old = keptIdx.get(i);
            if (remap[old] < 0) {
                remap[old] = compact.size() / 3;
                compact.add(m.pos[old * 3]);
                compact.add(m.pos[old * 3 + 1]);
                compact.add(m.pos[old * 3 + 2]);
            }
            m.idx[i] = remap[old];
        }
        m.pos = new float[compact.size()];
        for (int i = 0; i < compact.size(); i++) m.pos[i] = compact.get(i);
        return m;
    }

    public int triangleCount() { return idx.length / 3; }

    // ---------------- collector ----------------
    static class Collector {
        final Map<String, Object> root;
        final byte[] bin;
        final List<Float> pos = new ArrayList<Float>();
        final List<Integer> idx = new ArrayList<Integer>();
        final List<Integer> triColor = new ArrayList<Integer>();
        int vertexCount = 0, triangles = 0;
        int depth = 0;

        Collector(Map<String, Object> root, byte[] bin) { this.root = root; this.bin = bin; }

        void walkNode(int nodeIdx, float[] parent) throws Exception {
            List<Object> nodes = arr(root.get("nodes"));
            if (nodeIdx < 0 || nodeIdx >= nodes.size()) return;
            if (++depth > 64) { depth--; throw new Exception("node tree too deep"); }
            Map<String, Object> node = obj(nodes.get(nodeIdx));
            if (node != null) {
                float[] local = nodeMatrix(node);
                float[] world = multiply(parent, local);
                if (node.get("mesh") != null) addMesh((int) num(node.get("mesh"), -1), world);
                for (Object ch : arr(node.get("children"))) walkNode((int) num(ch, -1), world);
            }
            depth--;
        }

        float[] nodeMatrix(Map<String, Object> node) {
            if (node.get("matrix") instanceof List) {
                List<Object> m = arr(node.get("matrix"));
                if (m.size() == 16) {
                    float[] out = new float[16]; // glTF matrix is column-major
                    for (int i = 0; i < 16; i++) out[i] = (float) num(m.get(i), i % 5 == 0 ? 1 : 0);
                    return out;
                }
            }
            float[] t = vec(node.get("translation"), 0, 0, 0);
            float[] q = vec4(node.get("rotation"));      // x,y,z,w
            float[] sc = vec(node.get("scale"), 1, 1, 1);
            float x = q[0], y = q[1], z = q[2], w = q[3];
            float xx = x * x, yy = y * y, zz = z * z;
            float xy = x * y, xz = x * z, yz = y * z;
            float wx = w * x, wy = w * y, wz = w * z;
            // column-major rotation * scale, translation in column 3
            float[] m = new float[16];
            m[0] = (1 - 2 * (yy + zz)) * sc[0];
            m[1] = (2 * (xy + wz)) * sc[0];
            m[2] = (2 * (xz - wy)) * sc[0];
            m[4] = (2 * (xy - wz)) * sc[1];
            m[5] = (1 - 2 * (xx + zz)) * sc[1];
            m[6] = (2 * (yz + wx)) * sc[1];
            m[8] = (2 * (xz + wy)) * sc[2];
            m[9] = (2 * (yz - wx)) * sc[2];
            m[10] = (1 - 2 * (xx + yy)) * sc[2];
            m[12] = t[0]; m[13] = t[1]; m[14] = t[2]; m[15] = 1;
            return m;
        }

        void addMesh(int meshIdx, float[] world) throws Exception {
            List<Object> meshes = arr(root.get("meshes"));
            if (meshIdx < 0 || meshIdx >= meshes.size()) return;
            Map<String, Object> mesh = obj(meshes.get(meshIdx));
            if (mesh == null) return;
            for (Object po : arr(mesh.get("primitives"))) {
                Map<String, Object> prim = obj(po);
                if (prim == null) continue;
                int mode = (int) num(prim.get("mode"), 4);
                if (mode != 4) continue; // triangles only
                Map<String, Object> attrs = obj(prim.get("attributes"));
                if (attrs == null || attrs.get("POSITION") == null) continue;
                float[] positions = readVec3((int) num(attrs.get("POSITION"), -1));
                if (positions.length == 0) continue;
                int base = vertexCount;
                int vcount = positions.length / 3;
                for (int i = 0; i < vcount; i++) {
                    float px = positions[i * 3], py = positions[i * 3 + 1], pz = positions[i * 3 + 2];
                    pos.add(world[0] * px + world[4] * py + world[8] * pz + world[12]);
                    pos.add(world[1] * px + world[5] * py + world[9] * pz + world[13]);
                    pos.add(world[2] * px + world[6] * py + world[10] * pz + world[14]);
                }
                vertexCount += vcount;
                int color = materialColor(prim.get("material"));
                if (prim.get("indices") != null) {
                    int[] indices = readIndices((int) num(prim.get("indices"), -1));
                    for (int i = 0; i + 2 < indices.length; i += 3) {
                        int a = indices[i], b = indices[i + 1], cc = indices[i + 2];
                        if (a < 0 || b < 0 || cc < 0 || a >= vcount || b >= vcount || cc >= vcount) continue;
                        idx.add(base + a); idx.add(base + b); idx.add(base + cc);
                        triColor.add(color); triangles++;
                    }
                } else {
                    for (int i = 0; i + 2 < vcount; i += 3) {
                        idx.add(base + i); idx.add(base + i + 1); idx.add(base + i + 2);
                        triColor.add(color); triangles++;
                    }
                }
            }
        }

        int materialColor(Object matObj) {
            int fallback = 0xFF8FB8D8;
            if (matObj == null) return fallback;
            List<Object> mats = arr(root.get("materials"));
            int mi = (int) num(matObj, -1);
            if (mi < 0 || mi >= mats.size()) return fallback;
            Map<String, Object> mat = obj(mats.get(mi));
            if (mat == null) return fallback;
            Map<String, Object> pbr = obj(mat.get("pbrMetallicRoughness"));
            if (pbr == null) return fallback;
            List<Object> bc = arr(pbr.get("baseColorFactor"));
            if (bc.size() < 3) return fallback;
            int r = clamp255(num(bc.get(0), 1)), g = clamp255(num(bc.get(1), 1)),
                b = clamp255(num(bc.get(2), 1));
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }

        // accessor -> raw byte range info
        int[] accessorInfo(int accessorIdx) throws Exception {
            List<Object> accessors = arr(root.get("accessors"));
            if (accessorIdx < 0 || accessorIdx >= accessors.size())
                throw new Exception("bad accessor index " + accessorIdx);
            Map<String, Object> acc = obj(accessors.get(accessorIdx));
            if (acc == null) throw new Exception("bad accessor " + accessorIdx);
            int compType = (int) num(acc.get("componentType"), 0);
            int count = (int) num(acc.get("count"), 0);
            int accOff = (int) num(acc.get("byteOffset"), 0);
            int bvIdx = (int) num(acc.get("bufferView"), -1);
            if (bvIdx < 0) throw new Exception("accessor without bufferView (sparse not supported)");
            List<Object> bvs = arr(root.get("bufferViews"));
            if (bvIdx >= bvs.size()) throw new Exception("bad bufferView index " + bvIdx);
            Map<String, Object> bv = obj(bvs.get(bvIdx));
            if (bv == null) throw new Exception("bad bufferView " + bvIdx);
            if ((int) num(bv.get("buffer"), 0) != 0)
                throw new Exception("only the GLB binary buffer (buffer 0) is supported");
            int bvOff = (int) num(bv.get("byteOffset"), 0);
            int stride = (int) num(bv.get("byteStride"), 0);
            return new int[]{compType, count, bvOff + accOff, stride};
        }

        float[] readVec3(int accessorIdx) throws Exception {
            int[] info = accessorInfo(accessorIdx);
            if (info[0] != 5126)
                throw new Exception("POSITION must be float32 (componentType 5126), got " + info[0]);
            int count = info[1], base = info[2];
            int stride = info[3] > 0 ? info[3] : 12;
            float[] out = new float[count * 3];
            for (int i = 0; i < count; i++) {
                int o = base + i * stride;
                if (o + 12 > bin.length) throw new Exception("POSITION data runs past end of GLB buffer");
                out[i * 3] = f32(bin, o);
                out[i * 3 + 1] = f32(bin, o + 4);
                out[i * 3 + 2] = f32(bin, o + 8);
            }
            return out;
        }

        int[] readIndices(int accessorIdx) throws Exception {
            int[] info = accessorInfo(accessorIdx);
            int count = info[1], base = info[2];
            int compSize = info[0] == 5125 ? 4 : info[0] == 5123 ? 2 : info[0] == 5121 ? 1 : 0;
            if (compSize == 0)
                throw new Exception("unsupported index type " + info[0] + " (need uint8/16/32)");
            int stride = info[3] > 0 ? info[3] : compSize;
            int[] out = new int[count];
            for (int i = 0; i < count; i++) {
                int o = base + i * stride;
                if (o + compSize > bin.length) throw new Exception("index data runs past end of GLB buffer");
                out[i] = compSize == 4 ? u32(bin, o)
                       : compSize == 2 ? (bin[o] & 0xFF) | ((bin[o + 1] & 0xFF) << 8)
                       : bin[o] & 0xFF;
            }
            return out;
        }
    }

    // ---------------- small helpers ----------------
    static int u32(byte[] b, int o) {
        return (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8)
             | ((b[o + 2] & 0xFF) << 16) | ((b[o + 3] & 0xFF) << 24);
    }
    static float f32(byte[] b, int o) { return Float.intBitsToFloat(u32(b, o)); }
    static int clamp255(double v) {
        int i = (int) Math.round(v * 255);
        return i < 0 ? 0 : i > 255 ? 255 : i;
    }
    @SuppressWarnings("unchecked")
    static Map<String, Object> obj(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : null;
    }
    @SuppressWarnings("unchecked")
    static List<Object> arr(Object o) {
        return o instanceof List ? (List<Object>) o : new ArrayList<Object>();
    }
    static double num(Object o, double dflt) {
        return o instanceof Number ? ((Number) o).doubleValue() : dflt;
    }
    static float[] vec(Object o, float dx, float dy, float dz) {
        List<Object> a = arr(o);
        return new float[]{
            a.size() > 0 ? (float) num(a.get(0), dx) : dx,
            a.size() > 1 ? (float) num(a.get(1), dy) : dy,
            a.size() > 2 ? (float) num(a.get(2), dz) : dz};
    }
    static float[] vec4(Object o) {
        List<Object> a = arr(o);
        if (a.size() < 4) return new float[]{0, 0, 0, 1};
        return new float[]{(float) num(a.get(0), 0), (float) num(a.get(1), 0),
                           (float) num(a.get(2), 0), (float) num(a.get(3), 1)};
    }
    static float[] identity() {
        float[] m = new float[16];
        m[0] = m[5] = m[10] = m[15] = 1;
        return m;
    }
    static float[] multiply(float[] a, float[] b) { // column-major a*b
        float[] out = new float[16];
        for (int col = 0; col < 4; col++)
            for (int row = 0; row < 4; row++) {
                float sum = 0;
                for (int k = 0; k < 4; k++) sum += a[k * 4 + row] * b[col * 4 + k];
                out[col * 4 + row] = sum;
            }
        return out;
    }

    // ---------------- minimal JSON parser ----------------
    static class Json {
        final String s; int i;
        Json(String s) { this.s = s; }
        Object parseValue() throws Exception {
            skip();
            if (i >= s.length()) throw new Exception("empty GLB JSON");
            char c = s.charAt(i);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't') { expect("true"); return Boolean.TRUE; }
            if (c == 'f') { expect("false"); return Boolean.FALSE; }
            if (c == 'n') { expect("null"); return null; }
            return parseNumber();
        }
        void skip() { while (i < s.length() && s.charAt(i) <= ' ') i++; }
        void expect(String lit) throws Exception {
            if (!s.startsWith(lit, i)) throw new Exception("bad GLB JSON at " + i);
            i += lit.length();
        }
        Map<String, Object> parseObject() throws Exception {
            Map<String, Object> m = new HashMap<String, Object>();
            i++; skip();
            if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
            while (true) {
                skip();
                String key = parseString();
                skip();
                if (i >= s.length() || s.charAt(i) != ':') throw new Exception("bad GLB JSON object");
                i++;
                m.put(key, parseValue());
                skip();
                if (i < s.length() && s.charAt(i) == ',') { i++; continue; }
                if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
                throw new Exception("bad GLB JSON object ending");
            }
        }
        List<Object> parseArray() throws Exception {
            List<Object> a = new ArrayList<Object>();
            i++; skip();
            if (i < s.length() && s.charAt(i) == ']') { i++; return a; }
            while (true) {
                a.add(parseValue());
                skip();
                if (i < s.length() && s.charAt(i) == ',') { i++; continue; }
                if (i < s.length() && s.charAt(i) == ']') { i++; return a; }
                throw new Exception("bad GLB JSON array ending");
            }
        }
        String parseString() throws Exception {
            if (i >= s.length() || s.charAt(i) != '"') throw new Exception("bad GLB JSON string");
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\' && i < s.length()) {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case 'r': sb.append('\r'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'u':
                            if (i + 4 <= s.length()) {
                                sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                                i += 4;
                            }
                            break;
                        default: sb.append(e); break;
                    }
                } else sb.append(c);
            }
            throw new Exception("unterminated GLB JSON string");
        }
        Double parseNumber() throws Exception {
            int start = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            if (start == i) throw new Exception("bad GLB JSON value at " + i);
            return Double.valueOf(s.substring(start, i));
        }
    }
}
