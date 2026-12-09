package pieChartControls.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import frostyLib.util.Keybind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.util.profiling.Zone;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.Cancellable;
import pieChartControls.Config;
import pieChartControls.Main;
import pieChartControls.accessor.PieChartAccessor;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Mixin(ProfilerPieChart.class)
public abstract class PieChartMixin implements PieChartAccessor {
    @Final @Shadow private Font font;
    @Shadow private ProfileResults profilerPieChartResults;
    @Shadow private String profilerTreePath;
    @Shadow private int bottomOffset;

    @Unique private final DecimalFormat decimalFormat = new DecimalFormat("##0.00") {{
        setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
    }};

    @Inject(method = "profilerPieChartKeyPress", at = @At("HEAD"), cancellable = true) public void profilerPieChartKeyPress(int key, CallbackInfo ci) {
        ci.cancel();
    }

    @Unique private int darken(int color) {
        return color & 0xFF000000 | (int) (.5 * (color >> 16 & 0xFF)) << 16 | (int) (.5 * (color >> 8 & 0xFF)) << 8 | (int) (.5 * (color & 0xFF));
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true) public void extractRenderState(GuiGraphicsExtractor graphics/*? if >=26.3-* {*/, int scaledScreenWidth, int scaledScreenHeight/*?}*/, CallbackInfo ci) {
        ci.cancel();
        if (profilerPieChartResults != null) {
            int right = /*? if <26.3-* {*//*graphics.guiWidth()*//*?} else {*/scaledScreenWidth/*?}*/ - 10;
            int left = right - 210;
            int statsTop;
            int bottom = /*? if <26.3-* {*//*graphics.guiHeight()*//*?} else {*/scaledScreenHeight/*?}*/ - bottomOffset - 5;
            boolean active = Config.activationMode == Config.ActivationMode.Simultaneous || Main.active || !Config.indicateInactivity.bool;
            List<ResultField> fields;
            try (Zone zone = Profiler.get().zone("getResults")) {
                fields = profilerPieChartResults.getTimes(profilerTreePath);
            }
            try (Zone zone = Profiler.get().zone("global")) {
                double globalPercentage = fields.removeFirst().globalPercentage;
                statsTop = bottom - fields.size() * font.lineHeight;
                Component prefix = "root".equals(profilerTreePath) ? Component.empty()
                    : Config.controlScheme == Config.ControlScheme.Vanilla ? Component.literal("0")
                    : Config.controlScheme == Config.ControlScheme.Hotkeys ? Config.controlsHotkeysBack.getDisplayName()
                    : Config.controlScheme == Config.ControlScheme.Custom ? Config.controlsCustomBack.getDisplayName()
                    : Config.displayNavigationKeys == Config.DisplayNavigationKeys.None ? Component.literal("<") : Config.controlsNavigateBack.getDisplayName();
                int prefixWidth = font.width(prefix);
                List<String> pathLines = new ArrayList<>(List.of("root"));
                String[] path = profilerTreePath.substring(4).split("\u001E");
                for (int i = 1; i < path.length; i++) {
                    if (font.width(pathLines.getLast() + "." + path[i]) > 170 - prefixWidth) {
                        pathLines.add("." + path[i]);
                    } else {
                        pathLines.set(pathLines.size() - 1, pathLines.getLast() + "." + path[i]);
                    }
                }
                graphics.fill(left - 5, statsTop - 125 - pathLines.size() * font.lineHeight, right + 5, bottom + 5, 0x90505050);
                graphics.text(font, prefix, left - 2, statsTop - 120 - pathLines.size() * font.lineHeight, active ? 0xFFFFFFFF : darken(0xFFFFFFFF));
                for (int i = 0; i < pathLines.size(); i++) {
                    graphics.text(font, pathLines.get(i), left + prefixWidth, statsTop - 120 - (pathLines.size() - i) * font.lineHeight, CommonColors.WHITE);
                }
                String usage = decimalFormat.format(globalPercentage) + "%";
                graphics.text(font, usage, right - font.width(usage), statsTop - 129, CommonColors.WHITE);
            }
            try (Zone zone = Profiler.get().zone("pie")) {
                graphics.profilerChart(fields, left, statsTop - 119, right, statsTop - 5);
            }
            try (Zone zone = Profiler.get().zone("categories")) {
                selected = Math.max(Math.min(selected, fields.size() - 1), 0);
                int x = Math.max(font.width("?"), Config.accessEmpty.bool ? 0 : font.width("-"));
                List<Component> prefixes = new ArrayList<>();
                if (Config.controlScheme == Config.ControlScheme.Navigate) {
                    if (Config.displayNavigationKeys == Config.DisplayNavigationKeys.All) {
                        x = Math.max(x, font.width(Config.controlsNavigateUp.getDisplayName()));
                        x = Math.max(x, font.width(Config.controlsNavigateDown.getDisplayName()));
                        x = Math.max(x, font.width(Config.controlsNavigateSelect.getDisplayName()) + 2 + Math.max(font.width("?"), Math.max(font.width(">"), Config.accessEmpty.bool ? 0 : font.width("-"))));
                    } else {
                        x = Math.max(x, font.width(">"));
                    }
                } else {
                    for (int i = 0; i < Math.min(Config.controlScheme == Config.ControlScheme.Custom ? Config.controlsCustomKeybinds.size() : 9, fields.size()); ++i) {
                        Component prefix = Config.controlScheme == Config.ControlScheme.Vanilla ? Component.literal(i + 1 + "") : (Config.controlScheme == Config.ControlScheme.Hotkeys ? Keybind.key(Minecraft.getInstance().options.keyHotbarSlots[i]) : Config.controlsCustomKeybinds.get(i)).getDisplayName();
                        prefixes.add(prefix);
                        x = Math.max(x, font.width(prefix));
                    }
                }
                if (Config.activationMode != Config.ActivationMode.Simultaneous && Config.displayActivationKeybind.bool) {
                    graphics.text(font, Config.activationKeybind.getDisplayName(), left - 2, statsTop - 2 - font.lineHeight, 0xFFDDDDDD);
                }
                for (int i = 0; i < fields.size(); ++i) {
                    int y = statsTop + i * font.lineHeight;
                    ResultField timing = fields.get(i);
                    if (Config.controlScheme == Config.ControlScheme.Navigate) {
                        if (Config.displayNavigationKeys == Config.DisplayNavigationKeys.All && i + 1 == selected) {
                            graphics.text(font, Config.controlsNavigateUp.getDisplayName(), left - 2, y, active ? timing.getColor() : darken(timing.getColor()));
                        } else if (i == selected) {
                            String symbol = "?";
                            if (!"unspecified".equals(timing.name)) {
                                symbol = ">";
                                if (!Config.accessEmpty.bool) {
                                    try (Zone zone1 = Profiler.get().zone("getResults")) {
                                        List<ResultField> children = profilerPieChartResults.getTimes(profilerTreePath + "\u001E" + timing.name);
                                        if (children.size() < 2 || children.size() == 2 && "unspecified".equals(children.get(1).name)) {
                                            symbol = "-";
                                        }
                                    }
                                }
                            }
                            if (Config.displayNavigationKeys == Config.DisplayNavigationKeys.All) {
                                graphics.text(font, Config.controlsNavigateSelect.getDisplayName(), left - 2, y, active ? timing.getColor() : darken(timing.getColor()));
                                graphics.text(font, symbol, left + font.width(Config.controlsNavigateSelect.getDisplayName()), y, active ? timing.getColor() : darken(timing.getColor()));
                            } else {
                                graphics.text(font, symbol, left - 2, y, active ? timing.getColor() : darken(timing.getColor()));
                            }
                        } else if (Config.displayNavigationKeys == Config.DisplayNavigationKeys.All && i - 1 == selected) {
                            graphics.text(font, Config.controlsNavigateDown.getDisplayName(), left - 2, y, active ? timing.getColor() : darken(timing.getColor()));
                        }
                    } else if (i < prefixes.size()) {
                        Component symbol = Component.literal("?");
                        if (!"unspecified".equals(timing.name)) {
                            symbol = prefixes.get(i);
                            if (!Config.accessEmpty.bool) {
                                try (Zone zone1 = Profiler.get().zone("getResults")) {
                                    List<ResultField> children = profilerPieChartResults.getTimes(profilerTreePath + "\u001E" + timing.name);
                                    if (children.size() < 2 || children.size() == 2 && "unspecified".equals(children.get(1).name)) {
                                        symbol = Component.literal("-");
                                    }
                                }
                            }
                        }
                        graphics.text(font, symbol, left - 2, y, active ? timing.getColor() : darken(timing.getColor()));
                    }
                    graphics.text(font, timing.name, left + x, y, timing.getColor());
                    String sectionUsage = decimalFormat.format(timing.percentage) + "%";
                    graphics.text(font, sectionUsage, right - font.width(sectionUsage) - 50, y, timing.getColor());
                    String totalUsage = decimalFormat.format(timing.globalPercentage) + "%";
                    graphics.text(font, totalUsage, right - font.width(totalUsage), y, timing.getColor());
                }
            }
        }
    }

