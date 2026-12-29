package com.github.meltos312m_hub.marble;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

@Mod(
        modid = "asmrkeys",
        name = "Marble",
        version = "1.6",
        clientSideOnly = true,
        guiFactory = "com.github.meltos312m_hub.marble.MarbleGuiFactory"
)
public class ExampleMod {

    public static Configuration config;
    public static int keyboardVolume = 100;
    public static int mouseVolume = 100;

    private final List<Long> leftClicks = new ArrayList<Long>();
    private final List<Long> rightClicks = new ArrayList<Long>();
    private final Random random = new Random();

    private boolean wasAttackDown = false;
    private boolean wasUseDown = false;
    private final boolean[] wasKeyDown = new boolean[15];

    private long lastLeftTime = 0L;
    private long lastRightTime = 0L;
    private long lastDragSoundTime = 0L;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(new File(event.getModConfigurationDirectory(), "marble.cfg"));
        syncConfig();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    public static void syncConfig() {
        keyboardVolume = config.getInt(
                "Keyboard Volume",
                Configuration.CATEGORY_GENERAL,
                100,
                0,
                200,
                "Громкость звуков клавиатуры (в процентах)"
        );
        mouseVolume = config.getInt(
                "Mouse Volume",
                Configuration.CATEGORY_GENERAL,
                100,
                0,
                200,
                "Громкость звуков мыши (в процентах)"
        );
        if (config.hasChanged()) {
            config.save();
        }
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.modID.equals("asmrkeys")) {
            syncConfig();
        }
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu) {
            event.buttonList.add(new GuiButton(9876, event.gui.width / 2 + 104, event.gui.height / 4 + 24, 55, 20, "Marble"));
        }
    }

    @SubscribeEvent
    public void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu && event.button.id == 9876) {
            Minecraft.getMinecraft().displayGuiScreen(new MarbleGuiFactory.MarbleConfigGui(event.gui));
        }
    }

    @SubscribeEvent
    public void onMouseEvent(MouseEvent event) {
        if (!event.buttonstate) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.currentScreen != null) return;

        if (event.button == 0) {
            registerLeftClick(mc);
        } else if (event.button == 1) {
            registerRightClick(mc);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.currentScreen != null) return;

        long now = System.currentTimeMillis();
        cleanOldClicks(leftClicks, now);
        cleanOldClicks(rightClicks, now);

        boolean attackDown = mc.gameSettings.keyBindAttack.isKeyDown();
        if (attackDown && !wasAttackDown && (now - lastLeftTime > 150L)) {
            registerLeftClick(mc);
        }
        wasAttackDown = attackDown;

        boolean useDown = mc.gameSettings.keyBindUseItem.isKeyDown();
        if (useDown && !wasUseDown && (now - lastRightTime > 150L)) {
            registerRightClick(mc);
        }
        wasUseDown = useDown;

        KeyBinding[] keysToTrack = new KeyBinding[]{
                mc.gameSettings.keyBindForward,
                mc.gameSettings.keyBindBack,
                mc.gameSettings.keyBindLeft,
                mc.gameSettings.keyBindRight,
                mc.gameSettings.keyBindJump,
                mc.gameSettings.keyBindSneak,
                mc.gameSettings.keyBindSprint,
                mc.gameSettings.keyBindsHotbar[0],
                mc.gameSettings.keyBindsHotbar[1],
                mc.gameSettings.keyBindsHotbar[2],
                mc.gameSettings.keyBindsHotbar[3],
                mc.gameSettings.keyBindsHotbar[4],
                mc.gameSettings.keyBindsHotbar[5],
                mc.gameSettings.keyBindsHotbar[6],
                mc.gameSettings.keyBindsHotbar[7]
        };

        for (int i = 0; i < keysToTrack.length; i++) {
            boolean isDown = keysToTrack[i].isKeyDown();
            if (isDown && !wasKeyDown[i]) {
                playKeySound(mc);
            }
            wasKeyDown[i] = isDown;
        }
    }

    private void registerLeftClick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (now - lastLeftTime < 25L) return;
        lastLeftTime = now;

        cleanOldClicks(leftClicks, now);
        leftClicks.add(now);
        playMouseSound(mc, leftClicks.size(), now);
    }

    private void registerRightClick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (now - lastRightTime < 25L) return;
        lastRightTime = now;

        cleanOldClicks(rightClicks, now);
        rightClicks.add(now);
        playMouseSound(mc, rightClicks.size(), now);
    }

    private void cleanOldClicks(List<Long> clicks, long now) {
        Iterator<Long> it = clicks.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000L) {
                it.remove();
            }
        }
    }

    private void playMouseSound(Minecraft mc, int cps, long now) {
        float vol = mouseVolume / 100.0f;
        if (vol <= 0.01f) return;

        if (cps >= 20) {
            playDragWithAntiOverlap(mc, now, vol);
        } else if (cps >= 17) {
            float dragChance = (cps - 16) / 4.0f;
            if (random.nextFloat() < dragChance) {
                playDragWithAntiOverlap(mc, now, vol);
            } else {
                float pitch = 1.06f + (random.nextFloat() * 0.06f);
                playWithVolume(mc, "asmrkeys:mouse.butterfly", vol, pitch);
            }
        } else if (cps >= 9) {
            float pitch = 1.03f + (random.nextFloat() * 0.07f);
            playWithVolume(mc, "asmrkeys:mouse.butterfly", vol, pitch);
        } else {
            float pitch = 0.96f + (random.nextFloat() * 0.08f);
            playWithVolume(mc, "asmrkeys:mouse.normal", vol, pitch);
        }
    }

    private void playDragWithAntiOverlap(Minecraft mc, long now, float vol) {
        if (now - lastDragSoundTime < 110L) return;
        lastDragSoundTime = now;

        float pitch = 0.98f + (random.nextFloat() * 0.08f);
        playWithVolume(mc, "asmrkeys:mouse.drag", vol, pitch);
    }

    private void playKeySound(Minecraft mc) {
        float vol = keyboardVolume / 100.0f;
        if (vol <= 0.01f) return;

        float pitch = 0.95f + (random.nextFloat() * 0.10f);
        playWithVolume(mc, "asmrkeys:key", vol, pitch);
    }

    private void playWithVolume(Minecraft mc, String soundName, float volume, float pitch) {
        mc.getSoundHandler().playSound(
                new CustomVolumeSound(new ResourceLocation(soundName), volume, pitch)
        );
    }

    public static class CustomVolumeSound extends PositionedSoundRecord {
        public CustomVolumeSound(ResourceLocation soundResource, float volume, float pitch) {
            super(soundResource, volume, pitch, 0.0f, 0.0f, 0.0f);
            this.attenuationType = AttenuationType.NONE;
        }
    }
}
