package net.erutobusiness.stylisheffectsjeifix;

import net.minecraftforge.fml.common.Mod;

/**
 * Stylish Effects の JEI 連携が壊れているぶんを、JEI の公式 API で肩代わりするだけの MOD。
 *
 * <p>本体の処理は {@link StylishEffectsJeiFixPlugin} にある。ここは Forge に MOD として
 * 認識させるための入れ物で、何もしない。</p>
 */
@Mod(StylishEffectsJeiFix.MOD_ID)
public class StylishEffectsJeiFix {

    public static final String MOD_ID = "stylisheffectsjeifix";

    public StylishEffectsJeiFix() {
        // 何もしない。JEI プラグインは @JeiPlugin の注釈で JEI 側が拾う。
    }
}
