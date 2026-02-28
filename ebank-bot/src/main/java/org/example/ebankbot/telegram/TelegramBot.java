package org.example.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import org.example.ebankbot.agents.EbankAIAgent;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${telegram.token}")
    private String telegramBotToken;

    private final EbankAIAgent aiAgent;

    public TelegramBot(EbankAIAgent aiAgent) {
        this.aiAgent = aiAgent;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (!update.hasMessage()) return;

            String messageText = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();

            List<PhotoSize> photos = update.getMessage().getPhoto();
            List<Media> mediaList = new ArrayList<>();

            String caption = null;

            if (photos != null && !photos.isEmpty()) {
                caption = update.getMessage().getCaption();
                if (caption == null) caption = "What do you see in this image?";

                for (PhotoSize ps : photos) {
                    GetFile getFile = new GetFile(ps.getFileId());
                    File file = execute(getFile);

                    String fileUrl =
                            "https://api.telegram.org/file/bot"
                                    + getBotToken()
                                    + "/"
                                    + file.getFilePath();

                    mediaList.add(
                            Media.builder()
                                    .id(ps.getFileId())
                                    .mimeType(MimeTypeUtils.IMAGE_JPEG)
                                    .data(new UrlResource(new URL(fileUrl)))
                                    .build()
                    );
                }
            }

            String query = (messageText != null) ? messageText : caption;

            UserMessage userMessage = UserMessage.builder()
                    .text(query)
                    .media(mediaList)
                    .build();

            sendTyping(chatId);

            String answer = aiAgent.chat(new Prompt(userMessage));
            sendMessage(chatId, answer);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBotUsername() {
        return "ENSETAIBot";
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    private void sendMessage(Long chatId, String text) throws TelegramApiException {
        execute(new SendMessage(chatId.toString(), text));
    }

    private void sendTyping(Long chatId) throws TelegramApiException {
        SendChatAction action = new SendChatAction();
        action.setChatId(chatId.toString());
        action.setAction(ActionType.TYPING);
        execute(action);
    }
}