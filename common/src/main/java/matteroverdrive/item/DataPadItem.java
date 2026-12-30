package matteroverdrive.item;

import java.util.List;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import matteroverdrive.init.MODataComponents;
import matteroverdrive.init.MOSounds;
import matteroverdrive.quest.QuestEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import matteroverdrive.compat.codec.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import matteroverdrive.compat.codec.ByteBufCodecs;
import matteroverdrive.compat.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 1.7.10 DataPad: use opens the Data Pad screen (guide, active quests); use on a block holds a 2-second scan that quests
 * can count (1.7.10 MOEventScan). A pad may only scan whitelisted blocks, destroy what it scans and have no screen
 * (the mad scientist's pad).
 */
public class DataPadItem extends Item {
    public static final int SCAN_TIME = 20 * 2;
    /** Client: opens the Data Pad screen for the pad in this hand. */
    public static Consumer<InteractionHand> openScreen = hand -> {};

    /** 1.7.10 whitelist / Destroys / nogui tags. */
    public record Scan(List<Block> whitelist, boolean destroys, boolean noGui) {
        public static final Codec<Scan> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.BLOCK.byNameCodec().listOf().optionalFieldOf("whitelist", List.of()).forGetter(Scan::whitelist),
                Codec.BOOL.optionalFieldOf("destroys", false).forGetter(Scan::destroys),
                Codec.BOOL.optionalFieldOf("no_gui", false).forGetter(Scan::noGui)).apply(i, Scan::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Scan> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(net.minecraft.core.registries.Registries.BLOCK).apply(ByteBufCodecs.list()), Scan::whitelist,
                ByteBufCodecs.BOOL, Scan::destroys, ByteBufCodecs.BOOL, Scan::noGui, Scan::new);
    }

    /**
     * 1.7.10 page / SelectedActiveQuest / QuestInfoScroll / guideID + its page / Ordering / Category. Pages: 0 guide
     * entries, 1 guide description, 2 active quests.
     */
    public record State(int page, int selectedQuest, int scroll, String guide, int guidePage, int ordering, String category) {
        public static final int PAGE_ENTRIES = 0, PAGE_DESCRIPTION = 1, PAGE_QUESTS = 2;
        /** 1.7.10 getOrdering: 2 (the hand-placed groups) by default. */
        public static final State DEFAULT = new State(0, 0, 0, "", 0, 2, "general");
        public static final Codec<State> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("page", 0).forGetter(State::page),
                Codec.INT.optionalFieldOf("selected_quest", 0).forGetter(State::selectedQuest),
                Codec.INT.optionalFieldOf("scroll", 0).forGetter(State::scroll),
                Codec.STRING.optionalFieldOf("guide", "").forGetter(State::guide),
                Codec.INT.optionalFieldOf("guide_page", 0).forGetter(State::guidePage),
                Codec.INT.optionalFieldOf("ordering", 2).forGetter(State::ordering),
                Codec.STRING.optionalFieldOf("category", "general").forGetter(State::category)).apply(i, State::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> STREAM_CODEC = StreamCodec.of((buf, state) -> {
            ByteBufCodecs.VAR_INT.encode(buf, state.page());
            ByteBufCodecs.VAR_INT.encode(buf, state.selectedQuest());
            ByteBufCodecs.VAR_INT.encode(buf, state.scroll());
            ByteBufCodecs.stringUtf8(128).encode(buf, state.guide());
            ByteBufCodecs.VAR_INT.encode(buf, state.guidePage());
            ByteBufCodecs.VAR_INT.encode(buf, state.ordering());
            ByteBufCodecs.stringUtf8(64).encode(buf, state.category());
        }, buf -> new State(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.stringUtf8(128).decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.stringUtf8(64).decode(buf)));

        public State withPage(int page) {
            return new State(page, selectedQuest, scroll, guide, guidePage, ordering, category);
        }

        public State withQuest(int selectedQuest, int scroll) {
            return new State(page, selectedQuest, scroll, guide, guidePage, ordering, category);
        }

        public State withGuide(String guide, int guidePage) {
            return new State(page, selectedQuest, scroll, guide, guidePage, ordering, category);
        }

        public State withOrdering(int ordering) {
            return new State(page, selectedQuest, scroll, guide, guidePage, ordering, category);
        }

        public State withCategory(String category) {
            return new State(page, selectedQuest, scroll, guide, guidePage, ordering, category);
        }
    }

    public DataPadItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static State getState(ItemStack pad) {
        return matteroverdrive.compat.component.Components.getOrDefault(pad, MODataComponents.DATA_PAD.get(), State.DEFAULT);
    }

    public static @Nullable Scan getScan(ItemStack pad) {
        return matteroverdrive.compat.component.Components.get(pad, MODataComponents.DATA_PAD_SCAN.get());
    }

    public static boolean hasGui(ItemStack pad) {
        Scan scan = getScan(pad);
        return scan == null || !scan.noGui();
    }

    /** 1.7.10 canScan: anything without a whitelist. */
    public static boolean canScan(ItemStack pad, BlockState state) {
        Scan scan = getScan(pad);
        return scan == null || scan.whitelist().isEmpty() || scan.whitelist().contains(state.getBlock());
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() && hasGui(player.getItemInHand(hand))) openScreen.accept(hand);
        return net.minecraft.world.InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        if (player == null || player.isShiftKeyDown() || state.isAir() || !canScan(context.getItemInHand(), state)) return InteractionResult.PASS;
        player.startUsingItem(context.getHand());
        if (context.getLevel().isClientSide()) MatterScannerItem.startScanSound.accept(player);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return SCAN_TIME;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    /** 1.7.10 onUsingTick: looking at nothing or at a block this pad may not scan stops the scan. */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack pad, int remaining) {
        if (!(user instanceof Player player)) return;
        BlockHitResult hit = MatterScannerItem.trace(level, player);
        if (hit.getType() != HitResult.Type.BLOCK || !canScan(pad, level.getBlockState(hit.getBlockPos()))) player.stopUsingItem();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pad, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server && user instanceof Player player) {
            BlockHitResult hit = MatterScannerItem.trace(level, player);
            if (hit.getType() == HitResult.Type.BLOCK) scan(server, pad, player, hit.getBlockPos());
        }
        return pad;
    }

    /**
     * 1.7.10 onEaten: the scan event, then (Destroys) the block goes; scanner_success. A pad that destroys needs the rights for
     * breaking the block, asked before the event: a block that stays must not count for a quest again and again.
     */
    public static boolean scan(ServerLevel level, ItemStack pad, Player player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !canScan(pad, state)) return false;
        Scan scan = getScan(pad);
        boolean destroys = scan != null && scan.destroys();
        boolean ok = !destroys || MatterScannerItem.mayTake(level, player, pos);
        if (ok) {
            QuestEvents.onEvent(player, new QuestEvents.Scan(pos, state, pad));
            if (destroys) level.removeBlock(pos, false);
        } else {
            player.displayClientMessage(Component.translatable("chat.matteroverdrive.scanner.protected", state.getBlock().getName())
                    .withStyle(net.minecraft.ChatFormatting.RED), false);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ok ? MOSounds.SCANNER_SUCCESS.get() : MOSounds.SCANNER_FAIL.get(),
                SoundSource.PLAYERS, 1, 1);
        return ok;
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level context, java.util.List<Component> tooltipLines, TooltipFlag flag) {
        Consumer<Component> tooltip = tooltipLines::add;
        tooltip.accept(Component.translatable("item.matteroverdrive.data_pad.details").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
