package com.vexium.brand;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class BrandPlugin extends JavaPlugin implements Listener {
    private String brand;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        brand = getConfig().getString("brand", "VexiumFolia (SchengenVelocity)");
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
            Class<?> brandCls = Class.forName("net.minecraft.network.protocol.common.custom.BrandPayload");
            Class<?> payloadCls = Class.forName("net.minecraft.network.protocol.common.custom.CustomPacketPayload");
            Class<?> packetCls = Class.forName("net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket");
            Class<?> basePacketCls = Class.forName("net.minecraft.network.protocol.Packet");

            Object payload = brandCls.getConstructor(String.class).newInstance(brand);
            Object packet = packetCls.getConstructor(payloadCls).newInstance(payload);

            Object handle = p.getClass().getMethod("getHandle").invoke(p);
            Object conn = handle.getClass().getField("connection").get(handle);
            conn.getClass().getMethod("send", basePacketCls).invoke(conn, packet);
        } catch (Throwable ex) {
            getLogger().warning("Gagal kirim brand: " + ex);
        }
    }
}
