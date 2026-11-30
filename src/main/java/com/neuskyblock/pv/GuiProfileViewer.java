package com.neuskyblock.pv;

import com.neuskyblock.data.ProfileManager;
import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.pv.page.ErrorFallbackPage;
import com.neuskyblock.pv.render.PvDraw;
import com.neuskyblock.pv.render.PvTextures;
import com.neuskyblock.pv.render.TooltipScrollState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class GuiProfileViewer extends Screen {
    public static final int SIZE_X = 431;
    public static final int SIZE_Y = 202;

    private int guiLeft;
    private int guiTop;

    private String targetUsername;
    private String requestedProfileName;
    private ProfileTab currentTab;

    private volatile boolean loading = true;
    private volatile String errorMessage = null;
    private volatile ProfileBundle bundle = null;
    private volatile SkyBlockProfile selectedProfile = null;

    private boolean dropdownOpen = false;
    private EditBox searchBox;

    private final Map<ProfileTab, GuiProfileViewerPage> pages = new EnumMap<>(ProfileTab.class);
    private final TooltipScrollState tooltipScroll = new TooltipScrollState();
    private List<Component> pendingTooltip = null;
    private String pendingTooltipKey = "";
    private long lastRefreshMs = 0L;

    public GuiProfileViewer(String username, String profileName, ProfileTab initialTab) {
        super(Component.literal("NEU Profile Viewer"));
        this.targetUsername = (username == null || username.isBlank())
                ? Minecraft.getInstance().getUser().getName()
                : username.trim();
        this.requestedProfileName = profileName;
        this.currentTab = initialTab != null ? initialTab : ProfileTab.BASIC;

        for (ProfileTab tab : ProfileTab.values()) {
            pages.put(tab, tab.createPage(this));
        }
        fetchPlayer(this.targetUsername, false);
    }

    @Override
    protected void init() {
        super.init();
        this.guiLeft = (this.width - SIZE_X) / 2;
        this.guiTop = (this.height - SIZE_Y) / 2;

        String prevValue = searchBox != null ? searchBox.getValue() : targetUsername;
        this.searchBox = new EditBox(
                this.font,
                guiLeft + SIZE_X - 100,
                guiTop + SIZE_Y + 4,
                100,
                18,
                Component.literal("Player Name")
        );
        this.searchBox.setMaxLength(16);
        this.searchBox.setValue(prevValue);
        this.addRenderableWidget(this.searchBox);
    }

    public void setTooltip(String key, List<Component> lines) {
        this.pendingTooltipKey = key != null ? key : "";
        this.pendingTooltip = lines;
    }

    public void switchTab(ProfileTab tab) {
        if (tab != null) {
            this.currentTab = tab;
        }
    }

    private void fetchPlayer(String username, boolean forceRefresh) {
        this.targetUsername = username.trim();
        this.loading = true;
        this.errorMessage = null;
        this.dropdownOpen = false;
        pages.values().forEach(GuiProfileViewerPage::resetCache);

        ProfileManager.loadProfile(this.targetUsername, forceRefresh).whenComplete((loaded, throwable) -> {
            Minecraft.getInstance().execute(() -> {
                if (throwable != null) {
                    Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
                    this.errorMessage = cause.getMessage() != null ? cause.getMessage() : "Failed to load profile.";
                    this.loading = false;
                    return;
                }
                this.bundle = loaded;
                this.selectedProfile = loaded.findProfile(this.requestedProfileName);
                this.requestedProfileName = null;
                this.loading = false;
                if (this.searchBox != null) {
                    this.searchBox.setValue(loaded.username());
                }
            });
        });
    }

    /**
     * Prevents double-blur crash in Minecraft 26.2 ("Can only blur once per frame").
     */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        g.fill(0, 0, this.width, this.height, 0xB0101010);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        this.pendingTooltip = null;
        this.pendingTooltipKey = "";

        // 1. Background dim (single pass, no double blur)
        this.extractBackground(g, mouseX, mouseY, a);

        // 2. Inactive top tabs (drawn behind main frame)
        renderTopTabs(g, mouseX, mouseY, false);

        // 3. Inactive right-side recent player tabs
        renderRecentPlayers(g, mouseX, mouseY, false);

        // 4. Main NEU 431x202 frame background
        PvDraw.blitFull(g, PvTextures.BG, guiLeft, guiTop, SIZE_X, SIZE_Y);

        // 5. Active top tab & active recent player tab (drawn overlapping border)
        renderTopTabs(g, mouseX, mouseY, true);
        renderRecentPlayers(g, mouseX, mouseY, true);

        // 6. Active page content (explicit LOADING / ERROR / NO_PROFILE / READY states)
        if (loading) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§eLoading profile for §b" + targetUsername + "§e..."),
                    guiLeft + SIZE_X / 2, guiTop + 92, 0xFFFFFFFF, true);
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§7Querying SkyCrypt API v2 (no Hypixel API key required)"),
                    guiLeft + SIZE_X / 2, guiTop + 106, 0xFFAAAAAA, true);
        } else if (errorMessage != null) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§cUnable to load profile"),
                    guiLeft + SIZE_X / 2, guiTop + 82, 0xFFFF5555, true);
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§7" + errorMessage),
                    guiLeft + SIZE_X / 2, guiTop + 98, 0xFFCCCCCC, true);
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§eClick §6Refresh §ebelow or type another player name."),
                    guiLeft + SIZE_X / 2, guiTop + 114, 0xFFFFFF55, true);
        } else if (bundle == null || selectedProfile == null) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§cNo SkyBlock profiles found for §f" + targetUsername),
                    guiLeft + SIZE_X / 2, guiTop + 96, 0xFFFF5555, true);
        } else {
            // Tab-specific NEU background overlay (431x202)
            PvDraw.blitFull(g, currentTab.backgroundTexture, guiLeft, guiTop, SIZE_X, SIZE_Y);
            try {
                pages.get(currentTab).render(g, font, bundle, selectedProfile, guiLeft, guiTop, mouseX, mouseY);
            } catch (Throwable pageError) {
                ErrorFallbackPage.renderCrash(g, font, currentTab, pageError, guiLeft, guiTop);
            }
        }

        // 7. Bottom bar: profile selector dropdown + Refresh button + search widget
        renderBottomControls(g, mouseX, mouseY);

        // 8. Widgets (search EditBox)
        if (searchBox != null) {
            searchBox.extractRenderState(g, mouseX, mouseY, a);
        }

        // 9. Dropdown list overlay (on top of widgets)
        if (dropdownOpen && bundle != null && !bundle.profiles().isEmpty()) {
            renderProfileDropdownList(g, mouseX, mouseY);
        }

        // 10. Scrollable Hypixel tooltip (always rendered last)
        tooltipScroll.updateHoverKey(pendingTooltipKey);
        if (pendingTooltip != null && !pendingTooltip.isEmpty()) {
            PvDraw.drawScrollableTooltip(g, font, pendingTooltip, mouseX, mouseY, this.width, this.height, tooltipScroll);
        }
    }

    private void renderTopTabs(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean activePass) {
        ProfileTab[] tabs = ProfileTab.values();
        for (int i = 0; i < tabs.length; i++) {
            ProfileTab tab = tabs[i];
            boolean pressed = tab == currentTab;
            if (pressed != activePass) continue;

            int x = guiLeft + i * 28;
            int y = guiTop - 28;
            int u = (pressed && i != 0) ? 28 : 0;
            int v = pressed ? 52 : 20;
            int h = pressed ? 32 : 31;

            PvDraw.blitRegion(g, PvTextures.ELEMENTS, x, y, u, v, 28, h, 256, 256);
            PvDraw.itemWithOverlay(g, font, tab.createIcon(), x + 6, y + 9, "");

            if (mouseX >= x && mouseX < x + 28 && mouseY >= y && mouseY < y + 28) {
                setTooltip("tab:" + tab.name(), List.of(LegacyTextParser.parse(tab.title)));
            }
        }
    }

    private void renderRecentPlayers(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean activePass) {
        List<String> recents = ProfileManager.getRecentPlayers();
        int maxSlots = Math.min(recents.size(), 6);
        for (int i = 0; i < maxSlots; i++) {
            String name = recents.get(i);
            boolean selected = name.equalsIgnoreCase(targetUsername);
            if (selected != activePass) continue;

            int x = guiLeft + SIZE_X;
            int y = guiTop + i * 28;
            int u = selected ? 196 : 226;
            int v = (i == 0) ? 144 : 172;

            PvDraw.blitRegion(g, PvTextures.ELEMENTS, x - 3, y, u, v, 30, 28, 256, 256);
            PvDraw.itemWithOverlay(g, font, new ItemStack(Items.PLAYER_HEAD), x + 3, y + 6, "");

            if (mouseX >= x && mouseX < x + 27 && mouseY >= y && mouseY < y + 28) {
                setTooltip("recent:" + name, List.of(
                        LegacyTextParser.parse("§b" + name),
                        LegacyTextParser.parse("§7Click to view profile")
                ));
            }
        }
    }

    private void renderBottomControls(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        // Profile selector button (guiLeft, guiTop + 205, 100x20)
        int dropX = guiLeft;
        int dropY = guiTop + SIZE_Y + 3;
        PvDraw.blitRegion(g, PvTextures.DROPDOWN, dropX, dropY, 0, 0, 100, 20, 200, 185);
        String profLabel = selectedProfile != null ? "§e" + selectedProfile.cuteName + " §7▼" : "§7Profile";
        PvDraw.centeredText(g, font, LegacyTextParser.parse(profLabel), dropX + 50, dropY + 6, 0xFFFFFFFF, true);

        // Game mode icon to the left of profile selector (ironman / bingo / stranded)
        if (selectedProfile != null && !"normal".equalsIgnoreCase(selectedProfile.gameMode)) {
            PvDraw.blitFull(g, PvTextures.gameModeIcon(selectedProfile.gameMode), guiLeft - 21, guiTop + SIZE_Y + 5, 16, 16);
        }

        // Refresh button (guiLeft + 106, guiTop + 205, 100x20)
        int refX = guiLeft + 106;
        int refY = guiTop + SIZE_Y + 3;
        PvDraw.blitRegion(g, PvTextures.DROPDOWN, refX, refY, 0, 0, 100, 20, 200, 185);
        String sourceTag = bundle != null ? " §8(" + bundle.sourceName() + ")" : "";
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§a⟳ Refresh"), refX + 50, refY + 6, 0xFFFFFFFF, true);
        if (mouseX >= refX && mouseX < refX + 100 && mouseY >= refY && mouseY < refY + 20) {
            setTooltip("btn:refresh", List.of(
                    LegacyTextParser.parse("§aForce Refresh Profile"),
                    LegacyTextParser.parse("§7Source:" + (sourceTag.isEmpty() ? " §fSkyCrypt v2" : sourceTag)),
                    LegacyTextParser.parse("§815s cooldown between refreshes")
            ));
        }

        // Search hint label next to EditBox
        PvDraw.text(g, font, LegacyTextParser.parse("§7Search (Enter):"), guiLeft + SIZE_X - 180, guiTop + SIZE_Y + 9, 0xFFAAAAAA, true);
    }

    private void renderProfileDropdownList(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        List<SkyBlockProfile> list = bundle.profiles();
        int optionH = 16;
        int dropX = guiLeft;
        int dropY = guiTop + SIZE_Y + 23;
        int totalH = list.size() * optionH + 4;

        g.fill(dropX, dropY, dropX + 100, dropY + totalH, 0xF0202020);
        g.fill(dropX, dropY, dropX + 100, dropY + 1, 0xFF555555);
        g.fill(dropX, dropY + totalH - 1, dropX + 100, dropY + totalH, 0xFF555555);

        for (int i = 0; i < list.size(); i++) {
            SkyBlockProfile p = list.get(i);
            int oy = dropY + 2 + i * optionH;
            boolean hov = mouseX >= dropX && mouseX < dropX + 100 && mouseY >= oy && mouseY < oy + optionH;
            if (hov) {
                g.fill(dropX + 1, oy, dropX + 99, oy + optionH, 0xFF3E3E4E);
            }
            String prefix = p == selectedProfile ? "§a● " : "§7○ ";
            PvDraw.text(g, font, LegacyTextParser.parse(prefix + "§f" + p.cuteName), dropX + 6, oy + 4, 0xFFFFFFFF, true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        int mx = (int) event.x();
        int my = (int) event.y();
        int button = event.button();

        // Handle profile dropdown selection first
        if (dropdownOpen && bundle != null) {
            List<SkyBlockProfile> list = bundle.profiles();
            int dropX = guiLeft;
            int dropY = guiTop + SIZE_Y + 23;
            int optionH = 16;
            for (int i = 0; i < list.size(); i++) {
                int oy = dropY + 2 + i * optionH;
                if (mx >= dropX && mx < dropX + 100 && my >= oy && my < oy + optionH) {
                    this.selectedProfile = list.get(i);
                    this.dropdownOpen = false;
                    pages.values().forEach(GuiProfileViewerPage::resetCache);
                    return true;
                }
            }
            this.dropdownOpen = false;
        }

        // Top tabs click
        ProfileTab[] tabs = ProfileTab.values();
        for (int i = 0; i < tabs.length; i++) {
            int tx = guiLeft + i * 28;
            int ty = guiTop - 28;
            if (mx >= tx && mx < tx + 28 && my >= ty && my < ty + 28) {
                this.currentTab = tabs[i];
                return true;
            }
        }

        // Right-side recent player tabs click
        List<String> recents = ProfileManager.getRecentPlayers();
        for (int i = 0; i < Math.min(recents.size(), 6); i++) {
            int rx = guiLeft + SIZE_X;
            int ry = guiTop + i * 28;
            if (mx >= rx && mx < rx + 27 && my >= ry && my < ry + 28) {
                fetchPlayer(recents.get(i), false);
                return true;
            }
        }

        // Profile dropdown toggle button
        int dropX = guiLeft;
        int dropY = guiTop + SIZE_Y + 3;
        if (mx >= dropX && mx < dropX + 100 && my >= dropY && my < dropY + 20 && bundle != null && !bundle.profiles().isEmpty()) {
            this.dropdownOpen = !this.dropdownOpen;
            return true;
        }

        // Refresh button
        int refX = guiLeft + 106;
        int refY = guiTop + SIZE_Y + 3;
        if (mx >= refX && mx < refX + 100 && my >= refY && my < refY + 20) {
            long now = System.currentTimeMillis();
            if (now - lastRefreshMs >= 15_000L || errorMessage != null) {
                lastRefreshMs = now;
                fetchPlayer(targetUsername, true);
            }
            return true;
        }

        // Delegate to active page
        if (!loading && errorMessage == null && bundle != null && selectedProfile != null) {
            if (pages.get(currentTab).mouseClicked(mx, my, button, guiLeft, guiTop)) {
                return true;
            }
        }

        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (pendingTooltip != null && tooltipScroll.consumeScroll(scrollY)) {
            return true;
        }
        if (!loading && errorMessage == null && bundle != null && selectedProfile != null) {
            if (pages.get(currentTab).mouseScrolled((int) mouseX, (int) mouseY, scrollY, guiLeft, guiTop)) {
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (searchBox != null && searchBox.isFocused()) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                String entered = searchBox.getValue().trim();
                if (!entered.isEmpty()) {
                    fetchPlayer(entered, false);
                }
                return true;
            }
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                searchBox.setFocused(false);
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
