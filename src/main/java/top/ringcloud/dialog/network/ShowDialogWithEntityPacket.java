package top.ringcloud.dialog.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.ringcloud.dialog.Dialog;
import top.ringcloud.dialog.DialogManager;

/**
 * 服务端向客户端发送带说话实体信息的对话显示包 (S2C)。
 * 从 VNDialog 1.20.1 移植。
 */
public record ShowDialogWithEntityPacket(String dialogId, String dialogJson, int speakerEntityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ShowDialogWithEntityPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Dialog.MODID, "show_dialog_with_entity_packet"));

    public static final StreamCodec<FriendlyByteBuf, ShowDialogWithEntityPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ShowDialogWithEntityPacket::dialogId,
            ByteBufCodecs.STRING_UTF8,
            ShowDialogWithEntityPacket::dialogJson,
            ByteBufCodecs.VAR_INT,
            ShowDialogWithEntityPacket::speakerEntityId,
            ShowDialogWithEntityPacket::new
    );

    public static void handleClient(final ShowDialogWithEntityPacket message, final IPayloadContext context) {
        context.enqueueWork(() -> Minecraft.getInstance().execute(() -> {
            if (message.dialogJson() != null && !message.dialogJson().isEmpty()) {
                DialogManager.getInstance().receiveAndShowPlayerSpecificDialogWithEntity(
                        message.dialogId(), message.dialogJson(), message.speakerEntityId());
            } else {
                Dialog.LOGGER.warn("ShowDialogWithEntityPacket received for id '{}' but dialogJson is empty.", message.dialogId());
            }
        }));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