    @Unique private int selected = 0;

    @Override @Unique public void pieChartControls$onKey(int action, InputWithModifiers event, Cancellable c) {
        if (!Minecraft.getInstance().textInputManager().textInputEnabled && Minecraft.getInstance().getDebugOverlay().showProfilerChart()) {
            if (Keybind.matches(event, Config.activationKeybind)) {
                if (Config.activationMode == Config.ActivationMode.Hold) {
                    if (action == InputConstants.PRESS) {
                        Main.active = true;
                    } else if (action == InputConstants.RELEASE) {
                        Main.active = false;
                    }
                } else if (Config.activationMode == Config.ActivationMode.Toggle && action == InputConstants.PRESS) {
                    Main.active = !Main.active;
                }
            } else if ((action == InputConstants.PRESS || action == InputConstants.REPEAT) && (Config.activationMode == Config.ActivationMode.Simultaneous || Main.active)) {
                boolean acted = false;
                if (Config.controlScheme == Config.ControlScheme.Vanilla) {
                    if (Keybind.matches(event, InputConstants.getKey("key.keyboard.0"))) {
                        pieChartControls$back();
                        acted = true;
                    } else {
                        int index = Keybind.index(event, InputConstants.getKey("key.keyboard.1"), InputConstants.getKey("key.keyboard.2"), InputConstants.getKey("key.keyboard.3"), InputConstants.getKey("key.keyboard.4"), InputConstants.getKey("key.keyboard.5"), InputConstants.getKey("key.keyboard.6"), InputConstants.getKey("key.keyboard.7"), InputConstants.getKey("key.keyboard.8"), InputConstants.getKey("key.keyboard.9"));
                        if (index > -1) {
                            pieChartControls$select(index);
                            acted = true;
                        }
                    }
                } else if (Config.controlScheme == Config.ControlScheme.Hotkeys) {
                    if (Keybind.matches(event, Config.controlsHotkeysBack)) {
                        pieChartControls$back();
                        acted = true;
                    } else {
                        for (int i = 0; i < Minecraft.getInstance().options.keyHotbarSlots.length; i++) {
                            if (Keybind.matches(event, Minecraft.getInstance().options.keyHotbarSlots[i])) {
                                pieChartControls$select(i);
                                acted = true;
                            }
                        }
                    }
                } else if (Config.controlScheme == Config.ControlScheme.Custom) {
                    if (Keybind.matches(event, Config.controlsCustomBack)) {
                        pieChartControls$back();
                        acted = true;
                    } else {
                        int index = Keybind.index(event, Config.controlsCustomKeybinds);
                        if (index > -1) {
                            pieChartControls$select(index);
                            acted = true;
                        }
                    }
                } else if (Keybind.matches(event, Config.controlsNavigateUp)) {
                    selected--;
                    acted = true;
                } else if (Keybind.matches(event, Config.controlsNavigateDown)) {
                    selected++;
                    acted = true;
                } else if (Keybind.matches(event, Config.controlsNavigateBack)) {
                    pieChartControls$back();
                    acted = true;
                } else if (Keybind.matches(event, Config.controlsNavigateSelect)) {
                    pieChartControls$select(selected);
                    acted = true;
                }
                if (acted && Config.activationMode != Config.ActivationMode.Simultaneous) {
                    c.cancel();
                }
            }
        }
    }

