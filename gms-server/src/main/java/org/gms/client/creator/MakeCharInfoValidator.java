package org.gms.client.creator;

import org.gms.client.Character;
import org.gms.provider.Data;
import org.gms.provider.DataProviderFactory;
import org.gms.provider.wz.WZFiles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MakeCharInfoValidator {
    private static final Logger log = LoggerFactory.getLogger(MakeCharInfoValidator.class);
    private static final MakeCharInfo charFemale;
    private static final MakeCharInfo charMale;
    private static final MakeCharInfo orientCharFemale;
    private static final MakeCharInfo orientCharMale;
    private static final MakeCharInfo premiumCharFemale;
    private static final MakeCharInfo premiumCharMale;
    private static final MakeCharInfo evanCharFemale;
    private static final MakeCharInfo evanCharMale;

    static {
        Data data = DataProviderFactory.getDataProvider(WZFiles.ETC).getData("MakeCharInfo.img");
        charFemale = make(data, "Info/CharFemale");
        charMale = make(data, "Info/CharMale");
        orientCharFemale = make(data, "OrientCharFemale");
        orientCharMale = make(data, "OrientCharMale");
        premiumCharFemale = make(data, "PremiumCharFemale");
        premiumCharMale = make(data, "PremiumCharMale");
        // 龙神（Evan）：Wings 客户端 Etc.wz/MakeCharInfo.img 顶层有 EvanCharMale/EvanCharFemale
        // 注意：客户端数据版本不一，缺这些节点时返回 null 而不是让静态初始化崩溃
        evanCharFemale = make(data, "EvanCharFemale");
        evanCharMale = make(data, "EvanCharMale");
    }

    private static MakeCharInfo make(Data root, String path) {
        Data node = root.getChildByPath(path);
        return node == null ? null : new MakeCharInfo(node);
    }

    private static MakeCharInfo getMakeCharInfo(Character character) {
        return switch (character.getJob()) {
            case BEGINNER, WARRIOR, MAGICIAN, BOWMAN, THIEF, PIRATE -> character.isMale() ? charMale : charFemale;
            case NOBLESSE -> character.isMale() ? premiumCharMale : premiumCharFemale;
            case LEGEND -> character.isMale() ? orientCharMale : orientCharFemale;
            case EVAN -> character.isMale() ? evanCharMale : evanCharFemale;
            default -> null;
        };
    }

    public static boolean isNewCharacterValid(Character character) {
        MakeCharInfo makeCharInfo = getMakeCharInfo(character);
        if (makeCharInfo == null) {
            // 缺少对应职业群的 MakeCharInfo 数据时拒绝建角并记录错误，避免客户端传入任意外观装备。
            log.error("MakeCharInfo data missing for job {}", character.getJob());
            return false;
        }

        return makeCharInfo.verifyCharacter(character);
    }
}
