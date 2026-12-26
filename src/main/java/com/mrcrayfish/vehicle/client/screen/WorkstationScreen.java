package com.mrcrayfish.vehicle.client.screen;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.vehicle.Config;
import com.mrcrayfish.vehicle.client.render.AbstractLandVehicleRenderer;
import com.mrcrayfish.vehicle.client.render.AbstractPoweredRenderer;
import com.mrcrayfish.vehicle.client.render.AbstractVehicleRenderer;
import com.mrcrayfish.vehicle.client.render.CachedVehicle;
import com.mrcrayfish.vehicle.client.screen.CheckBox;
import com.mrcrayfish.vehicle.common.entity.PartPosition;
import com.mrcrayfish.vehicle.crafting.WorkstationIngredient;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipe;
import com.mrcrayfish.vehicle.crafting.WorkstationRecipes;
import com.mrcrayfish.vehicle.entity.EngineType;
import com.mrcrayfish.vehicle.entity.IEngineType;
import com.mrcrayfish.vehicle.entity.VehicleEntity;
import com.mrcrayfish.vehicle.entity.VehicleProperties;
import com.mrcrayfish.vehicle.init.ModRecipeTypes;
import com.mrcrayfish.vehicle.inventory.container.WorkstationContainer;
import com.mrcrayfish.vehicle.item.EngineItem;
import com.mrcrayfish.vehicle.item.WheelItem;
import com.mrcrayfish.vehicle.network.PacketHandler;
import com.mrcrayfish.vehicle.network.message.MessageCraftVehicle;
import com.mrcrayfish.vehicle.tileentity.WorkstationTileEntity;
import com.mrcrayfish.vehicle.util.CommonUtils;
import com.mrcrayfish.vehicle.util.InventoryUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public class WorkstationScreen
extends AbstractContainerScreen<WorkstationContainer> {
    private static final Identifier GUI = Identifier.parse((String)"vehicle:textures/gui/workstation.png");
    private static CachedVehicle cachedVehicle;
    private static CachedVehicle prevCachedVehicle;
    private static int currentVehicle;
    private static boolean showRemaining;
    private final List<EntityType<?>> vehicleTypes;
    private final List<MaterialItem> materials;
    private List<MaterialItem> filteredMaterials;
    private final Inventory playerInventory;
    private final WorkstationTileEntity workstation;
    private Button btnCraft;
    private CheckBox checkBoxMaterials;
    private boolean validEngine;
    private boolean transitioning;
    private int vehicleScale = 30;
    private int prevVehicleScale = 30;

    public WorkstationScreen(WorkstationContainer container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, 256, 184);
        this.playerInventory = playerInventory;
        this.workstation = container.getTileEntity();
        this.inventoryLabelY = this.imageHeight - 93;
        this.materials = new ArrayList<MaterialItem>();
        this.vehicleTypes = this.getVehicleTypes(playerInventory.player.level());
        this.vehicleTypes.sort(Comparator.comparing(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()));
    }

    private List<EntityType<?>> getVehicleTypes(Level world) {
        List<EntityType<?>> result = com.mrcrayfish.vehicle.client.ClientRecipes.getWorkstationRecipes().stream()
                .map(WorkstationRecipe::getVehicle)
                .filter(entityType -> {
                    Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
                    if (key == null) {
                        return false;
                    }
                    List<?> disabled = (List<?>)Config.SERVER.disabledVehicles.get();
                    return disabled == null || !disabled.contains(key.toString());
                })
                .distinct()
                .collect(Collectors.toList());
        if (result.isEmpty()) {
            result = com.mrcrayfish.vehicle.common.VehicleRegistry.getRegisteredVehicleTypes().stream().map(net.neoforged.neoforge.registries.DeferredHolder::get).collect(Collectors.toList());
        }
        return result.stream().filter(type -> {
            try {
                return VehicleProperties.get(type) != null && com.mrcrayfish.vehicle.client.render.VehicleRenderRegistry.getRenderer(type) != null;
            } catch (Exception e) {
                return false;
            }
        }).collect(Collectors.toList());
    }

    public void init() {
        super.init();
        if (this.vehicleTypes.isEmpty()) {
            this.btnCraft = this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"gui.vehicle.craft"), button -> {}).bounds(this.leftPos + 172, this.topPos + 6, 97, 20).build());
            this.btnCraft.active = false;
            this.checkBoxMaterials = this.addRenderableWidget(new CheckBox(this.leftPos + 172, this.topPos + 51, (Component)Component.translatable((String)"gui.vehicle.show_remaining")));
            this.checkBoxMaterials.setToggled(showRemaining);
            cachedVehicle = null;
            prevCachedVehicle = null;
            return;
        }

        if (currentVehicle < 0 || currentVehicle >= this.vehicleTypes.size()) {
            currentVehicle = 0;
        }

        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"<"), button -> {
            if (!this.vehicleTypes.isEmpty()) {
                this.loadVehicle(Math.floorMod(currentVehicle - 1, this.vehicleTypes.size()));
                Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
            }
        }).bounds(this.leftPos + 9, this.topPos + 18, 15, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)">"), button -> {
            if (!this.vehicleTypes.isEmpty()) {
                this.loadVehicle(Math.floorMod(currentVehicle + 1, this.vehicleTypes.size()));
                Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((Holder)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
            }
        }).bounds(this.leftPos + 153, this.topPos + 18, 15, 20).build());
        this.btnCraft = this.addRenderableWidget(Button.builder((Component)Component.translatable((String)"gui.vehicle.craft"), button -> {
            if (currentVehicle >= 0 && currentVehicle < this.vehicleTypes.size()) {
                Identifier registryName = BuiltInRegistries.ENTITY_TYPE.getKey(this.vehicleTypes.get(currentVehicle));
                Objects.requireNonNull(registryName, "Vehicle registry name must not be null!");
                PacketHandler.sendToServer(new MessageCraftVehicle(registryName.toString(), this.workstation.getBlockPos()));
            }
        }).bounds(this.leftPos + 172, this.topPos + 6, 97, 20).build());
        this.btnCraft.active = false;
        this.checkBoxMaterials = this.addRenderableWidget(new CheckBox(this.leftPos + 172, this.topPos + 51, (Component)Component.translatable((String)"gui.vehicle.show_remaining")));
        this.checkBoxMaterials.setToggled(showRemaining);
        this.loadVehicle(currentVehicle);
    }

    public void containerTick() {
        super.containerTick();
        this.validEngine = true;
        for (MaterialItem materialItem : this.materials) {
            materialItem.tick();
        }
        if (cachedVehicle == null) {
            this.btnCraft.active = false;
            return;
        }
        boolean canCraft = true;
        for (MaterialItem material : this.materials) {
            if (material.isEnabled()) continue;
            canCraft = false;
            break;
        }
        if (cachedVehicle.getRenderer() instanceof AbstractPoweredRenderer) {
            AbstractPoweredRenderer abstractPoweredRenderer = (AbstractPoweredRenderer)cachedVehicle.getRenderer();
            VehicleProperties properties = cachedVehicle.getProperties();
            if (properties.getEngineType() != EngineType.NONE) {
                ItemStack engine = this.workstation.getItem(1);
                if (!engine.isEmpty() && engine.getItem() instanceof EngineItem) {
                    EngineItem engineItem = (EngineItem)engine.getItem();
                    IEngineType engineType = engineItem.getEngineType();
                    if (properties.getEngineType() == engineType) {
                        abstractPoweredRenderer.setEngineStack(engine);
                    } else {
                        canCraft = false;
                        this.validEngine = false;
                        abstractPoweredRenderer.setEngineStack(ItemStack.EMPTY);
                    }
                } else {
                    canCraft = false;
                    this.validEngine = false;
                    abstractPoweredRenderer.setEngineStack(ItemStack.EMPTY);
                }
            }
            if (cachedVehicle.getProperties().canChangeWheels()) {
                ItemStack wheels = this.workstation.getItem(2);
                if (!wheels.isEmpty() && wheels.getItem() instanceof WheelItem) {
                    abstractPoweredRenderer.setWheelStack(wheels);
                } else {
                    abstractPoweredRenderer.setWheelStack(ItemStack.EMPTY);
                    canCraft = false;
                }
            }
        }
        this.btnCraft.active = canCraft;
        this.prevVehicleScale = this.vehicleScale;
        if (this.transitioning) {
            if (this.vehicleScale > 0) {
                this.vehicleScale = Math.max(0, this.vehicleScale - 6);
            } else {
                this.transitioning = false;
            }
        } else if (this.vehicleScale < 30) {
            this.vehicleScale = Math.min(30, this.vehicleScale + 6);
        }
        this.updateVehicleColor();
    }

    private void updateVehicleColor() {
        if (cachedVehicle == null) return;
        if (cachedVehicle.getProperties().isColored()) {
            AbstractVehicleRenderer<?> renderer = cachedVehicle.getRenderer();
            ItemStack dyeStack = this.workstation.getItem(0);
            net.minecraft.world.item.DyeColor dyeColor = dyeStack.get(net.minecraft.core.component.DataComponents.DYE);
            if (dyeColor != null) {
                renderer.setColor(dyeColor.getTextureDiffuseColor());
            } else {
                renderer.setColor(VehicleEntity.DYE_TO_COLOR[0]);
            }
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean isDoubleClick) {
        boolean result = super.mouseClicked(event, isDoubleClick);
        showRemaining = this.checkBoxMaterials.isToggled();
        return result;
    }

    private void loadVehicle(int index) {
        if (this.vehicleTypes.isEmpty() || index < 0 || index >= this.vehicleTypes.size()) {
            cachedVehicle = null;
            return;
        }
        prevCachedVehicle = cachedVehicle;
        try {
            cachedVehicle = new CachedVehicle(this.vehicleTypes.get(index));
        } catch (Exception e) {
            com.mrcrayfish.vehicle.VehicleMod.LOGGER.error("Failed to load cached vehicle for index {}: {}", index, e.getMessage());
            cachedVehicle = null;
            return;
        }
        currentVehicle = index;
        if (cachedVehicle.getProperties() == null) {
            cachedVehicle = null;
            return;
        }
        AbstractVehicleRenderer<?> renderer = cachedVehicle.getRenderer();
        if (renderer instanceof AbstractLandVehicleRenderer) {
            ((AbstractLandVehicleRenderer)renderer).setEngineStack(ItemStack.EMPTY);
            ((AbstractLandVehicleRenderer)renderer).setWheelStack(ItemStack.EMPTY);
        }
        this.materials.clear();
        WorkstationRecipe recipe = com.mrcrayfish.vehicle.client.ClientRecipes.getWorkstationRecipe(cachedVehicle.getType());
        if (recipe != null) {
            for (int i = 0; i < recipe.getMaterials().size(); ++i) {
                MaterialItem item = new MaterialItem((WorkstationIngredient)recipe.getMaterials().get(i));
                item.updateEnabledState();
                this.materials.add(item);
            }
        }
        if (((Boolean)Config.CLIENT.workstationAnimation.get()).booleanValue() && prevCachedVehicle != null && prevCachedVehicle.getType() != cachedVehicle.getType()) {
            this.transitioning = true;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(matrixStack, mouseX, mouseY, partialTicks);
        this.extractTooltip(matrixStack, mouseX, mouseY);
        if (cachedVehicle == null) {
            return;
        }
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        for (int i = 0; i < this.filteredMaterials.size(); ++i) {
            MaterialItem materialItem;
            int itemX = startX + 172;
            int itemY = startY + i * 19 + 63;
            if (!CommonUtils.isMouseWithin(mouseX, mouseY, itemX, itemY, 80, 19) || (materialItem = this.filteredMaterials.get(i)) == MaterialItem.EMPTY) continue;
            matrixStack.setTooltipForNextFrame(this.font, materialItem.getDisplayStack(), mouseX, mouseY);
        }
        VehicleProperties properties = cachedVehicle.getProperties();
        if (properties.isColored()) {
            this.drawSlotTooltip(matrixStack, Lists.newArrayList(new Component[]{Component.translatable((String)"vehicle.tooltip.optional").withStyle(ChatFormatting.AQUA), Component.translatable((String)"vehicle.tooltip.paint_color").withStyle(ChatFormatting.GRAY)}), startX, startY, 172, 29, mouseX, mouseY, 0);
        } else {
            this.drawSlotTooltip(matrixStack, Lists.newArrayList(new Component[]{Component.translatable((String)"vehicle.tooltip.paint_color"), Component.translatable((String)"vehicle.tooltip.not_applicable").withStyle(ChatFormatting.GRAY)}), startX, startY, 172, 29, mouseX, mouseY, 0);
        }
        if (properties.getEngineType() != EngineType.NONE) {
            Component engineName = properties.getEngineType().getEngineName();
            this.drawSlotTooltip(matrixStack, Lists.newArrayList(new Component[]{Component.translatable((String)"vehicle.tooltip.required").withStyle(ChatFormatting.RED), engineName}), startX, startY, 192, 29, mouseX, mouseY, 1);
        } else {
            this.drawSlotTooltip(matrixStack, Lists.newArrayList(new Component[]{Component.translatable((String)"vehicle.tooltip.engine"), Component.translatable((String)"vehicle.tooltip.not_applicable").withStyle(ChatFormatting.GRAY)}), startX, startY, 192, 29, mouseX, mouseY, 1);
        }
        if (properties.canChangeWheels()) {
            this.drawSlotTooltip(matrixStack, Lists.newArrayList(new Component[]{Component.translatable((String)"vehicle.tooltip.required").withStyle(ChatFormatting.RED), Component.translatable((String)"vehicle.tooltip.wheels")}), startX, startY, 212, 29, mouseX, mouseY, 2);
        } else {
            this.drawSlotTooltip(matrixStack, Lists.newArrayList(new Component[]{Component.translatable((String)"vehicle.tooltip.wheels"), Component.translatable((String)"vehicle.tooltip.not_applicable").withStyle(ChatFormatting.GRAY)}), startX, startY, 212, 29, mouseX, mouseY, 2);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(matrixStack, mouseX, mouseY, partialTicks);
        partialTicks = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX, startY, 0, 0, 173, 184, 256, 256);
        for (int dx = 0; dx < 78; dx++) {
            matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 173 + dx, startY, 173, 0, 1, 184, 256, 256);
        }
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 251, startY, 174, 0, 24, 184, 256, 256);
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 256, startY + 64, 12, 241, 12, 15, 256, 256);
        if (cachedVehicle == null) {
            return;
        }
        VehicleProperties properties = cachedVehicle.getProperties();
        if (properties == null) {
            return;
        }
        this.drawSlot(matrixStack, startX, startY, 172, 29, 164, 184, 0, false, properties.isColored());
        boolean needsEngine = properties.getEngineType() != EngineType.NONE;
        this.drawSlot(matrixStack, startX, startY, 192, 29, 164, 200, 1, !this.validEngine, needsEngine);
        boolean needsWheels = properties.canChangeWheels();
        this.drawSlot(matrixStack, startX, startY, 212, 29, 164, 216, 2, needsWheels && this.workstation.getItem(2).isEmpty(), needsWheels);
        matrixStack.centeredText(this.font, cachedVehicle.getType().getDescription(), startX + 88, startY + 22, Color.WHITE.getRGB());
        this.filteredMaterials = this.getMaterials();
        for (int i = 0; i < this.filteredMaterials.size(); ++i) {
            MaterialItem materialItem = this.filteredMaterials.get(i);
            ItemStack stack = materialItem.getDisplayStack();
            if (stack.isEmpty()) continue;
            Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
            if (materialItem.isEnabled()) {
                matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 172, startY + i * 19 + 63, 0, 184, 80, 19, 256, 256);
            } else {
                matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + 172, startY + i * 19 + 63, 0, 222, 80, 19, 256, 256);
            }
            Object name = stack.getHoverName().getString();
            if (this.font.width((String)name) > 55) {
                name = this.font.plainSubstrByWidth(stack.getHoverName().getString(), 50).trim() + "...";
            }
            matrixStack.text(this.font, (String)name, startX + 172 + 22, startY + i * 19 + 6 + 63, Color.WHITE.getRGB());
            matrixStack.item(stack, startX + 172 + 2, startY + i * 19 + 1 + 63);
            if (this.checkBoxMaterials.isToggled()) {
                int count = InventoryUtil.getItemStackAmount((Player)this.minecraft.player, stack);
                stack = stack.copy();
                stack.setCount(stack.getCount() - count);
            }
            matrixStack.itemDecorations(this.font, stack, startX + 172 + 2, startY + i * 19 + 1 + 63, null);
        }
        this.drawVehicle(matrixStack, startX + 88, startY + 90, partialTicks);
    }

    private final java.util.Map<net.minecraft.world.entity.EntityType<?>, VehicleEntity> previewEntities = new java.util.HashMap<>();

    private void drawVehicle(GuiGraphicsExtractor guiGraphics, int x, int y, float partialTicks) {
        if (cachedVehicle == null || Minecraft.getInstance().level == null) {
            return;
        }
        CachedVehicle transitionVehicle = this.transitioning ? prevCachedVehicle : cachedVehicle;
        if (transitionVehicle == null) {
            return;
        }
        VehicleEntity preview = this.previewEntities.computeIfAbsent(transitionVehicle.getType(), t -> {
            net.minecraft.world.entity.Entity e = t.create(Minecraft.getInstance().level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            return e instanceof VehicleEntity ve ? ve : null;
        });
        if (preview == null) {
            return;
        }
        if (preview.getProperties().isColored()) {
            net.minecraft.world.item.DyeColor dyeColor = this.workstation.getItem(0).get(net.minecraft.core.component.DataComponents.DYE);
            preview.setColor(dyeColor != null ? dyeColor.getTextureDiffuseColor() : VehicleEntity.DYE_TO_COLOR[0]);
        }
        if (preview instanceof com.mrcrayfish.vehicle.entity.PoweredVehicleEntity poweredPreview) {
            VehicleProperties props = preview.getProperties();
            ItemStack engine = this.workstation.getItem(1);
            if (props.getEngineType() != EngineType.NONE && !engine.isEmpty() && engine.getItem() instanceof EngineItem engineItem && engineItem.getEngineType() == props.getEngineType()) {
                poweredPreview.setEngineStack(engine);
            } else {
                poweredPreview.setEngineStack(ItemStack.EMPTY);
            }
            ItemStack wheels = this.workstation.getItem(2);
            if (props.canChangeWheels() && !wheels.isEmpty() && wheels.getItem() instanceof WheelItem) {
                poweredPreview.setWheelStack(wheels);
            } else {
                poweredPreview.setWheelStack(ItemStack.EMPTY);
            }
        }
        float scale = (float)this.prevVehicleScale + (float)(this.vehicleScale - this.prevVehicleScale) * partialTicks;
        Quaternionf quaternion = Axis.XP.rotationDegrees(175.0f);
        Quaternionf quaternion1 = Axis.YP.rotationDegrees(-((float)this.minecraft.player.tickCount + partialTicks));
        quaternion.mul((Quaternionfc)quaternion1);
        PartPosition position = transitionVehicle.getProperties().getDisplayPosition();
        int startX = (this.width - this.imageWidth) / 2;
        int startY = (this.height - this.imageHeight) / 2;
        var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        var entityState = dispatcher.extractEntity(preview, partialTicks);
        entityState.shadowRadius = 0.0f;
        entityState.nameTag = null;
        float renderScale = Math.max(1.0f, scale * (float)position.getScale());
        float yOffset = Math.min(0.75f, 16.0f / renderScale);
        guiGraphics.entity(entityState, renderScale, new org.joml.Vector3f((float)position.getX(), (float)position.getY() + yOffset, (float)position.getZ()), quaternion, null, startX + 8, startY + 18, startX + 168, startY + 114);
    }

    private void drawSlot(GuiGraphicsExtractor matrixStack, int startX, int startY, int x, int y, int iconX, int iconY, int slot, boolean required, boolean applicable) {
        int textureOffset = required ? 18 : 0;
        matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + x, startY + y, 198, 20 + textureOffset, 18, 18, 256, 256);
        if (this.workstation.getItem(slot).isEmpty()) {
            if (applicable) {
                matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + x + 1, startY + y + 1, iconX + (required ? 16 : 0), iconY, 16, 16, 256, 256);
            } else {
                matrixStack.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, GUI, startX + x + 1, startY + y + 1, iconX + (required ? 16 : 0), 232, 16, 16, 256, 256);
            }
        }
    }

    private void drawSlotTooltip(GuiGraphicsExtractor matrixStack, List<Component> text, int startX, int startY, int x, int y, int mouseX, int mouseY, int slot) {
        if (this.workstation.getItem(slot).isEmpty() && CommonUtils.isMouseWithin(mouseX, mouseY, startX + x, startY + y, 18, 18)) {
            matrixStack.setTooltipForNextFrame(this.font, Lists.transform(text, Component::getVisualOrderText), mouseX, mouseY);
        }
    }

    private List<MaterialItem> getMaterials() {
        NonNullList materials = NonNullList.withSize((int)7, (Object)MaterialItem.EMPTY);
        List filteredMaterials = this.materials.stream().filter(materialItem -> this.checkBoxMaterials.isToggled() ? !materialItem.isEnabled() : materialItem != MaterialItem.EMPTY).collect(Collectors.toList());
        for (int i = 0; i < filteredMaterials.size() && i < materials.size(); ++i) {
            materials.set(i, (MaterialItem)filteredMaterials.get(i));
        }
        return materials;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor matrixStack, int mouseX, int mouseY) {
        matrixStack.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        matrixStack.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
    }

    static {
        currentVehicle = 0;
        showRemaining = false;
    }

    public static class MaterialItem {
        public static final MaterialItem EMPTY = new MaterialItem();
        private long lastTime = System.currentTimeMillis();
        private int displayIndex;
        private boolean enabled = false;
        private WorkstationIngredient ingredient = null;
        private final List<ItemStack> displayStacks = new ArrayList<ItemStack>();

        public MaterialItem() {
        }

        public MaterialItem(WorkstationIngredient ingredient) {
            this.ingredient = ingredient;
            Stream.of(ingredient.getItems()).forEach(stack -> {
                ItemStack displayStack = stack.copy();
                displayStack.setCount(ingredient.getCount());
                this.displayStacks.add(displayStack);
            });
        }

        public WorkstationIngredient getIngredient() {
            return this.ingredient;
        }

        public void tick() {
            if (this.ingredient == null) {
                return;
            }
            this.updateEnabledState();
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastTime >= 1000L) {
                this.displayIndex = (this.displayIndex + 1) % this.displayStacks.size();
                this.lastTime = currentTime;
            }
        }

        public ItemStack getDisplayStack() {
            return this.ingredient != null ? this.displayStacks.get(this.displayIndex) : ItemStack.EMPTY;
        }

        public void updateEnabledState() {
            if (this.ingredient != null) {
                this.enabled = InventoryUtil.hasWorkstationIngredient((Player)Minecraft.getInstance().player, this.ingredient);
            }
        }

        public boolean isEnabled() {
            return this.ingredient == null || this.enabled;
        }
    }
}

