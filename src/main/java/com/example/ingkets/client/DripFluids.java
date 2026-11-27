package com.example.ingkets.client;

import com.example.ingkets.IngketsMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.io.Reader;
import java.util.HashSet;
import java.util.Set;

/**
 * Client-side set of fluids whose ingkets should use the drip model.
 * Rebuilt on every resource reload:
 *  1. a fluid is "drip" if its bucket's item model inherits from forge:item/bucket_drip;
 *  2. every pack's assets/ingkets/drip_fluids.json can then force fluids with
 *     {"drip": ["mod:fluid"], "no_drip": ["mod:fluid"]}.
 */
public class DripFluids extends SimplePreparableReloadListener<Set<ResourceLocation>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation BUCKET_DRIP = new ResourceLocation("forge", "item/bucket_drip");
    private static final ResourceLocation OVERRIDES = new ResourceLocation(IngketsMod.MOD_ID, "drip_fluids.json");
    private static final int MAX_DEPTH = 16;

    private static volatile Set<ResourceLocation> drip = Set.of();
    private static volatile int generation = 0;

    /** Bumped on every reload; lets callers invalidate anything derived from the drip set. */
    public static int generation() {
        return generation;
    }

    public static boolean isDrip(Fluid fluid) {
        ResourceLocation key = ForgeRegistries.FLUIDS.getKey(fluid);
        return key != null && drip.contains(key);
    }

    @Override
    protected Set<ResourceLocation> prepare(ResourceManager rm, ProfilerFiller profiler) {
        Set<ResourceLocation> result = new HashSet<>();
        for (Fluid fluid : ForgeRegistries.FLUIDS) {
            if (fluid == Fluids.EMPTY) continue;
            Item bucket = fluid.getBucket();
            ResourceLocation fluidKey = ForgeRegistries.FLUIDS.getKey(fluid);
            ResourceLocation itemKey = ForgeRegistries.ITEMS.getKey(bucket);
            if (fluidKey == null || itemKey == null || itemKey.getPath().equals("air")) continue;
            if (inheritsBucketDrip(rm, new ResourceLocation(itemKey.getNamespace(), "item/" + itemKey.getPath()))) {
                result.add(fluidKey);
            }
        }
        LOGGER.info("Detected {} drip-bucket fluids: {}", result.size(), result);

        for (Resource res : rm.getResourceStack(OVERRIDES)) {
            try (Reader reader = res.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                apply(json, "drip", result, true);
                apply(json, "no_drip", result, false);
            } catch (Exception e) {
                LOGGER.error("Failed to read {} from pack {}", OVERRIDES, res.sourcePackId(), e);
            }
        }
        return result;
    }

    private static void apply(JsonObject json, String key, Set<ResourceLocation> set, boolean add) {
        if (!json.has(key)) return;
        JsonArray arr = json.getAsJsonArray(key);
        for (JsonElement e : arr) {
            ResourceLocation id = ResourceLocation.tryParse(e.getAsString());
            if (id == null) continue;
            if (add) set.add(id); else set.remove(id);
        }
    }

    private static boolean inheritsBucketDrip(ResourceManager rm, ResourceLocation model) {
        for (int i = 0; i < MAX_DEPTH; i++) {
            if (model.equals(BUCKET_DRIP)) return true;
            ResourceLocation file = new ResourceLocation(model.getNamespace(), "models/" + model.getPath() + ".json");
            var res = rm.getResource(file);
            if (res.isEmpty()) return false;
            try (Reader reader = res.get().openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (!json.has("parent")) return false;
                ResourceLocation parent = ResourceLocation.tryParse(json.get("parent").getAsString());
                if (parent == null) return false;
                model = parent;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    @Override
    protected void apply(Set<ResourceLocation> prepared, ResourceManager rm, ProfilerFiller profiler) {
        drip = Set.copyOf(prepared);
        generation++;
    }
}
