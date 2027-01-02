package com.mrcrayfish.vehicle.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.math.Quadrant;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import org.joml.Vector3f;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OpenModelLoader {
    public static void register() {
        ModelLoadingPlugin.register(pluginContext -> {
            for (SpecialModels model : SpecialModels.values()) {
                if (model.isSpecialModel()) {
                    pluginContext.addModel(model.getModelKey(), SimpleUnbakedExtraModel.blockStateModel(model.getModelId()));
                }
            }
            pluginContext.modifyModelOnLoad().register((unbakedModel, context) -> {
                Identifier id = context.id();
                if (!"vehicle".equals(id.getNamespace())) {
                    return unbakedModel;
                }
                Identifier fileId = Identifier.fromNamespaceAndPath(id.getNamespace(), "models/" + id.getPath() + ".json");
                Optional<Resource> resOpt = Minecraft.getInstance().getResourceManager().getResource(fileId);
                if (resOpt.isEmpty()) {
                    return unbakedModel;
                }
                try (InputStreamReader reader = new InputStreamReader(resOpt.get().open(), StandardCharsets.UTF_8)) {
                    JsonObject json = GsonHelper.parse(reader);
                    String loader = json.has("loader") ? GsonHelper.getAsString(json, "loader", "") : "";
                    if ("vehicle:open_model".equals(loader) || "framework:open_model".equals(loader)) {
                        return parseOpenModel(json);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Failed to load open_model " + id, e);
                }
                return unbakedModel;
            });
        });
    }

    private static CuboidModel parseOpenModel(JsonObject json) {
        List<CuboidModelElement> elements = new ArrayList<>();
        String arrayKey = json.has("components") ? "components" : (json.has("elements") ? "elements" : null);
        if (arrayKey != null) {
            for (JsonElement el : GsonHelper.getAsJsonArray(json, arrayKey)) {
                elements.add(parseElement(el.getAsJsonObject()));
            }
        }
        json.remove("loader");
        json.remove("components");
        json.remove("elements");
        byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
        CuboidModel base = CuboidModel.fromStream(new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8));
        return new CuboidModel(
            new UnbakedCuboidGeometry(elements),
            base.guiLight(),
            base.ambientOcclusion(),
            base.transforms(),
            base.textureSlots(),
            base.parent()
        );
    }

    private static CuboidModelElement parseElement(JsonObject obj) {
        Vector3f from = readVec3(GsonHelper.getAsJsonArray(obj, "from"));
        Vector3f to = readVec3(GsonHelper.getAsJsonArray(obj, "to"));
        CuboidRotation rotation = null;
        if (obj.has("rotation")) {
            JsonObject rotObj = GsonHelper.getAsJsonObject(obj, "rotation");
            Vector3f origin = readVec3(GsonHelper.getAsJsonArray(rotObj, "origin")).mul(0.0625f);
            Direction.Axis axis = Direction.Axis.byName(GsonHelper.getAsString(rotObj, "axis"));
            float angle = GsonHelper.getAsFloat(rotObj, "angle");
            boolean rescale = GsonHelper.getAsBoolean(rotObj, "rescale", false);
            if (axis != null && angle != 0.0f) {
                rotation = new CuboidRotation(origin, new CuboidRotation.SingleAxisRotation(axis, angle), rescale);
            }
        }
        Map<Direction, CuboidFace> faces = new EnumMap<>(Direction.class);
        JsonObject facesObj = GsonHelper.getAsJsonObject(obj, "faces");
        for (Map.Entry<String, JsonElement> entry : facesObj.entrySet()) {
            Direction dir = Direction.byName(entry.getKey());
            if (dir != null) {
                faces.put(dir, parseFace(entry.getValue().getAsJsonObject()));
            }
        }
        boolean shade = GsonHelper.getAsBoolean(obj, "shade", true);
        int lightEmission = GsonHelper.getAsInt(obj, "light_emission", 0);
        return new CuboidModelElement(from, to, faces, rotation, shade, lightEmission);
    }

    private static CuboidFace parseFace(JsonObject obj) {
        Direction cullface = obj.has("cullface") ? Direction.byName(GsonHelper.getAsString(obj, "cullface")) : null;
        int tintIndex = GsonHelper.getAsInt(obj, "tintindex", -1);
        String texture = GsonHelper.getAsString(obj, "texture");
        CuboidFace.UVs uvs = null;
        if (obj.has("uv")) {
            JsonArray arr = GsonHelper.getAsJsonArray(obj, "uv");
            uvs = new CuboidFace.UVs(
                arr.get(0).getAsFloat(),
                arr.get(1).getAsFloat(),
                arr.get(2).getAsFloat(),
                arr.get(3).getAsFloat()
            );
        }
        Quadrant rotation = Quadrant.parseJson(GsonHelper.getAsInt(obj, "rotation", 0));
        return new CuboidFace(cullface, tintIndex, texture, uvs, rotation);
    }

    private static Vector3f readVec3(JsonArray arr) {
        return new Vector3f(arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat());
    }
}
