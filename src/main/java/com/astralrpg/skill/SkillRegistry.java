package com.astralrpg.skill;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SkillRegistry {
    private static final int[] NO_CD = {0, 0, 0, 0, 0, 0};
    private static final Map<String, SkillDefinition> SKILLS = new LinkedHashMap<>();

    static {
        register(new SkillDefinition("naga_1", SkillConstellation.NAGA, 1, null, false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("naga_2", SkillConstellation.NAGA, 2, "naga_1", false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("naga_3", SkillConstellation.NAGA, 3, "naga_2", true, 20.0, new int[]{0, 8, 7, 6, 5, 4}, 6.0, 0.5));
        register(new SkillDefinition("naga_4", SkillConstellation.NAGA, 4, "naga_3", false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("naga_5", SkillConstellation.NAGA, 5, "naga_4", true, 35.0, new int[]{0, 12, 11, 10, 9, 8}, 10.0, 1.2));

        register(new SkillDefinition("serigala_1", SkillConstellation.SERIGALA, 1, null, false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("serigala_2", SkillConstellation.SERIGALA, 2, "serigala_1", false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("serigala_3", SkillConstellation.SERIGALA, 3, "serigala_2", true, 15.0, new int[]{0, 6, 5, 5, 4, 3}, 0.0, 0.0));
        register(new SkillDefinition("serigala_4", SkillConstellation.SERIGALA, 4, "serigala_3", false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("serigala_5", SkillConstellation.SERIGALA, 5, "serigala_4", true, 30.0, new int[]{0, 10, 9, 8, 7, 6}, 8.0, 1.0));

        register(new SkillDefinition("paus_1", SkillConstellation.PAUS, 1, null, false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("paus_2", SkillConstellation.PAUS, 2, "paus_1", false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("paus_3", SkillConstellation.PAUS, 3, "paus_2", true, 25.0, new int[]{0, 10, 9, 8, 7, 6}, 0.0, 0.0));
        register(new SkillDefinition("paus_4", SkillConstellation.PAUS, 4, "paus_3", false, 0.0, NO_CD, 0.0, 0.0));
        register(new SkillDefinition("paus_5", SkillConstellation.PAUS, 5, "paus_4", true, 40.0, new int[]{0, 14, 13, 12, 10, 9}, 12.0, 1.4));
    }

    private SkillRegistry() {
    }

    private static void register(SkillDefinition def) {
        SKILLS.put(def.id(), def);
    }

    public static SkillDefinition byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return SKILLS.get(id);
    }

    public static Collection<SkillDefinition> all() {
        return Collections.unmodifiableCollection(SKILLS.values());
    }
}
