package net.scottishfrogg.fortifiedmod.world.pillage;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.scottishfrogg.fortifiedmod.FortifiedMod;

public final class ModStructures {
    private ModStructures() {}
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, FortifiedMod.MOD_ID);
    public static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, FortifiedMod.MOD_ID);
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, FortifiedMod.MOD_ID);
    public static final RegistryObject<StructureType<PillageStructure>> PILLAGE =
            STRUCTURE_TYPES.register("pillage", () -> () -> PillageStructure.CODEC);
    public static final RegistryObject<StructurePieceType> PILLAGE_PIECE =
            PIECES.register("pillage_piece", () -> PillagePiece::new);
    public static final RegistryObject<StructurePieceType> PILLAGE_PATH_PIECE =
            PIECES.register("pillage_path_piece", () -> PillagePathPiece::new);
    public static final RegistryObject<StructureProcessorType<PillageProcessor>> PILLAGE_PROCESSOR =
            PROCESSORS.register("pillage_processor", () -> () -> PillageProcessor.CODEC);
    public static void register(IEventBus bus) {
        STRUCTURE_TYPES.register(bus);
        PIECES.register(bus);
        PROCESSORS.register(bus);
    }
}
