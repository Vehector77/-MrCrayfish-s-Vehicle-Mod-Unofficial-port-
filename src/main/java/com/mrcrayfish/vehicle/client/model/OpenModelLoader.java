package com.mrcrayfish.vehicle.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedElementsHelper;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import org.joml.Vector3f;

@EventBusSubscriber(value = Dist.CLIENT)
public class OpenModelLoader implements UnbakedModelLoader<OpenModelLoader.OpenUnbakedModel> {
    public static final OpenModelLoader INSTANCE = new OpenModelLoader();

    @SubscribeEvent
    public static void onRegisterLoaders(ModelEvent.RegisterLoaders event) {
        event.register(Identifier.fromNamespaceAndPath("vehicle", "open_model"), INSTANCE);
    }

    @Override
    public OpenUnbakedModel read(JsonObject jsonObject, JsonDeserializationContext context) throws JsonParseException {
        StandardModelParameters parameters = StandardModelParameters.parse(jsonObject, context);
        List<CuboidModelElement> elements = new ArrayList<>();
        String arrayKey = jsonObject.has("components") ? "components" : (jsonObject.has("elements") ? "elements" : null);
        if (arrayKey != null) {
            for (JsonElement el : GsonHelper.getAsJsonArray(jsonObject, arrayKey)) {
                elements.add(parseElement(el.getAsJsonObject(), context));
            }
        }
        return new OpenUnbakedModel(parameters, elements);
    }

    private static CuboidModelElement parseElement(JsonObject obj, JsonDeserializationContext context) {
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
                CuboidFace face = context.deserialize(entry.getValue(), CuboidFace.class);
                faces.put(dir, face);
            }
        }
        boolean shade = GsonHelper.getAsBoolean(obj, "shade", true);
        int lightEmission = GsonHelper.getAsInt(obj, "light_emission", 0);
        return new CuboidModelElement(from, to, faces, rotation, shade, lightEmission);
    }

    private static Vector3f readVec3(JsonArray arr) {
        return new Vector3f(arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat());
    }

    public static class OpenUnbakedModel extends AbstractUnbakedModel {
        private final UnbakedGeometry geometry;

        public OpenUnbakedModel(StandardModelParameters parameters, List<CuboidModelElement> elements) {
            super(parameters);
            this.geometry = (TextureSlots textureSlots, ModelBaker baker, ModelState modelState, ModelDebugName debugName) -> {
                QuadCollection.Builder builder = new QuadCollection.Builder();
                UnbakedElementsHelper.bakeElements(baker, builder, elements, slot -> baker.materials().resolveSlot(textureSlots, slot, debugName), modelState);
                return builder.build();
            };
        }

        @Override
        public UnbakedGeometry geometry() {
            return this.geometry;
        }
    }
}
