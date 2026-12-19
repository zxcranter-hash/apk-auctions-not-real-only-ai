package com.teamvisuals.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class RenderEvents {

    private static final ResourceLocation LOGO_TEXTURE = new ResourceLocation("visuals", "textures/gui/logo.png");
    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    private static final String WATERMARK = "hello all reliz 1.4!!!";

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        ScaledResolution sr = event.getResolution();
        int sw = sr.getScaledWidth(), sh = sr.getScaledHeight();
        // Пока открыт чат или меню, показываем примеры, чтобы их можно было передвинуть
        boolean editing = mc.currentScreen instanceof GuiChat || mc.currentScreen instanceof VisualsMenu;
        int leftEdge = Settings.on("panel") ? ClientPanel.WIDTH + 4 : 5;

        if (Settings.on("targetHud")) {
            RayTraceResult result = mc.objectMouseOver;
            EntityPlayer target = null;
            if (result != null && result.typeOfHit == RayTraceResult.Type.ENTITY && result.entityHit instanceof EntityPlayer) {
                target = (EntityPlayer) result.entityHit;
            } else if (editing) {
                target = mc.player;
            }
            if (target != null) drawTargetHud(target, leftEdge, 62, sw, sh);
        }
        if (Settings.on("youInfo")) drawYouInfo(sw, sh);
        if (Settings.on("potions")) drawPotions(editing, leftEdge, sw, sh);
        if (Settings.on("watermark")) drawWatermark(sw, sh);
        if (Settings.on("scoreboard")) drawScoreboard(editing, sw, sh);
        if (Settings.on("list")) drawList(sw, sh);
        if (Settings.on("armor")) drawArmor(editing, sw, sh);
        if (Settings.on("musicHud") && (Music.playing() || editing)) drawMusic(sw, sh);

        if (Settings.on("fps")) drawPill("fps", "FPS: " + Minecraft.getDebugFPS(), leftEdge, sh - 36, sw, sh);
        if (Settings.on("coords")) {
            String xyz = String.format("XYZ: %.1f / %.1f / %.1f", mc.player.posX, mc.player.posY, mc.player.posZ);
            drawPill("coords", xyz, leftEdge, sh - 18, sw, sh);
        }
    }

    private static final String[][] LIST = {
            {"Cone Hat", "hat"}, {"Wings", "wings"}, {"Katana", "katana"}, {"Hit Particles", "fx"}, {"Walk Particles", "walk"}, {"Jump Circle", "jump"}, {"Trails", "trail"},
            {"Target Meteors", "meteor"}, {"Target Marker", "marker"}, {"Enchant Color", "glint"}, {"Block Outline", "outline"},
            {"Crosshair", "crosshair"}, {"Item Position", "handCustom"}, {"Swing Anim", "swingAnim"}, {"Custom Sky", "sky"}, {"Sky Mix", "skyMix"},
            {"Custom Fog", "fog"}, {"FullBright", "fullBright"}, {"NoRender", "noRender"}, {"Target HUD", "targetHud"},
            {"Potion HUD", "potions"}, {"Armor HUD", "armor"}, {"Hotbar", "hotbar"}, {"Scoreboard", "scoreboard"}, {"Take All", "takeAll"},
            {"Halo", "halo"}, {"Orbiting Orbs", "orbs"}, {"Aura Ring", "auraRing"}, {"Head Item", "headItem"}, {"Tail", "tail"}, {"Back Item", "backItem"},
            {"Two Hands", "twoHands"}, {"Hand Glow", "handGlow"}, {"Pets", "pets"}, {"Sky Particles", "skyParts"}, {"Crystals", "crystals"}, {"Lyrics", "lyrics"}, {"Optimization", "optimize"}
    };

    // Список включённых функций: длинные сверху, прижат вправо, цвета переливаются
    private void drawList(int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        List<String> names = new ArrayList<>();
        for (String[] m : LIST) if (Settings.get(m[1]) != 0) names.add(m[0]);
        if (names.isEmpty()) return;
        names.sort((a, b) -> mc.fontRenderer.getStringWidth(b) - mc.fontRenderer.getStringWidth(a));
        int width = mc.fontRenderer.getStringWidth(names.get(0)) + 6;
        int[] pos = Hud.place("list", sw - width - 2, 40, width, names.size() * 10, sw, sh);
        for (int i = 0; i < names.size(); i++) {
            int w = mc.fontRenderer.getStringWidth(names.get(i));
            mc.fontRenderer.drawStringWithShadow(names.get(i), pos[0] + width - w - 3, pos[1] + i * 10, Settings.wave("listColor", i * 0.4f));
        }
        Hud.end();
    }

    private void drawArmor(boolean editing, int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean any = false;
        for (ItemStack stack : mc.player.inventory.armorInventory) if (!stack.isEmpty()) any = true;
        if (!any && !editing) return;
        int[] pos = Hud.place("armor", sw / 2 + 100, sh - 24, 84, 22, sw, sh);
        Draw.hudPanel(pos[0], pos[1], 84, 22, 7);
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.inventory.armorInventory.get(3 - i); // шлем слева
            if (!stack.isEmpty()) drawItem(stack, pos[0] + 4 + i * 20, pos[1] + 3);
        }
        Hud.end();
    }

    private void drawMusic(int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        int[] pos = Hud.place("music", sw / 2 - 80, 28, 160, 42, sw, sh);
        int x = pos[0], y = pos[1];
        Draw.hudPanel(x, y, 160, 42, 8);
        String previous = "< " + Music.name(-1);
        String next = Music.name(1) + " >";
        String name = Music.name(0);
        mc.fontRenderer.drawStringWithShadow(previous, x + 6, y + 7, 0x999999);
        mc.fontRenderer.drawStringWithShadow(next, x + 154 - mc.fontRenderer.getStringWidth(next), y + 7, 0x999999);
        mc.fontRenderer.drawStringWithShadow(name, x + 80 - mc.fontRenderer.getStringWidth(name) / 2, y + 19, Settings.color("accentColor"));
        Draw.roundRect(x + 8, y + 33, 144, 4, 2, 0xFF2A2A36);
        Draw.roundRect(x + 8, y + 33, 144 * Music.progress(), 4, 2, 0xFF000000 | Settings.color("accentColor"));
        Hud.end();
    }

    private void drawPill(String id, String text, int defaultX, int defaultY, int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        int width = mc.fontRenderer.getStringWidth(text) + 12;
        int[] pos = Hud.place(id, defaultX, defaultY, width, 15, sw, sh);
        Draw.hudPanel(pos[0], pos[1], width, 15, 6);
        mc.fontRenderer.drawStringWithShadow(text, pos[0] + 6, pos[1] + 4, 0xFFFFFF);
        Hud.end();
    }

    private void drawTargetHud(EntityPlayer target, int defaultX, int defaultY, int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        String name = target.getName();
        float health = target.getHealth();
        float percent = Math.max(0.0f, Math.min(1.0f, health / target.getMaxHealth()));
        int width = Math.max(130, mc.fontRenderer.getStringWidth(name) + 36);
        int[] pos = Hud.place("target", defaultX, defaultY, width, 38, sw, sh);
        int x = pos[0], y = pos[1];

        Draw.hudPanel(x, y, width, 38, 7);
        mc.fontRenderer.drawStringWithShadow(name, x + 8, y + 6, 0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow(String.format("HP: %.1f", health), x + 8, y + 17, 0xAAAAAA);

        // Полоска здоровья, цвет настраивается
        Draw.roundRect(x + 8, y + 29, width - 16, 5, 2.5f, 0xFF2A2A36);
        Draw.roundRect(x + 8, y + 29, (width - 16) * percent, 5, 2.5f, 0xFF000000 | Settings.color("hpColor"));

        ItemStack heldItem = target.getHeldItemMainhand();
        if (!heldItem.isEmpty()) drawItem(heldItem, x + width - 24, y + 7);
        Hud.end();
    }

    private void drawYouInfo(int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        int ping = 0;
        if (mc.getConnection() != null) {
            NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUniqueID());
            if (info != null) ping = info.getResponseTime();
        }
        String[] parts = {"TeamVisuals", mc.player.getName(), ping + " ms", Minecraft.getDebugFPS() + " fps"};
        int width = 28;
        for (String part : parts) width += mc.fontRenderer.getStringWidth(part) + 12;
        int[] pos = Hud.place("you", (sw - width) / 2, 4, width, 20, sw, sh);
        int x = pos[0], y = pos[1];

        Draw.hudPanel(x, y, width, 20, 8);
        drawLogo(x + 4, y + 2, 16);
        int cursor = x + 26;
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) Draw.roundRect(cursor - 7, y + 5, 1, 10, 0.5f, 0x60FFFFFF);
            mc.fontRenderer.drawStringWithShadow(parts[i], cursor, y + 6, i == 0 ? Settings.color("accentColor") : 0xFFFFFF);
            cursor += mc.fontRenderer.getStringWidth(parts[i]) + 12;
        }
        Hud.end();
    }

    // Какие зелья (эффекты) сейчас на тебе и сколько им осталось
    private void drawPotions(boolean editing, int defaultX, int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        List<PotionEffect> effects = new ArrayList<>(mc.player.getActivePotionEffects());
        if (effects.isEmpty() && !editing) return;

        List<String> names = new ArrayList<>();
        List<String> times = new ArrayList<>();
        int width = 90;
        for (PotionEffect effect : effects) {
            String name = I18n.format(effect.getPotion().getName());
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            String time = Potion.getPotionDurationString(effect, 1.0f);
            names.add(name);
            times.add(time);
            width = Math.max(width, mc.fontRenderer.getStringWidth(name) + mc.fontRenderer.getStringWidth(time) + 30);
        }
        int height = 24 + Math.max(1, effects.size()) * 15;
        int[] pos = Hud.place("potions", defaultX, 104, width, height, sw, sh);
        int x = pos[0], y = pos[1];

        Draw.hudPanel(x, y, width, height, 8);
        Draw.roundRect(x + 5, y + 4, 13, 13, 4, 0xFF000000 | Settings.color("potionColor"));
        mc.fontRenderer.drawStringWithShadow("P", x + 9, y + 7, 0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow("Potions", x + 24, y + 7, 0xFFFFFF);
        if (effects.isEmpty()) {
            mc.fontRenderer.drawStringWithShadow("No effects", x + 7, y + 25, 0xAAAAAA);
        }
        for (int i = 0; i < effects.size(); i++) {
            int row = y + 22 + i * 15;
            drawPotionIcon(effects.get(i).getPotion(), x + 6, row);
            mc.fontRenderer.drawStringWithShadow(names.get(i), x + 22, row + 2, 0xFFFFFF);
            int timeWidth = mc.fontRenderer.getStringWidth(times.get(i));
            Draw.roundRect(x + width - timeWidth - 11, row, timeWidth + 7, 12, 4, 0x60000000);
            mc.fontRenderer.drawStringWithShadow(times.get(i), x + width - timeWidth - 7, row + 2, 0xDDDDDD);
        }
        Hud.end();
    }

    // Значок эффекта берётся из стандартной текстуры инвентаря
    private void drawPotionIcon(Potion potion, int x, int y) {
        if (!potion.hasStatusIcon()) {
            Draw.roundRect(x + 2, y + 2, 7, 7, 3.5f, 0xFF000000 | potion.getLiquidColor());
            return;
        }
        int index = potion.getStatusIconIndex();
        Minecraft.getMinecraft().getTextureManager().bindTexture(INVENTORY);
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(0.65f, 0.65f, 1.0f);
        Gui.drawModalRectWithCustomSizedTexture(0, 0, index % 8 * 18, 198 + index / 8 * 18, 18, 18, 256, 256);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    // Табло сервера (справа) в стиле HUD
    private void drawScoreboard(boolean editing, int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        Scoreboard board = mc.world.getScoreboard();
        ScoreObjective objective = null;
        ScorePlayerTeam own = board.getPlayersTeam(mc.player.getName());
        if (own != null && own.getColor().getColorIndex() >= 0) {
            objective = board.getObjectiveInDisplaySlot(3 + own.getColor().getColorIndex());
        }
        if (objective == null) objective = board.getObjectiveInDisplaySlot(1);

        String title = "Server";
        List<String> lines = new ArrayList<>();
        if (objective != null) {
            title = objective.getDisplayName();
            for (Score score : board.getSortedScores(objective)) {
                if (score.getPlayerName() == null || score.getPlayerName().startsWith("#")) continue;
                ScorePlayerTeam team = board.getPlayersTeam(score.getPlayerName());
                lines.add(0, ScorePlayerTeam.formatPlayerName(team, score.getPlayerName()));
            }
            while (lines.size() > 15) lines.remove(lines.size() - 1);
        } else if (editing) {
            lines.add("Тут будет табло сервера");
        } else {
            return;
        }

        int width = mc.fontRenderer.getStringWidth(title) + 28;
        for (String line : lines) width = Math.max(width, mc.fontRenderer.getStringWidth(line) + 14);
        int height = 24 + lines.size() * 10;
        int[] pos = Hud.place("score", sw - width - 4, (sh - height) / 2, width, height, sw, sh);
        int x = pos[0], y = pos[1];

        Draw.hudPanel(x, y, width, height, 8);
        Draw.roundRect(x + 5, y + 4, 13, 13, 4, 0xFF000000 | Settings.color("accentColor"));
        mc.fontRenderer.drawStringWithShadow(title, x + 23, y + 7, 0xFFFFFF);
        for (int i = 0; i < lines.size(); i++) {
            mc.fontRenderer.drawStringWithShadow(lines.get(i), x + 7, y + 22 + i * 10, 0xFFFFFF);
        }
        Hud.end();
    }

    // Прячем стандартное табло, пока включено своё
    @SubscribeEvent
    public void onPreOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            GuiIngameForge.renderObjective = !Settings.on("scoreboard");
        }
    }

    // Свой хотбар. Нажатия по слотам в PojavLauncher остаются на обычном месте!
    @SubscribeEvent
    public void onHotbar(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR || !Settings.on("hotbar")) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.playerController.isSpectator()) return;
        event.setCanceled(true);

        int sw = event.getResolution().getScaledWidth();
        int sh = event.getResolution().getScaledHeight();
        int[] pos = Hud.place("hotbar", sw / 2 - 91, sh - 22, 182, 22, sw, sh);
        int left = pos[0];
        int top = pos[1];
        boolean glass = Settings.on("hudGlass");
        int background = ((Settings.get("hudAlpha") * 255 / 100) << 24) | Settings.color("hudColor");
        int selected = 0xE0000000 | Settings.color("hotbarSelect");

        if (glass) Draw.roundRect(left - 0.7f, top - 0.7f, 183.4f, 22.4f, 6.7f, 0x38FFFFFF);
        Draw.roundRect(left, top, 182, 21, 6, background);
        if (glass) Draw.roundRect(left + 6, top, 170, 0.8f, 0.4f, 0xA0FFFFFF);
        Draw.roundRect(left + 1 + mc.player.inventory.currentItem * 20, top + 1, 20, 19, 5, selected);
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.inventory.mainInventory.get(i);
            if (!stack.isEmpty()) drawItem(stack, left + 3 + i * 20, top + 2);
        }

        ItemStack offhand = mc.player.getHeldItemOffhand();
        if (!offhand.isEmpty()) {
            int x = mc.player.getPrimaryHand() == EnumHandSide.RIGHT ? left - 26 : left + 187;
            Draw.roundRect(x, top, 21, 21, 6, background);
            drawItem(offhand, x + 3, top + 2);
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        Hud.end();
    }

    private static void drawItem(ItemStack stack, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.enableBlend();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRenderer, stack, x, y, null);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableBlend();
    }

    private static void drawLogo(int x, int y, int size) {
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(LOGO_TEXTURE);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, size, size, size, size);
        GlStateManager.disableBlend();
    }

    private void drawWatermark(int sw, int sh) {
        Minecraft mc = Minecraft.getMinecraft();
        int width = 35 + mc.fontRenderer.getStringWidth(WATERMARK);
        int[] pos = Hud.place("mark", sw - width - 4, 5, width, 30, sw, sh);
        int x = pos[0], y = pos[1];

        drawLogo(x, y, 30);
        mc.fontRenderer.drawStringWithShadow("KRIFERTEAM", x + 35, y, 0x00FFCC);
        mc.fontRenderer.drawStringWithShadow(WATERMARK, x + 35, y + 10, 0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow("ONLY KRIFERTEAM", x + 35, y + 20, 0xAAAAAA);
        Hud.end();
    }
}
