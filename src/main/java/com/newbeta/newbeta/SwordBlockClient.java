package com.newbeta.newbeta;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

// Клієнт: відлік утримання ПКМ, прицілу-повзунок із 13 кадрів і приціл активного блоку
@SideOnly(Side.CLIENT)
public class SwordBlockClient {

    private static final int FRAMES = 13;
    private static final int SIZE = 16;               // розмір текстури
    private static final float CROSSHAIR_SCALE = 1.1F; // у скільки разів збільшити приціл

    private static final ResourceLocation[] CHARGE = new ResourceLocation[FRAMES];
    private static final ResourceLocation ACTIVE =
            new ResourceLocation(NewBeta.MODID, "textures/gui/sword_block_active.png");
    // Той самий приціл, що й під час кулдауну удару мечем
    private static final ResourceLocation COOLDOWN =
            new ResourceLocation(NewBeta.MODID, "textures/gui/sword_cooldown_crosshair.png");

    static {
        for (int i = 0; i < FRAMES; i++) {
            CHARGE[i] = new ResourceLocation(NewBeta.MODID,
                    "textures/gui/sword_block_charge_" + i + ".png");
        }
    }

    private static SwordBlockClient instance;

    // ----- Без "смикання" меча при ПКМ по блоку -----
    private static final int EQUIP_GRACE_TICKS = 20; // скільки лишаємо звичайну анімацію діставання
    private Field progressField;
    private Field prevProgressField;
    private boolean reflectionTried;
    private int lastSlot = -1;
    private Item lastItem;
    private int grace;

    private boolean holding;
    private boolean locked;
    private boolean started;
    private long startMs;

