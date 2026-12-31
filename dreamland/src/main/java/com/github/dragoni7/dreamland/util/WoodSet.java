package com.github.dragoni7.dreamland.util;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.PressurePlateBlock.Sensitivity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import com.github.dragoni7.dreamland.common.blocks.StrippablePillarBlock;

public class WoodSet {

	private String setName;

	private final TagKey<Item> logItemTag;

	private final TagKey<Block> logBlockTag;

	private MapColor color;

	private BlockItemSet log;

	private BlockItemSet stripped_log;

	private BlockItemSet wood;

	private BlockItemSet stripped_wood;

	private BlockItemSet plank;

	private BlockItemSet slab;

	private BlockItemSet stairs;

	private BlockItemSet fence;

	private BlockItemSet fence_gate;

	private BlockItemSet door;

	private BlockItemSet trapdoor;

	private BlockItemSet button;

	private BlockItemSet pressure_plate;

	private BlockItemSet ladder;

	public WoodSet(String name, MapColor color) {
		this.setName = name;
		this.color = color;

		this.logItemTag = TagCreator.dreamlandItemTag(setName + "_logs");
		this.logBlockTag = TagCreator.dreamlandBlockTag(setName + "_logs");

		register();


	}

	// 1.20 removed Material: Material.WOOD = wood map colour + bass note + lava-ignitable,
	// Material.DECORATION = no map colour + destroyed when pushed. The door/button/plate
	// sounds that 1.19 derived from the material come from the oak block set now.
	private static BlockBehaviour.Properties wood(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASS).ignitedByLava();
	}

	private void register() {
		stripped_log = new BlockItemSet(setName + "_stripped_log", () -> new RotatedPillarBlock(wood(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F)));
		log = new BlockItemSet(setName + "_log", () -> new StrippablePillarBlock(wood(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F), () -> stripped_log.block().get()));
		wood = new BlockItemSet(setName + "_wood", ()-> new RotatedPillarBlock(wood(color).sound(SoundType.WOOD).strength(2.0F, 3.0F)));
		stripped_wood = new BlockItemSet(setName + "_stripped_wood", ()-> new RotatedPillarBlock(wood(color).sound(SoundType.WOOD).strength(2.0F, 3.0F)));
		plank = new BlockItemSet(setName + "_planks", () -> new Block(wood(color).sound(SoundType.WOOD).strength(2.0F, 3.0F)));
		slab = new BlockItemSet(setName + "_slab", () -> new SlabBlock(wood(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F, 3.0F)));
		stairs = new BlockItemSet(setName + "_stairs", () -> new StairBlock(() -> plank.block().get().defaultBlockState(), wood(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F, 3.0F).noOcclusion()));
		fence = new BlockItemSet(setName + "_fence", () -> new FenceBlock(wood(MapColor.WOOD).forceSolidOn().sound(SoundType.WOOD).strength(2.0F, 3.0F)));
		fence_gate = new BlockItemSet(setName + "_fence_gate", () -> new FenceGateBlock(wood(MapColor.WOOD).forceSolidOn().sound(SoundType.WOOD).strength(2.0F, 3.0F), WoodType.OAK));
		door = new BlockItemSet(setName + "_door", () -> new DoorBlock(wood(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F, 3.0F).noOcclusion().pushReaction(PushReaction.DESTROY), BlockSetType.OAK));
		trapdoor = new BlockItemSet(setName + "_trapdoor", () -> new TrapDoorBlock(wood(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F, 3.0F).noOcclusion(), BlockSetType.OAK));
		button = new BlockItemSet(setName + "_button", () -> new ButtonBlock(BlockBehaviour.Properties.of().noCollission().strength(0.5F).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY), BlockSetType.OAK, 30, true));
		pressure_plate = new BlockItemSet(setName + "_pressure_plate", () -> new PressurePlateBlock(Sensitivity.EVERYTHING, wood(color).forceSolidOn().noCollission().strength(0.5F).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY), BlockSetType.OAK));
		ladder = new BlockItemSet(setName + "_ladder", () -> new LadderBlock(BlockBehaviour.Properties.of().forceSolidOff().sound(SoundType.WOOD).strength(2.0F, 3.0F).noOcclusion().pushReaction(PushReaction.DESTROY)));
	}

	public String getSetName() {
		return setName;
	}

	public TagKey<Item> getlogItemTag() {
		return logItemTag;
	}

	public TagKey<Block> getlogBlockTag() {
		return logBlockTag;
	}

	public BlockItemSet log() {
		return log;
	}

	public BlockItemSet strippedLog() {
		return stripped_log;
	}

	public BlockItemSet plank() {
		return plank;
	}

	public BlockItemSet slab() {
		return slab;
	}

	public BlockItemSet stair() {
		return stairs;
	}

	public BlockItemSet fence() {
		return fence;
	}

	public BlockItemSet fenceGate() {
		return fence_gate;
	}

	public BlockItemSet door() {
		return door;
	}

	public BlockItemSet trapDoor() {
		return trapdoor;
	}

	public BlockItemSet button() {
		return button;
	}

	public BlockItemSet pressurePlate() {
		return pressure_plate;
	}

	public BlockItemSet ladder() {
		return ladder;
	}

	public BlockItemSet wood() {
		return wood;
	}

	public BlockItemSet strippedWood() {
		return stripped_wood;
	}
}
