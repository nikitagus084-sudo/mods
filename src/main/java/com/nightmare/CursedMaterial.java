package com.nightmare;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public enum CursedMaterial implements ArmorMaterial {
    INSTANCE;
    @Override public int getDurability(ArmorItem.Type type) { return 200; }
    @Override public int getProtection(ArmorItem.Type type) { return 2; }
    @Override public int getEnchantability() { return 15; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ENTITY_ENDERMAN_STARE; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    @Override public String getName() { return "nightmare_mask"; }
    @Override public float getToughness() { return 0f; }
    @Override public float getKnockbackResistance() { return 0f; }
}
