package com.github.meltos312m_hub.marble;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;

import java.util.Set;

public class MarbleGuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraftInstance) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return MarbleConfigGui.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class MarbleConfigGui extends GuiConfig {
        public MarbleConfigGui(GuiScreen parent) {
            super(
                    parent,
                    new ConfigElement(ExampleMod.config.getCategory(Configuration.CATEGORY_GENERAL)).getChildElements(),
                    "asmrkeys",
                    false,
                    false,
                    "Marble ASMR Settings"
            );
        }
    }
}