    @Unique private void pieChartControls$select(int index) {
        if (profilerPieChartResults != null) {
            List<ResultField> fields = profilerPieChartResults.getTimes(profilerTreePath);
            if (index + 1 < fields.size() && !"unspecified".equals(fields.get(index + 1).name)) {
                if (!Config.accessEmpty.bool) {
                    List<ResultField> children = profilerPieChartResults.getTimes(profilerTreePath + "\u001E" + fields.get(index + 1).name);
                    if (children.size() < 2 || children.size() == 2 && "unspecified".equals(children.get(1).name)) {
                        return;
                    }
                }
                profilerTreePath += "\u001E" + fields.get(index + 1).name;
                selected = 0;
            }
        }
    }

    @Unique private void pieChartControls$back() {
        if (profilerPieChartResults != null && !"root".equals(profilerTreePath)) {
            String parent = profilerTreePath.replaceFirst("\u001E[^\u001E]*$", "");
            List<ResultField> fields = profilerPieChartResults.getTimes(parent);
            String selectedName = profilerTreePath.replaceFirst(".*\u001E", "");
            for (int i = 0; i + 1 < fields.size(); i++) {
                if (selectedName.equals(fields.get(i + 1).name)) {
                    profilerTreePath = parent;
                    selected = i;
                    return;
                }
            }
        }
    }
}
