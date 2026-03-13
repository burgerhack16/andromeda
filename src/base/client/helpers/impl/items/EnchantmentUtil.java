package base.client.helpers.impl.items;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;

public class EnchantmentUtil {
    public EnchantmentUtil() {
    }

    public static int getArmorEnchantmentScore(ItemStack stack) {
        int score = 0;
        ItemEnchantmentsComponent enchants = (ItemEnchantmentsComponent)stack.get(DataComponentTypes.ENCHANTMENTS);
        if (enchants != null) {
            for (Entry<RegistryEntry<Enchantment>> entry : enchants.getEnchantmentEntries()) {
                Enchantment enchant = (Enchantment)((RegistryEntry)entry.getKey()).value();
                int level = entry.getIntValue();
                score += level * getEnchantWeightArmor(enchant);
            }
        }

        return score;
    }

    private static int getEnchantWeightArmor(Enchantment enchant) {
        if (enchant.equals(Enchantments.PROTECTION)) {
            return 5;
        } else if (enchant.equals(Enchantments.FIRE_PROTECTION)) {
            return 2;
        } else if (enchant.equals(Enchantments.BLAST_PROTECTION)) {
            return 2;
        } else if (enchant.equals(Enchantments.PROJECTILE_PROTECTION)) {
            return 2;
        } else if (enchant.equals(Enchantments.RESPIRATION)) {
            return 2;
        } else if (enchant.equals(Enchantments.AQUA_AFFINITY)) {
            return 2;
        } else if (enchant.equals(Enchantments.THORNS)) {
            return 2;
        } else if (enchant.equals(Enchantments.DEPTH_STRIDER)) {
            return 2;
        } else if (enchant.equals(Enchantments.FROST_WALKER)) {
            return 2;
        } else if (enchant.equals(Enchantments.SOUL_SPEED)) {
            return 2;
        } else if (enchant.equals(Enchantments.SWIFT_SNEAK)) {
            return 2;
        } else if (enchant.equals(Enchantments.UNBREAKING)) {
            return 5;
        } else if (enchant.equals(Enchantments.MENDING)) {
            return 7;
        } else if (enchant.equals(Enchantments.BINDING_CURSE)) {
            return -3;
        } else {
            return enchant.equals(Enchantments.FEATHER_FALLING) ? 2 : 1;
        }
    }
}
