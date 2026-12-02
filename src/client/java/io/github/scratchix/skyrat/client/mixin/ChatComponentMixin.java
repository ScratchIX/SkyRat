package io.github.scratchix.skyrat.client.mixin;

import io.github.scratchix.skyrat.client.core.chat.ChatMessageHistory;
import io.github.scratchix.skyrat.client.core.chat.CompactMessage;
import io.github.scratchix.skyrat.client.core.chat.GuiMessageDuck;
import io.github.scratchix.skyrat.client.core.module.Module;
import io.github.scratchix.skyrat.client.core.module.ModuleManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {

    @Unique
    private static final ChatMessageHistory skyrat$history =
            new ChatMessageHistory();

    @Unique
    private static final ThreadLocal<CompactMessage> skyrat$pendingMessage =
            new ThreadLocal<>();

    @ModifyVariable(
            method = "addMessage",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Component skyrat$compactMessage(Component contents) {
        Module module = ModuleManager.getModule("No Chat Spam");

        if (module == null || !module.isEnabled()) {
            skyrat$pendingMessage.remove();
            return contents;
        }

        skyrat$history.prune();
        CompactMessage message = skyrat$history.compact(contents);
        skyrat$pendingMessage.set(message);

        if (message.shouldCompact()) {
            return contents.copy().append(
                    Component.literal(" (" + message.getTimesSeen() + ")")
                            .withStyle(ChatFormatting.GRAY)
            );
        }

        return contents;
    }

    @Redirect(
            method = "addMessage",
            at = @At(
                    value = "NEW",
                    target = "(ILnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)Lnet/minecraft/client/multiplayer/chat/GuiMessage;"
            )
    )
    private GuiMessage skyrat$associateMessage(
            int addedTime,
            Component content,
            MessageSignature signature,
            GuiMessageSource source,
            GuiMessageTag tag
    ) {
        GuiMessage message = new GuiMessage(
                addedTime,
                content,
                signature,
                source,
                tag
        );

        CompactMessage compactMessage = skyrat$pendingMessage.get();

        if (compactMessage != null) {
            compactMessage.setLastLine(message);
        }

        skyrat$pendingMessage.remove();

        return message;
    }

    @Redirect(
            method = "addMessageToDisplayQueue",
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/client/multiplayer/chat/GuiMessage;Lnet/minecraft/util/FormattedCharSequence;Z)Lnet/minecraft/client/multiplayer/chat/GuiMessage$Line;"
            )
    )
    private GuiMessage.Line skyrat$associateLine(
            GuiMessage parent,
            FormattedCharSequence content,
            boolean endOfEntry
    ) {
        GuiMessage.Line line = new GuiMessage.Line(
                parent,
                content,
                endOfEntry
        );

        ((GuiMessageDuck) (Object) parent).skyrat$getLines().add(line);

        return line;
    }

    @Inject(method = "clearMessages", at = @At("TAIL"))
    private void skyrat$clearHistory(
            boolean history,
            CallbackInfo ci
    ) {
        skyrat$history.clear();
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"))
    private void skyrat$clearTrackedLines(CallbackInfo ci) {
        ChatComponentAccessor accessor = (ChatComponentAccessor) this;

        for (GuiMessage message : accessor.skyrat$getAllMessages()) {
            ((GuiMessageDuck) (Object) message).skyrat$getLines().clear();
        }
    }
}
