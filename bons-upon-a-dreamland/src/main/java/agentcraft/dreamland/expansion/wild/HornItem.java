package agentcraft.dreamland.expansion.wild;

import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** A Mirehorn's horn: blow it like a goat horn, only much deeper. */
public final class HornItem extends Item {
    public HornItem(Properties p) { super(p); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        level.playSound(player, player, ExSounds.HORN.get(), SoundSource.RECORDS, 12f, 1f);
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
        player.getCooldowns().addCooldown(this, 140);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    @Override public int getUseDuration(ItemStack stack) { return 100; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.TOOT_HORN; }
}
