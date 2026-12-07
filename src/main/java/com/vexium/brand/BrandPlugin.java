package com.vexium.brand;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class BrandPlugin extends JavaPlugin implements Listener {
    private static final String CHANNEL = "minecraft:brand";
    private byte[] payload;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        payload = encode(getConfig().getString("brand", "VexiumFolia (SchengenVelocity)"));
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("VexiumBrand aktif.");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        p.getScheduler().runDelayed(this, t -> send(p), null, 20L);
    }

    private void send(Player p) {
        try {
            p.getClass().getMethod("addChannel", String.class).invoke(p, CHANNEL);
        } catch (Throwable ex) {
            getLogger().warning("addChannel gagal: " + ex);
        }
        p.sendPluginMessage(this, CHANNEL, payload);
    }

    private static byte[] encode(String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int v = b.length;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v);
        out.write(b, 0, b.length);
        return out.toByteArray();
    }
}
