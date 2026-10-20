package net.erutobusiness.stylisheffectsjeifix;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IAdvancedRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JEI に「バニラの効果アイコンぶんの除外領域は要らない」と伝えるだけのプラグイン。
 *
 * <h2>なぜ要るか</h2>
 * <p>JEI は「バニラの効果アイコンが出る場所」を除外領域として登録し、自分のアイテム一覧を
 * そこから避ける。Stylish Effects はバニラの描画を自分のものに置き換えるので、
 * <b>バニラぶんの予約を消さないと、効果が付いているあいだ JEI の一覧が余分に押しやられる</b>
 * （作者の置き場の報告: <a href="https://github.com/Fuzss/stylisheffects/issues/17">stylisheffects#17</a>）。</p>
 *
 * <p>Stylish Effects はその仕事を mixin でやっていたが、JEI が 2024-08-08 の
 * "Move JEI out of the way of Toasts" で当該クラスを {@code ...vanilla.gui.} 配下へ動かしたため、
 * <b>当て先が無くなって不発になっている</b>（起動ログに {@code @Mixin target ... was not found}）。</p>
 *
 * <p>作者自身が 2023 年に JEI へ公式 API を要望し
 * （<a href="https://github.com/mezz/JustEnoughItems/issues/3168">JEI#3168</a>）、
 * JEI は {@code IJeiFeatures#disableInventoryEffectRendererGuiHandler()} を実装したが、
 * Stylish Effects v8.0.3 時点でまだ使っていない。<b>ここではその API を呼ぶ。</b></p>
 *
 * <h2>壊れにくさ</h2>
 * <p>mixin を使わないので、JEI が内部クラスを動かしても壊れない。
 * API が消えたときだけ、起動時にクラスが見つからず落ちる（そのときは本 MOD を外す）。</p>
 *
 * <p><b>作者が直したら、この MOD は要らなくなる。</b>入れたままでも害は無いが、
 * Stylish Effects 側が API を使い始めたら二重に無効化するだけなので外してよい。</p>
 */
@JeiPlugin
public class StylishEffectsJeiFixPlugin implements IModPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger("stylisheffects_jeifix");
    private static final ResourceLocation UID =
            new ResourceLocation(StylishEffectsJeiFix.MOD_ID, "main");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        // ⚠ 相手が居ないなら触らない。Stylish Effects を外したときに
        //    バニラの効果アイコンと JEI が重なってしまうのを防ぐ。
        if (!ModList.get().isLoaded("stylisheffects")) {
            LOGGER.info("Stylish Effects が入っていないので何もしない");
            return;
        }
        registration.getJeiFeatures().disableInventoryEffectRendererGuiHandler();
        LOGGER.info("JEI のバニラ効果アイコンぶんの除外領域を無効にした"
                + "（Stylish Effects が自前の領域を登録するため）");
    }
}
