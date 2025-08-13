package net.ezkidtrix.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public class multiplayer_buttonClient implements ClientModInitializer {
    private static volatile boolean openedFromPause = false;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof GameMenuScreen) {
                List<ClickableWidget> buttons = Screens.getButtons(screen);
                int maxBottom = -1;
                for (ClickableWidget w : buttons) {
                    try {
                        int bottom = w.getY() + w.getHeight();
                        if (bottom > maxBottom) maxBottom = bottom;
                    } catch (Throwable t) {}
                }

                int y = maxBottom >= 0 ? maxBottom + 4 : screen.height / 4;
                int x = buttons.get(1).getWidth();

                ButtonWidget mpButton = ButtonWidget.builder(Text.translatable("menu.multiplayer"), btn -> {
                    openedFromPause = true;
                    client.setScreen(new MultiplayerScreen(screen));
                }).dimensions(x, y, 200, 20).build();
                buttons.add(mpButton);
            }

            try {
                String className = screen.getClass().getName().toLowerCase();
                if (openedFromPause && (className.contains("multiplayer") || className.contains("multiplayerscreen"))) {
                    ButtonWidget originalJoin = null;
                    try {
                        Field joinField = screen.getClass().getDeclaredField("buttonJoin");
                        joinField.setAccessible(true);
                        Object obj = joinField.get(screen);
                        if (obj instanceof ButtonWidget) originalJoin = (ButtonWidget) obj;
                    } catch (NoSuchFieldException ignored) {}

                    List<ClickableWidget> buttons = Screens.getButtons(screen);

                    if (originalJoin == null) {
                        for (ClickableWidget w : buttons) {
                            if (w instanceof ButtonWidget) {
                                Text msg = ((ButtonWidget) w).getMessage();
                                String s = msg == null ? "" : msg.toString().toLowerCase();
                                if (s.contains("join") || s.contains("connect")) {
                                    originalJoin = (ButtonWidget) w;
                                    break;
                                }
                            }
                        }
                    }

                    if (originalJoin != null) {
                        final ButtonWidget oldJoin = originalJoin;
                        final int idx = buttons.indexOf(oldJoin);
                        ButtonWidget newJoin = ButtonWidget.builder(oldJoin.getMessage(), b -> {
                            MinecraftClient mc = MinecraftClient.getInstance();
                            try {
                                mc.disconnect();
                                try {
                                    if (screen instanceof MultiplayerScreen) {
                                        ((MultiplayerScreen) screen).connect();
                                    } else {
                                        Method connectMethod = screen.getClass().getMethod("connect");
                                        connectMethod.invoke(screen);
                                    }
                                } catch (NoSuchMethodException reflectEx) {
                                    Method m = screen.getClass().getDeclaredMethod("connect");
                                    m.setAccessible(true);
                                    m.invoke(screen);
                                }
                            } catch (Throwable t) {
                                t.printStackTrace();
                            }
                        }).dimensions(oldJoin.getX(), oldJoin.getY(), oldJoin.getWidth(), oldJoin.getHeight()).build();

                        if (idx >= 0) buttons.set(idx, newJoin);
                        else buttons.add(newJoin);
                    }

                    openedFromPause = false;
                }
            } catch (Throwable t) {
                t.printStackTrace();
                openedFromPause = false;
            }
        });
    }
}