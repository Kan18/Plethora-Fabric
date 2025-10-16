package io.sc3.plethora.gameplay.data

import io.sc3.plethora.gameplay.data.recipes.RecipeGenerator
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.minecraft.registry.RegistryBuilder
import net.minecraft.registry.RegistryKeys
import org.slf4j.LoggerFactory

object PlethoraDatagen : DataGeneratorEntrypoint {
  val log = LoggerFactory.getLogger("Plethora/PlethoraDatagen")!!

  override fun onInitializeDataGenerator(generator: FabricDataGenerator) {
    log.info("Plethora datagen initializing")

    val pack = generator.createPack()
    pack.addProvider(::ModelProvider)
    pack.addProvider(::RecipeGenerator)
    pack.addProvider(FabricDataGenerator.Pack.RegistryDependentFactory { out, registries ->
      BlockLootTableProvider(out, registries)
    })
    pack.addProvider(FabricDataGenerator.Pack.RegistryDependentFactory { out, registries ->
      BlockTagProvider(out, registries)
    })
    pack.addProvider(FabricDataGenerator.Pack.RegistryDependentFactory { out, registries ->
      ItemTagProvider(out, registries)
    })
    pack.addProvider(FabricDataGenerator.Pack.RegistryDependentFactory { out, registries ->
      DamageTypeTagProvider(out, registries)
    })
    pack.addProvider(FabricDataGenerator.Pack.RegistryDependentFactory { out, registries ->
      DynamicRegistryProvider(out, registries)
    })
    pack.addProvider(FabricDataGenerator.Pack.RegistryDependentFactory { out, registries ->
      EntityTypeTagProvider(out, registries)
    })
  }

  override fun buildRegistry(registryBuilder: RegistryBuilder) {
    PlethoraDatagenHooks.registerDamageTypes(registryBuilder)
  }
}
