package com.example.milkengine;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class MilkEngineBlockEntity extends GeneratingKineticBlockEntity {

    public static final TagKey<Fluid> MILK_TAG =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "milk"));

    // ---- настройки ----
    public static final int TANK_CAPACITY = 4000; // мБ
    public static final int MILK_PER_CYCLE = 50;  // мБ за цикл
    public static final int CYCLE_TICKS = 20;     // 50 мБ в секунду
    public static final float SPEED = 64f;        // RPM
    public static final float CAPACITY_PER_RPM = 32f; // 32 * 64 = 2048 SU

    private final FluidTank tank = new FluidTank(TANK_CAPACITY, fs -> fs.is(MILK_TAG)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            sendData();
        }
    };

    private int burnTicks = 0;
    private boolean active = false;

    public MilkEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILK_ENGINE.get(), pos, state);
    }

    public FluidTank getTank() {
        return tank;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        if (burnTicks <= 0) {
            FluidStack drained = tank.drain(MILK_PER_CYCLE, IFluidHandler.FluidAction.SIMULATE);
            if (drained.getAmount() >= MILK_PER_CYCLE) {
                tank.drain(MILK_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
                burnTicks = CYCLE_TICKS;
            }
        }
        if (burnTicks > 0) burnTicks--;

        boolean nowActive = burnTicks > 0;
        if (nowActive != active) {
            active = nowActive;
            updateGeneratedRotation();
            setChanged();
            sendData();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (!active) return 0;
        var facing = getBlockState().getValue(DirectionalKineticBlock.FACING);
        return facing.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE ? SPEED : -SPEED;
    }

    @Override
    public float calculateAddedStressCapacity() {
        lastCapacityProvided = CAPACITY_PER_RPM;
        return CAPACITY_PER_RPM;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("BurnTicks", burnTicks);
        compound.putBoolean("Active", active);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        burnTicks = compound.getInt("BurnTicks");
        active = compound.getBoolean("Active");
    }
}
