package ru.javaroot.javachats.list;

import io.papermc.paper.advancement.AdvancementDisplay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.advancement.Advancement;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import ru.javaroot.javachats.cfg.AdvCfg;
import ru.javaroot.javachats.cfg.Cfg;
import ru.javaroot.javachats.cfg.Msg;
import ru.javaroot.javachats.plat.Hex;

import java.util.function.Supplier;

public final class AdvList implements Listener {
    private final Supplier<Cfg> cfgSupplier;
    private final Supplier<Msg> msgSupplier;
    private final Supplier<AdvCfg> advSupplier;

    public AdvList(Supplier<Cfg> cfgSupplier, Supplier<Msg> msgSupplier, Supplier<AdvCfg> advSupplier) {
        this.cfgSupplier = cfgSupplier;
        this.msgSupplier = msgSupplier;
        this.advSupplier = advSupplier;
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        if (!cfgSupplier.get().advancementsEnabled()) {
            return;
        }
        Advancement adv = event.getAdvancement();
        AdvancementDisplay display = adv.getDisplay();
        if (display == null || !display.doesAnnounceToChat()) {
            return;
        }
        Msg msg = msgSupplier.get();
        String template = msg.text(templatePath(display.frame()));
        if (template == null || template.isBlank()) {
            return;
        }
        AdvCfg advCfg = advSupplier.get();
        String advKey = adv.getKey().asString();
        String pathKey = adv.getKey().getKey();
        Component title = advCfg.resolveTitle(advKey, pathKey, display.title());
        Component desc = advCfg.resolveDescription(advKey, pathKey, display.description());

        String prepared = template.replace("%player%", event.getPlayer().getName());
        event.message(render(prepared, title, desc, msg.text("advancements.hover")));
    }

    static Component render(String template, Component title, Component desc, String hoverTemplate) {
        Component advPart = attachHover(title, desc, hoverTemplate);
        int idx = template.indexOf("%advancement%");
        if (idx < 0) {
            return Hex.parse(template);
        }
        String before = template.substring(0, idx);
        String after = template.substring(idx + "%advancement%".length());
        Component styledAdv = applyFallbackColor(before, advPart);
        return Hex.parse(before).append(styledAdv).append(Hex.parse(after));
    }

    private static Component attachHover(Component title, Component desc, String hoverTemplate) {
        if (desc == null || desc.equals(Component.empty()) || hoverTemplate == null || hoverTemplate.isBlank()) {
            return title;
        }
        int idx = hoverTemplate.indexOf("%description%");
        Component hoverText;
        if (idx < 0) {
            hoverText = Hex.parse(hoverTemplate);
        } else {
            String before = hoverTemplate.substring(0, idx);
            String after = hoverTemplate.substring(idx + "%description%".length());
            hoverText = Hex.parse(before).append(applyFallbackColor(before, desc)).append(Hex.parse(after));
        }
        return title.hoverEvent(HoverEvent.showText(hoverText));
    }

    private static Component applyFallbackColor(String before, Component target) {
        if (target.color() != null) {
            return target;
        }
        String active = Hex.activeColors(before);
        if (active.isEmpty()) {
            return target;
        }
        Component carrier = Hex.parse(active);
        return Component.empty().style(carrier.style()).append(target);
    }

    private static String templatePath(AdvancementDisplay.Frame frame) {
        return switch (frame) {
            case GOAL -> "advancements.goal";
            case CHALLENGE -> "advancements.challenge";
            case TASK -> "advancements.task";
        };
    }
}