    public void init() {
        instance = this;
        FMLCommonHandler.instance().bus().register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // Викликається, коли блок відбив удар: скидаємо стан і вмикаємо кулдаун блоку
    public static void onBlockBroken() {
        SwordBlock.clientBlockCooldownUntil =
                Minecraft.getSystemTime() + SwordBlock.BLOCK_COOLDOWN_MS;

        if (instance == null) return;
        instance.holding = false;
        instance.started = false;
        instance.startMs = Minecraft.getSystemTime();
        SwordBlock.clientPending = false;
        SwordBlock.clientAllow = false;
    }

    private static boolean blockCooling() {
        return Minecraft.getSystemTime() < SwordBlock.clientBlockCooldownUntil;
    }

    private static boolean isSword(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemSword;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        if (player == null || mc.theWorld == null) {
            SwordBlock.clientBlockCooldownUntil = 0L;
            reset();
            return;
        }

        ItemStack held = player.getCurrentEquippedItem();

        // Зміна предмета або слота: даємо звичайну анімацію діставання
        int slot = player.inventory.currentItem;
        Item item = held == null ? null : held.getItem();
        if (slot != lastSlot || item != lastItem) {
            grace = EQUIP_GRACE_TICKS;
            lastSlot = slot;
            lastItem = item;
        } else if (grace > 0) {
            grace--;
        }

        boolean keyDown = isSword(held) && mc.currentScreen == null
                && mc.gameSettings.keyBindUseItem.getIsKeyPressed();

        // ПКМ, натиснуту під час кулдауну (удару або відбитого блоку),
        // блокуємо, поки її не відпустять
        if (keyDown && isSword(held)
                && (SwordCooldown.onCooldown(player) || blockCooling())) {
            locked = true;
        }
        if (!keyDown) {
            locked = false;
        }
        SwordBlock.clientLocked = locked;

        // Якщо блок уже тримався, а почався кулдаун, знімаємо його
        if (locked && player.isUsingItem() && isSword(held)) {
            mc.playerController.onStoppedUsingItem(player);
        }

        boolean down = keyDown && !locked;

        if (!down) {
            if (holding) {
                SwordBlock.CHANNEL.sendToServer(new SwordBlock.HoldMessage(false));
            }
            reset();
            return;
        }

        if (!holding) {
            holding = true;
            started = false;
            startMs = Minecraft.getSystemTime();
            SwordBlock.CHANNEL.sendToServer(new SwordBlock.HoldMessage(true));
        }

        // Затримка минула: вмикаємо блок (тільки якщо гра хотіла почати використання меча)
        if (SwordBlock.clientPending && !started
                && Minecraft.getSystemTime() - startMs >= SwordBlock.REQUIRED_MS) {
            started = true;
            SwordBlock.clientPending = false;

            SwordBlock.clientAllow = true;
            mc.playerController.sendUseItem(player, mc.theWorld, held);
            SwordBlock.clientAllow = false;
        }
    }

    private void reset() {
        holding = false;
        started = false;
        SwordBlock.clientPending = false;
        SwordBlock.clientAllow = false;
        if (Minecraft.getMinecraft().thePlayer == null) {
            locked = false;
            SwordBlock.clientLocked = false;
        }
    }

    // Тримаємо руку з мечем піднятою: гра сама опускає предмет при ПКМ по блоку
    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || grace > 0) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || !isSword(mc.thePlayer.getCurrentEquippedItem())) return;

        if (!reflectionTried) {
            reflectionTried = true;
            try {
                progressField = ReflectionHelper.findField(ItemRenderer.class,
                        ObfuscationReflectionHelper.remapFieldNames(
                                "net.minecraft.client.renderer.ItemRenderer",
                                "equippedProgress", "field_78454_c"));
                prevProgressField = ReflectionHelper.findField(ItemRenderer.class,
                        ObfuscationReflectionHelper.remapFieldNames(
                                "net.minecraft.client.renderer.ItemRenderer",
                                "prevEquippedProgress", "field_78451_d"));
            } catch (Exception e) {
                NewBeta.LOGGER.warn("NewBeta: не вдалося вимкнути смикання меча", e);
            }
        }
        if (progressField == null || prevProgressField == null) return;

        try {
            ItemRenderer renderer = mc.entityRenderer.itemRenderer;
            progressField.setFloat(renderer, 1.0F);
            prevProgressField.setFloat(renderer, 1.0F);
        } catch (Exception e) {
            progressField = null;
        }
    }

    // Приціл: кулдаун після блоку, повзунок поки йде відлік, потім статичний щит
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onCrosshair(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        if (player == null) return;

        ItemStack held = player.getCurrentEquippedItem();
        if (!isSword(held)) return;

        ResourceLocation texture;
        float scale = CROSSHAIR_SCALE;
        // Хрестик кулдауну лише поки тримають ПКМ під час кулдауну блоку
        if (blockCooling() && mc.gameSettings.keyBindUseItem.getIsKeyPressed()) {
            texture = COOLDOWN;
            scale = 1.0F; // такого ж розміру, як приціл кулдауну удару
        } else if (player.isUsingItem() && held.getItemUseAction() == EnumAction.block) {
            texture = ACTIVE;
        } else if (holding && SwordBlock.clientPending && !started) {
            float progress = (Minecraft.getSystemTime() - startMs) / (float) SwordBlock.REQUIRED_MS;
            int frame = Math.max(0, Math.min(FRAMES - 1, (int) (progress * FRAMES)));
            texture = CHARGE[frame];
        } else {
            return;
        }

        event.setCanceled(true);

        mc.getTextureManager().bindTexture(texture);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        // Збільшуємо навколо центру екрана
        GL11.glPushMatrix();
        GL11.glTranslatef(event.resolution.getScaledWidth() / 2.0F,
                event.resolution.getScaledHeight() / 2.0F, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        Gui.func_146110_a(-SIZE / 2, -SIZE / 2, 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);
        GL11.glPopMatrix();

        GL11.glDisable(GL11.GL_BLEND);

        mc.getTextureManager().bindTexture(Gui.icons);
    }
}
