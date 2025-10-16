package io.sc3.plethora.gameplay.data;

import io.sc3.plethora.gameplay.registry.Registration;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryBuilder;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registerable;

public final class PlethoraDatagenHooks {
    private PlethoraDatagenHooks() {
    }

    public static void registerDamageTypes(RegistryBuilder builder) {
        builder.addRegistry(RegistryKeys.DAMAGE_TYPE, Registration::bootstrapDamageTypes);
    }
}
