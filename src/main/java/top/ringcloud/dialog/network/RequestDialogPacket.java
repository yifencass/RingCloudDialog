package top.ringcloud.dialog.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.ringcloud.dialog.Dialog;
import top.ringcloud.dialog.DialogManager;
import top.ringcloud.dialog.model.DialogSequence;

/**
 * 客户端向服务端请求特定对话数据的网络包 (C2S).
 */
public record RequestDialogPacket(String dialogId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestDialogPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Dialog.MODID, "request_dialog_packet"));

    public RequestDialogPacket(String dialogId) {
        this.dialogId = dialogId;
    }

    public static final StreamCodec<FriendlyByteBuf, RequestDialogPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        RequestDialogPacket::dialogId,
        RequestDialogPacket::new
    );

    public String getDialogId() {
        return dialogId;
    }

    /**
     * 处理接收到的包 (在服务端执行)。
     */
    public static void handleServer(final RequestDialogPacket message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer sender = (ServerPlayer) context.player();
            if (sender != null) {
                DialogManager dialogManager = DialogManager.getInstance();
                DialogSequence sequence = dialogManager.getDialogSequence(message.dialogId);
                if (sequence != null) {
                    // 与 /dialog show 使用同一套按玩家过滤的逻辑，避免绕过 visibility_command 和全局跳过策略。
                    DialogSequence playerSequence = dialogManager.createPlayerSpecificSequence(sequence, sender, sender.getServer());
                    if (playerSequence == null) {
                        Dialog.LOGGER.warn("Failed to prepare requested dialog '{}' for {}.", message.dialogId, sender.getName().getString());
                        return;
                    }
                    // 使用与加载时一致的 Gson（包含 command/commands 兼容适配器）
                    String dialogJson = DialogManager.GSON.toJson(playerSequence);
                    // 发送包含对话数据的包回客户端
                    NetworkHandler.sendDialogDataToPlayer(sender, message.dialogId, dialogJson);
                } else {
                    top.ringcloud.dialog.Dialog.LOGGER.warn("Player {} requested dialog '{}' which was not found on the server.", sender.getName().getString(), message.dialogId);
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
       return TYPE;
    }
}
