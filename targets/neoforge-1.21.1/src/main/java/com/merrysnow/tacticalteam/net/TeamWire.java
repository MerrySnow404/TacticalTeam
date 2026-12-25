package com.merrysnow.tacticalteam.net;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.client.ClientState;
import com.merrysnow.tacticalteam.server.Dispatch;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class TeamWire {
    public static final String PROTOCOL_VERSION = "2";
    public static final int MAX_ACTION_LENGTH = 32;
    public static final int MAX_VALUE_LENGTH = 64;

    public static final CustomPacketPayload.Type<Action> ACTION_TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(TacticalTeamNeoForge121.MOD_ID, "action"));
    public static final CustomPacketPayload.Type<State> STATE_TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(TacticalTeamNeoForge121.MOD_ID, "state"));

    private static volatile CompoundTag snapshot = new CompoundTag();

    private TeamWire() {
    }

    public static void send(String action, UUID target, String value) {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(value, "value");
        if (action.isEmpty() || action.length() > MAX_ACTION_LENGTH) {
            throw new IllegalArgumentException("action length must be 1.." + MAX_ACTION_LENGTH);
        }
        if (value.length() > MAX_VALUE_LENGTH) {
            throw new IllegalArgumentException("value length must be <= " + MAX_VALUE_LENGTH);
        }
        PacketDistributor.sendToServer(new Action(action, Optional.ofNullable(target), value));
    }

    public static CompoundTag state() {
        return snapshot;
    }

    public static void push(ServerPlayer player, CompoundTag tag) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(tag, "tag");
        PacketDistributor.sendToPlayer(player, new State(tag.copy()));
    }

    public static void clear() {
        snapshot = new CompoundTag();
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION)
                .playToServer(ACTION_TYPE, Action.CODEC, TeamWire::onAction)
                .playToServer(Flight.TYPE, Flight.CODEC, (input, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        com.merrysnow.tacticalteam.server.ReconDrone.control(player, input.id(), input.keys());
                    }
                });
        // The server must register the channel for negotiation, but must not link the client-only handler.
        if (FMLEnvironment.dist.isClient()) {
            registrar.playToClient(STATE_TYPE, State.CODEC, TeamWire::onState);
        } else {
            registrar.playToClient(STATE_TYPE, State.CODEC, (payload, context) -> {
            });
        }
    }

    private static void onAction(Action payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.flow() != PacketFlow.SERVERBOUND) {
                return;
            }
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            String action = payload.action();
            String value = payload.value();
            if (action == null || action.isEmpty() || action.length() > MAX_ACTION_LENGTH) {
                return;
            }
            if (value == null || value.length() > MAX_VALUE_LENGTH) {
                return;
            }
            Dispatch.handle(player, action, payload.target().orElse(null), value);
        });
    }

    private static void onState(State payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.flow() != PacketFlow.CLIENTBOUND) {
                return;
            }
            CompoundTag copy = payload.tag().copy();
            if (copy.contains("radioTeam")) {
                if (snapshot.getString("team").equals(copy.getString("radioTeam"))) ClientState.radio(copy);
                return;
            }
            snapshot = copy;
            ClientState.accept(copy);
        });
    }

    public record Action(String action, Optional<UUID> target, String value) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_ACTION_LENGTH), Action::action,
                ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Action::target,
                ByteBufCodecs.stringUtf8(MAX_VALUE_LENGTH), Action::value,
                Action::new);

        @Override
        public CustomPacketPayload.Type<Action> type() {
            return ACTION_TYPE;
        }
    }

    public record Flight(int id, int keys) implements CustomPacketPayload {
        static final Type<Flight> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacticalTeamNeoForge121.MOD_ID, "flight"));
        static final StreamCodec<RegistryFriendlyByteBuf, Flight> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Flight::id, ByteBufCodecs.VAR_INT, Flight::keys, Flight::new);

        @Override public Type<Flight> type() { return TYPE; }
    }

    public record State(CompoundTag tag) implements CustomPacketPayload {
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = ByteBufCodecs.COMPOUND_TAG
                .map(State::new, State::tag)
                .cast();

        @Override
        public CustomPacketPayload.Type<State> type() {
            return STATE_TYPE;
        }
    }
}
