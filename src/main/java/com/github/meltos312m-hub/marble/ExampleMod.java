 package com.github.meltos312m_hub.marble;

import net.minecraft.client.Minecraft;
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

@Mod(modid = "asmrkeys", name = "Marble", version = "1.4", clientSideOnly = true)
public class ExampleMod {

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

        // Резервный перехват для сенсорных кнопок PojavLauncher (защита 45 мс от удвоения)
        boolean attackDown = mc.gameSettings.keyBindAttack.isKeyDown();
        if (attackDown && !wasAttackDown && (now - lastLeftTime > 45L)) {
            registerLeftClick(mc);
        }
        wasAttackDown = attackDown;

        boolean useDown = mc.gameSettings.keyBindUseItem.isKeyDown();
        if (useDown && !wasUseDown && (now - lastRightTime > 45L)) {
            registerRightClick(mc);
        }
        wasUseDown = useDown;

        // Звуки клавиш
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
        if (now - lastLeftTime < 25L) return; // Защита от двойного срабатывания одного тапа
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
        if (cps >= 20) {
            // 20+ CPS: обычный клик полностью заглушен, играет только драгклик
            playDragWithAntiOverlap(mc, now);
        } else if (cps >= 17) {
            // 17-19 CPS: плавное заглушение обычного клика и переход на драгклик
            float dragChance = (cps - 16) / 4.0f; // 17 CPS = 25%, 18 = 50%, 19 = 75%
            if (random.nextFloat() < dragChance) {
                playDragWithAntiOverlap(mc, now);
            } else {
                float pitch = 1.06f + (random.nextFloat() * 0.06f);
                mc.getSoundHandler().playSound(
                        PositionedSoundRecord.create(new ResourceLocation("asmrkeys:mouse.butterfly"), pitch)
                );
            }
        } else if (cps >= 9) {
            // 9-16 CPS: быстрый клик / баттерфляй
            float pitch = 1.03f + (random.nextFloat() * 0.07f);
            mc.getSoundHandler().playSound(
                    PositionedSoundRecord.create(new ResourceLocation("asmrkeys:mouse.butterfly"), pitch)
            );
        } else {
            // 1-8 CPS: обычный одиночный клик
            float pitch = 0.96f + (random.nextFloat() * 0.08f);
            mc.getSoundHandler().playSound(
                    PositionedSoundRecord.create(new ResourceLocation("asmrkeys:mouse.normal"), pitch)
            );
        }
    }

    private void playDragWithAntiOverlap(Minecraft mc, long now) {
        // Не даем сэмплу драгклика накладываться чаще чем раз в 110 мс, чтобы не было гула
        if (now - lastDragSoundTime < 110L) return;
        lastDragSoundTime = now;

        float pitch = 0.98f + (random.nextFloat() * 0.08f);
        mc.getSoundHandler().playSound(
                PositionedSoundRecord.create(new ResourceLocation("asmrkeys:mouse.drag"), pitch)
        );
    }

    private void playKeySound(Minecraft mc) {
        float pitch = 0.95f + (random.nextFloat() * 0.10f);
        mc.getSoundHandler().playSound(
                PositionedSoundRecord.create(new ResourceLocation("asmrkeys:key"), pitch)
        );
    }
}
