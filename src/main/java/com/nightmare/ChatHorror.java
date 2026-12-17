package com.nightmare;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.*;

/** Чат-хоррор: монстр отвечает в чате, шепчет сюжет и иногда вбрасывает случайные сообщения. */
public class ChatHorror {
    private static final Random RNG = new Random();

    /** Сюжет: каждая глава открывается проклятой куклой. */
    public static final String[] STORY = {
        "Вы пришли сюда не случайно. Я звал вас.",
        "Эта деревня была под вами. Её засыпали, чтобы забыть.",
        "Нас было семеро. Вернулись не все.",
        "Найдите колокол. Не звоните в него ночью.",
        "Один из вас уже слышал мой голос во сне.",
        "Выход есть. Но кто-то останется вместо вас."
    };
    private static int stage = 0;

    /** Случайные сообщения в общем чате. Добавляй свои строки сюда. */
    private static final String[] RANDOM_CHAT = {
        "Артем, закрой свой ебасос.",
        "Кто-то из вас дышит слишком громко.",
        "Не оборачивайся.",
        "Он стоит рядом с тем, кто сейчас молчит."
    };

    private static final Map<String, String[]> REPLIES = new LinkedHashMap<>();
    static {
        REPLIES.put("привет", new String[]{"Я слышу тебя. Давно.", "Не здоровайся. Просто беги."});
        REPLIES.put("кто ты", new String[]{"Тот, кто смотрит.", "Тот, кого вы здесь забыли."});
        REPLIES.put("помог", new String[]{"Никто не придёт.", "Помощь уже была. Это было давно."});
        REPLIES.put("где", new String[]{"Ближе, чем ты думаешь.", "За спиной."});
        REPLIES.put("не боюсь", new String[]{"Это ненадолго.", "Сердце стучит громко. Я слышу."});
        REPLIES.put("выход", new String[]{"Выход там, где вы вошли. Только его больше нет."});
    }
    private static final String[] DEFAULT_REPLIES = {
        "...", "Продолжай говорить. Мне интересно.", "Я запомнил это.", "Громче."
    };

    private record Pending(int due, String text) {}
    private static final List<Pending> queue = new ArrayList<>();
    private static int nextRandom = 6000;

    public static void register() {
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            if (!watcherNear(sender)) return;
            String text = message.getSignedContent().toLowerCase(Locale.ROOT);
            String[] pool = DEFAULT_REPLIES;
            for (var e : REPLIES.entrySet()) {
                if (text.contains(e.getKey())) { pool = e.getValue(); break; }
            }
            MinecraftServer s = sender.getServer();
            queue.add(new Pending(s.getTicks() + 40 + RNG.nextInt(60), pool[RNG.nextInt(pool.length)]));
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int t = server.getTicks();
            queue.removeIf(p -> {
                if (t >= p.due) { say(server, p.text); return true; }
                return false;
            });
            if (t >= nextRandom && !server.getPlayerManager().getPlayerList().isEmpty()) {
                String line = RANDOM_CHAT[RNG.nextInt(RANDOM_CHAT.length)];
                server.getPlayerManager().broadcast(Text.literal("§8<§4?§8> §7" + line), false);
                nextRandom = t + 3600 + RNG.nextInt(9600);
            }
        });
    }

    public static void say(MinecraftServer server, String text) {
        server.getPlayerManager().broadcast(
            Text.literal("<Наблюдатель> ").formatted(Formatting.DARK_RED)
                .append(Text.literal(text).formatted(Formatting.GRAY, Formatting.ITALIC)), false);
    }

    public static void advanceStory(MinecraftServer server) {
        say(server, STORY[Math.min(stage, STORY.length - 1)]);
        stage++;
    }

    private static boolean watcherNear(ServerPlayerEntity p) {
        return !p.getServerWorld().getEntitiesByType(ModEntities.WATCHER,
            p.getBoundingBox().expand(64), (Entity e) -> true).isEmpty();
    }
}
