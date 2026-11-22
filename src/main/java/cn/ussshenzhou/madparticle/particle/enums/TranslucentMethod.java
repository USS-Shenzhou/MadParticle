package cn.ussshenzhou.madparticle.particle.enums;

import cn.ussshenzhou.t88.gui.util.ITranslatable;

/**
 * @author USS_Shenzhou
 */
public enum TranslucentMethod implements ITranslatable {
    DEPTH_TRUE("gui.mp.de.setting.universal.translucent.true"),
    DEPTH_FALSE("gui.mp.de.setting.universal.translucent.false"),
    WBOIT("gui.mp.de.setting.universal.translucent.oit"),
    VANILLA_OIT("gui.mp.de.setting.universal.translucent.vanilla");

    private final String translationKey;

    TranslucentMethod(String translationKey) {
        this.translationKey = translationKey;
    }

    @Override
    public String translateKey() {
        return translationKey;
    }
}
