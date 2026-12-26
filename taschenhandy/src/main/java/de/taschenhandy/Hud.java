package de.taschenhandy;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Locale;

public final class Hud {
    private Hud() {}

    /** Oben links: Titel, Fortschritt und Restzeit. */
    private static void nowPlaying(GuiGraphics g, Minecraft mc) {
        long length = Math.max(1, Music.length()), played = Math.max(0, Math.min(length, Music.played()));
        String title = mc.font.plainSubstrByWidth(Music.playing.replace(".mp3", "").replace('_', ' '), 132);
        long rest = (length - played) / 1000;
        g.fill(4, 4, 150, 38, 0xC0121212);
        g.fill(9, 9, 13, 13, 0xFF1DB954);
        g.drawString(mc.font, title, 16, 7, 0xFFFFFFFF, false);
        g.fill(9, 20, 145, 23, 0xFF535353);
        g.fill(9, 20, 9 + (int) (136 * played / length), 23, 0xFF1DB954);
        g.drawString(mc.font, String.format(Locale.ROOT, "%d:%02d", played / 60000, played / 1000 % 60), 9, 27, 0xFFB3B3B3, false);
        String left = String.format(Locale.ROOT, "-%d:%02d", rest / 60, rest % 60);
        g.drawString(mc.font, left, 145 - mc.font.width(left), 27, 0xFFB3B3B3, false);
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (Music.active() && Handy.mode != Handy.Mode.CAMERA && (mc.screen == null || mc.screen instanceof PhoneScreen))
            nowPlaying(g, mc);
        if (mc.screen != null) return;
        int w = g.guiWidth(), h = g.guiHeight();
        if (Handy.mode == Handy.Mode.CAMERA) {
            // In F5 gibt es kein 3D-Gehaeuse: Bildausschnitt als Rahmen anzeigen
            if (!mc.options.getCameraType().isFirstPerson()) {
                int[] f = Photos.frame(w, h);
                // dunkles Kameragehaeuse wie in der normalen Ansicht
                int t = Math.max(6, f[3] / 14), body = 0xFF27272A;
                int left = f[0] - t, top = f[1] - t, right = f[0] + f[2] + 2 * t, bottom = f[1] + f[3] + t;
                g.fill(left, top, right, f[1], body);
                g.fill(left, f[1] + f[3], right, bottom, body);
                g.fill(left, f[1], f[0], f[1] + f[3], body);
                g.fill(f[0] + f[2], f[1], right, f[1] + f[3], body);
                int mid = f[1] + f[3] / 2;
                g.fill(f[0] + f[2] + t / 2, mid - t, right - t / 2, mid + t, 0xFFFFFFFF); // Ausloeser
                g.fill(right - 4 * t, top - t / 3, right - 2 * t, top, 0xFF71717A);
            }
            // Sucherecken
            for (int x : new int[]{20, w - 50}) g.fill(x, 20, x + 30, 22, 0xFFFFFFFF);
            for (int x : new int[]{20, w - 50}) g.fill(x, h - 52, x + 30, h - 50, 0xFFFFFFFF);
            for (int x : new int[]{20, w - 22}) g.fill(x, 20, x + 2, 50, 0xFFFFFFFF);
            for (int x : new int[]{20, w - 22}) g.fill(x, h - 80, x + 2, h - 50, 0xFFFFFFFF);
            String shot = TaschenhandyClient.photo.isUnbound() ? L.t("Mitte", "Middle")
                    : TaschenhandyClient.photo.getTranslatedKeyMessage().getString();
            g.drawCenteredString(mc.font, shot + L.t(": Ausloesen  Linksklick: Foto/Video  Rad: Zoom  F5  Z: zurueck  ",
                    ": shoot  Left click: photo/video  Wheel: zoom  F5  Z: back  ")
                    + String.format(Locale.GERMANY, "%.1fx", Handy.zoom), w / 2, 8, 0xFFFFFFFF);
            g.drawCenteredString(mc.font, L.t("FOTO", "PHOTO"), w / 2 - 30, h - 62, Handy.videoMode ? 0xFFA1A1AA : 0xFFFDE047);
            g.drawCenteredString(mc.font, "VIDEO", w / 2 + 30, h - 62, Handy.videoMode ? 0xFFFDE047 : 0xFFA1A1AA);
            if (Video.recording()) g.drawCenteredString(mc.font, "REC", w / 2, 22, 0xFFEF4444);
        } else if (Handy.mode == Handy.Mode.CLOSED && Net.call != null && Net.call.incoming()) {
            g.drawCenteredString(mc.font, L.t("Anruf von ", "Call from ") + Net.call.name() + L.t(" - Z druecken", " - press Z"), w / 2, 12, 0xFFFDE047);
        }
    }
}
