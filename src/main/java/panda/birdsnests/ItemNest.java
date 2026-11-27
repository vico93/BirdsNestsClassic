package panda.birdsnests;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootTable;

/** The bird's nest item and its loot-table-backed opening action. */
public final class ItemNest extends Item {
    public ItemNest() {
        setKey("birdsnest");
        setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return "item.birdsnest." + (stack.getMetadata() == 0 ? "default" : "32x");
    }

    @Override
    public void addToCreativeMenu(CreativeModeTab tab, DefaultedList<ItemStack> inventory) {
        if (isInCreativeModeTab(tab)) {
            inventory.add(new ItemStack(this, 1, BirdsNests.config.use32 ? 1 : 0));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.abilities.creativeMode) {
            stack.decrease(1);
        }

        float pitch = 0.4F / (world.random.nextFloat() * 0.4F + 0.8F);
        world.playSound((PlayerEntity) null, player.x, player.y, player.z,
                SoundEvents.BLOCK_GRASS_BREAK, SoundCategory.ANIMALS, 0.5F, pitch);

        if (!world.isClient) {
            LootTable table = world.getLootTables().get(BirdsNests.LOOT_TABLE);
            LootContext context = new LootContext.Builder((net.minecraft.server.world.ServerWorld) world).build();
            for (ItemStack reward : table.getRandomItems(world.random, context)) {
                ItemEntity entity = new ItemEntity(world, player.x, player.y + 1.5D, player.z, reward);
                entity.velocityX = world.random.nextGaussian() * 0.05D;
                entity.velocityY = 0.2D;
                entity.velocityZ = world.random.nextGaussian() * 0.05D;
                world.addEntity(entity);
            }
        }

        return new InteractionResultHolder<ItemStack>(InteractionResult.PASS, stack);
    }
}
