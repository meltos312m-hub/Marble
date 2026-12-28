package com.github.meltos312m_hub.marble;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

@Mod(modid = "asmrkeys", name = "Marble", version = "1.3", clientSideOnly = true)
public class ExampleMod {

    private final List<Long> leftClicks = new ArrayList<Long>();
    private final List<Long> rightClicks = new ArrayList<Long>();
    private final Random random = new Random();

    private boolean wasAttackDown = false;
    private boolean wasUseDown = false;
    private final boolean[] wasKeyDown = new boolean[15];
    private long lastMouseSoundTime = 0L;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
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
        if (attackDown && !wasAttackDown && (now - lastMouseSoundTime > 20L)) {
            registerLeftClick(mc);
        }
        wasAttackDown = attackDown;

        boolean useDown = mc.gameSettings.keyBindUseItem.isKeyDown();
        if (useDown && !wasUseDown && (now - lastMouseSoundTime > 20L)) {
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
        lastMouseSoundTime = now;
        cleanOldClicks(leftClicks, now);
        leftClicks.add(now);
        playMouseSound(mc, leftClicks.size());
    }

    private void registerRightClick(Minecraft mc) {
        long now = System.currentTimeMillis();
        lastMouseSoundTime = now;
        cleanOldClicks(rightClicks, now);
        rightClicks.add(now);
        playMouseSound(mc, rightClicks.size());
    }

    private void cleanOldClicks(List<Long> clicks, long now) {
        Iterator<Long> it = clicks.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000L) {
                it.remove();
            }
        }
    }

    private void playMouseSound(Minecraft mc, int cps) {
        String soundName;
        float pitch;

        if (cps >= 15) {
            soundName = "asmrkeys:mouse.drag";
            pitch = 1.15f + (random.nextFloat() * 0.15f);
        } else if (cps >= 9) {
            soundName = "asmrkeys:mouse.butterfly";
            pitch = 1.05f + (random.nextFloat() * 0.08f);
        } else {
            soundName = "asmrkeys:mouse.normal";
            pitch = 0.96f + (random.nextFloat() * 0.08f);
        }

        playDirectSound(mc, soundName, 1.2f, pitch);
    }

    private void playKeySound(Minecraft mc) {
        float pitch = 0.95f + (random.nextFloat() * 0.10f);
        playDirectSound(mc, "asmrkeys:key", 0.9f, pitch);
    }

    private void playDirectSound(Minecraft mc, String soundName, float volume, float pitch) {
        PositionedSoundRecord sound = new PositionedSoundRecord(
                new ResourceLocation(soundName),
                volume,
                pitch,
                false,
                0,
                ISound.AttenuationType.NONE,
                0.0f,
                0.0f,
                0.0f
        );
        mc.getSoundHandler().playSound(sound);
    }
}


