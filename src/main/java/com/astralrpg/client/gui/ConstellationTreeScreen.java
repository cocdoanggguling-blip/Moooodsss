package com.astralrpg.client.gui;

import com.astralrpg.Balance;
import com.astralrpg.capability.PlayerAstralData;
import com.astralrpg.capability.PlayerAstralProvider;
import com.astralrpg.client.input.AstralKeybinds;
import com.astralrpg.network.AstralNetwork;
import com.astralrpg.network.SkillActionPacket;
import com.astralrpg.skill.SkillConstellation;
import com.astralrpg.skill.SkillDefinition;
import com.astralrpg.skill.SkillRegistry;
import com.astralrpg.skill.SkillService;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class ConstellationTreeScreen extends Screen {
    private record NodePos(SkillDefinition def, int baseX, int baseY) {
    }

    private final long openedAtMs;
    private boolean closing = false;
    private long closeStartedAtMs = 0L;

    private float panX = 0.0f;
    private float panY = 0.0f;
    private float zoom = 1.0f;

    private boolean panning = false;
    private double lastMouseX;
    private double lastMouseY;

    private String selectedSkillId = "naga_1";
    private String draggingActiveSkillId = null;
    private int draggingFromSlot = -1;
    private double dragCurrentX;
    private double dragCurrentY;

    private final List<NodePos> nodePositions = new ArrayList<>();
    private AstralButton zoomInBtn;
    private AstralButton zoomOutBtn;
    private AstralButton unlockOrUpgradeBtn;
    private AstralButton closeBtn;

    public ConstellationTreeScreen() {
        super(Component.translatable("screen.astralrpg.constellation_tree"));
        this.openedAtMs = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        rebuildNodePositions();

        int rightPanelX = Math.max(16, this.width - 176);
        int panelY = 44;

        zoomInBtn = new AstralButton(
            rightPanelX,
            panelY + 148,
            24,
            22,
            Component.literal("+"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> zoom = Mth.clamp(zoom + 0.15f, 0.75f, 1.45f)
        );

        zoomOutBtn = new AstralButton(
            rightPanelX + 30,
            panelY + 148,
            24,
            22,
            Component.literal("-"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> zoom = Mth.clamp(zoom - 0.15f, 0.75f, 1.45f)
        );

        unlockOrUpgradeBtn = new AstralButton(
            rightPanelX,
            panelY + 116,
            154,
            22,
            Component.translatable("ui.astralrpg.skill.unlock"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> {
                if (selectedSkillId != null && !selectedSkillId.isEmpty()) {
                    AstralNetwork.sendToServer(new SkillActionPacket(
                        SkillActionPacket.ActionType.UNLOCK_OR_UPGRADE,
                        selectedSkillId,
                        -1
                    ));
                }
            }
        );

        closeBtn = new AstralButton(
            this.width - 78,
            14,
            64,
            20,
            Component.translatable("ui.astralrpg.close"),
            AstralThemeRenderer.GOLD_ACCENT,
            () -> {
                closing = true;
                closeStartedAtMs = System.currentTimeMillis();
            }
        );
    }

    private void rebuildNodePositions() {
        nodePositions.clear();
        int areaCenterX = Math.max(120, (this.width - 170) / 2);
        int topY = 62;
        int tierStep = Math.max(26, Math.min(34, (this.height - 140) / 5));

        int colNaga = areaCenterX - 74;
        int colSerigala = areaCenterX;
        int colPaus = areaCenterX + 74;

        for (SkillDefinition def : SkillRegistry.all()) {
            int colX = switch (def.constellation()) {
                case NAGA -> colNaga;
                case SERIGALA -> colSerigala;
                case PAUS -> colPaus;
            };
            int rowY = topY + (def.tier() - 1) * tierStep;
            nodePositions.add(new NodePos(def, colX, rowY));
        }
    }

    private int screenX(int baseX) {
        return Math.round((baseX - this.width / 2.0f) * zoom + this.width / 2.0f + panX);
    }

    private int screenY(int baseY) {
        return Math.round((baseY - this.height / 2.0f) * zoom + this.height / 2.0f + panY);
    }

    private int getSlotBoxX(int slotIdx) {
        int totalW = Balance.ACTIVE_SKILL_SLOTS * 36 + (Balance.ACTIVE_SKILL_SLOTS - 1) * 10;
        int startX = Math.max(16, ((this.width - 170) - totalW) / 2);
        return startX + slotIdx * 46;
    }

    private int getSlotBoxY() {
        return this.height - 38;
    }

    @Override
    public void tick() {
        if (closing && System.currentTimeMillis() - closeStartedAtMs >= AstralThemeRenderer.TRANSITION_MS) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || AstralKeybinds.RADIAL_MENU.matches(keyCode, scanCode)) {
            closing = true;
            closeStartedAtMs = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        if (closeBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (zoomInBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (zoomOutBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (unlockOrUpgradeBtn.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        PlayerAstralData data = getPlayerData();
        int slotY = getSlotBoxY();
        for (int s = 0; s < Balance.ACTIVE_SKILL_SLOTS; s++) {
            int sx = getSlotBoxX(s);
            if (mouseX >= sx && mouseX <= sx + 36 && mouseY >= slotY && mouseY <= slotY + 26) {
                String equipped = data != null ? data.getEquippedSkills()[s] : "";
                if (equipped != null && !equipped.isEmpty()) {
                    draggingActiveSkillId = equipped;
                    draggingFromSlot = s;
                    dragCurrentX = mouseX;
                    dragCurrentY = mouseY;
                    return true;
                }
            }
        }

        for (NodePos np : nodePositions) {
            int nx = screenX(np.baseX());
            int ny = screenY(np.baseY());
            if (Math.abs(mouseX - nx) <= 12 && Math.abs(mouseY - ny) <= 12) {
                selectedSkillId = np.def().id();
                int rank = data != null ? SkillService.getRank(data, np.def().id()) : 0;
                if (np.def().active() && rank >= 1) {
                    draggingActiveSkillId = np.def().id();
                    draggingFromSlot = -1;
                    dragCurrentX = mouseX;
                    dragCurrentY = mouseY;
                }
                return true;
            }
        }

        panning = true;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button != 0) {
            return false;
        }
        if (draggingActiveSkillId != null) {
            dragCurrentX = mouseX;
            dragCurrentY = mouseY;
            return true;
        }
        if (panning) {
            panX = Mth.clamp(panX + (float) (mouseX - lastMouseX), -120.0f, 120.0f);
            panY = Mth.clamp(panY + (float) (mouseY - lastMouseY), -90.0f, 90.0f);
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        panning = false;

        if (closeBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (zoomInBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (zoomOutBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        if (unlockOrUpgradeBtn.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }

        if (draggingActiveSkillId != null) {
            int slotY = getSlotBoxY();
            int targetSlot = -1;
            for (int s = 0; s < Balance.ACTIVE_SKILL_SLOTS; s++) {
                int sx = getSlotBoxX(s);
                if (mouseX >= sx - 2 && mouseX <= sx + 38 && mouseY >= slotY - 2 && mouseY <= slotY + 28) {
                    targetSlot = s;
                    break;
                }
            }

            if (targetSlot >= 0) {
                AstralNetwork.sendToServer(new SkillActionPacket(
                    SkillActionPacket.ActionType.EQUIP_SLOT,
                    draggingActiveSkillId,
                    targetSlot
                ));
            } else if (draggingFromSlot >= 0) {
                AstralNetwork.sendToServer(new SkillActionPacket(
                    SkillActionPacket.ActionType.EQUIP_SLOT,
                    "",
                    draggingFromSlot
                ));
            }

            draggingActiveSkillId = null;
            draggingFromSlot = -1;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return false;
    }

    private PlayerAstralData getPlayerData() {
        if (this.minecraft != null && this.minecraft.player != null) {
            return this.minecraft.player.getCapability(PlayerAstralProvider.PLAYER_ASTRAL_DATA).orElse(null);
        }
        return null;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        float t = closing
            ? 1.0f - AstralThemeRenderer.easeOutCubic((now - closeStartedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS)
            : AstralThemeRenderer.easeOutCubic((now - openedAtMs) / (float) AstralThemeRenderer.TRANSITION_MS);

        AstralThemeRenderer.renderNightSkyParallax(graphics, this.width, this.height, now - openedAtMs, panX * 0.25f, panY * 0.25f);
        rebuildNodePositions();

        PlayerAstralData data = getPlayerData();
        int skillPts = data != null ? data.getSkillPoints() : 0;

        graphics.pose().pushPose();
        float scale = 0.94f + (0.06f * t);
        graphics.pose().translate(this.width / 2.0f, this.height / 2.0f, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.pose().translate(-this.width / 2.0f, -this.height / 2.0f, 0.0f);

        graphics.drawString(this.font, this.title, 18, 16, AstralThemeRenderer.GOLD_ACCENT, false);
        graphics.drawString(
            this.font,
            Component.translatable("ui.astralrpg.skill.points", skillPts),
            18,
            30,
            AstralThemeRenderer.TEXT_PRIMARY,
            false
        );

        for (NodePos np : nodePositions) {
            if (np.def().prerequisiteId() != null) {
                NodePos prereq = findNode(np.def().prerequisiteId());
                if (prereq != null) {
                    int x0 = screenX(prereq.baseX());
                    int y0 = screenY(prereq.baseY());
                    int x1 = screenX(np.baseX());
                    int y1 = screenY(np.baseY());
                    int rank = data != null ? SkillService.getRank(data, np.def().id()) : 0;
                    int lineCol = rank > 0 ? (np.def().constellation().getColorRgb() | 0xFF000000) : 0x557C8AA8;
                    AstralThemeRenderer.drawLine(graphics, x0, y0, x1, y1, lineCol);
                }
            }
        }

        float pulse = 0.5f + 0.5f * (float) Math.sin((now - openedAtMs) / 220.0);
        for (NodePos np : nodePositions) {
            int nx = screenX(np.baseX());
            int ny = screenY(np.baseY());
            int rank = data != null ? SkillService.getRank(data, np.def().id()) : 0;
            boolean prereqMet = np.def().prerequisiteId() == null || (data != null && SkillService.getRank(data, np.def().prerequisiteId()) >= 1);
            boolean available = rank == 0 && prereqMet && skillPts > 0;

            int starCol;
            if (rank > 0) {
                starCol = np.def().constellation().getColorRgb() | 0xFF000000;
            } else if (available) {
                starCol = pulse > 0.5f ? AstralThemeRenderer.GOLD_ACCENT : (np.def().constellation().getColorRgb() | 0xCC000000);
            } else {
                starCol = 0x556E7A99;
            }

            graphics.fill(nx - 6, ny - 6, nx + 7, ny + 7, starCol);
            if (np.def().id().equals(selectedSkillId)) {
                graphics.hLine(nx - 9, nx + 9, ny - 9, AstralThemeRenderer.GOLD_ACCENT);
                graphics.hLine(nx - 9, nx + 9, ny + 9, AstralThemeRenderer.GOLD_ACCENT);
                graphics.vLine(nx - 9, ny - 9, ny + 9, AstralThemeRenderer.GOLD_ACCENT);
                graphics.vLine(nx + 9, ny - 9, ny + 9, AstralThemeRenderer.GOLD_ACCENT);
            }
            if (rank > 0) {
                graphics.drawString(this.font, String.valueOf(rank), nx + 8, ny - 4, AstralThemeRenderer.TEXT_PRIMARY, false);
            }
        }

        String[] keyLabels = {"Z", "X", "C"};
        String[] slots = data != null ? data.getEquippedSkills() : new String[Balance.ACTIVE_SKILL_SLOTS];
        int slotY = getSlotBoxY();
        for (int s = 0; s < Balance.ACTIVE_SKILL_SLOTS; s++) {
            int sx = getSlotBoxX(s);
            AstralThemeRenderer.drawPanel(graphics, sx, slotY, 36, 26, AstralThemeRenderer.GOLD_ACCENT);
            String eqId = s < slots.length ? slots[s] : "";
            String label = (eqId != null && !eqId.isEmpty()) ? eqId.substring(0, 1).toUpperCase() : keyLabels[s];
            graphics.drawString(this.font, label, sx + 14, slotY + 9, AstralThemeRenderer.TEXT_PRIMARY, false);
        }

        int panelX = Math.max(16, this.width - 176);
        int panelY = 44;
        AstralThemeRenderer.drawPanel(graphics, panelX, panelY, 158, 174, AstralThemeRenderer.PANEL_BORDER);

        SkillDefinition sel = SkillRegistry.byId(selectedSkillId);
        if (sel != null) {
            int curRank = data != null ? SkillService.getRank(data, sel.id()) : 0;
            boolean prereqOk = sel.prerequisiteId() == null || (data != null && SkillService.getRank(data, sel.prerequisiteId()) >= 1);
            boolean canAct = curRank < Balance.MAX_SKILL_RANK && prereqOk && skillPts > 0;

            graphics.drawString(this.font, Component.translatable("skill.astralrpg." + sel.id()), panelX + 8, panelY + 8, AstralThemeRenderer.GOLD_ACCENT, false);
            graphics.drawString(this.font, Component.translatable("ui.astralrpg.skill.rank", curRank, Balance.MAX_SKILL_RANK), panelX + 8, panelY + 22, AstralThemeRenderer.TEXT_PRIMARY, false);
            if (sel.active()) {
                int cdSec = curRank > 0 && curRank < sel.cooldownSeconds().length ? sel.cooldownSeconds()[curRank] : sel.cooldownSeconds()[1];
                graphics.drawString(this.font, Component.literal("Mana: " + (int) sel.manaCost() + " | CD: " + cdSec + "s"), panelX + 8, panelY + 36, AstralThemeRenderer.TEXT_MUTED, false);
            } else {
                graphics.drawString(this.font, Component.translatable("ui.astralrpg.skill.passive"), panelX + 8, panelY + 36, AstralThemeRenderer.TEXT_MUTED, false);
            }
            graphics.drawString(
                this.font,
                Component.translatable(prereqOk ? "ui.astralrpg.skill.req_ok" : "ui.astralrpg.skill.req_locked"),
                panelX + 8,
                panelY + 50,
                prereqOk ? AstralThemeRenderer.PAUS_COLOR : AstralThemeRenderer.NAGA_COLOR,
                false
            );

            unlockOrUpgradeBtn.setBounds(panelX + 4, panelY + 116, 150, 22);
            unlockOrUpgradeBtn.setLabel(Component.translatable(curRank == 0 ? "ui.astralrpg.skill.unlock" : "ui.astralrpg.skill.upgrade"));
            unlockOrUpgradeBtn.setEnabled(canAct);
            unlockOrUpgradeBtn.render(graphics, this.font, mouseX, mouseY);
        }

        zoomInBtn.setBounds(panelX + 4, panelY + 148, 26, 20);
        zoomOutBtn.setBounds(panelX + 34, panelY + 148, 26, 20);
        zoomInBtn.render(graphics, this.font, mouseX, mouseY);
        zoomOutBtn.render(graphics, this.font, mouseX, mouseY);

        closeBtn.setBounds(this.width - 78, 14, 64, 20);
        closeBtn.render(graphics, this.font, mouseX, mouseY);

        if (draggingActiveSkillId != null) {
            int dx = (int) Math.round(dragCurrentX);
            int dy = (int) Math.round(dragCurrentY);
            graphics.fill(dx - 10, dy - 10, dx + 10, dy + 10, 0xEEFFD36E);
            graphics.drawString(this.font, draggingActiveSkillId.substring(0, 1).toUpperCase(), dx - 3, dy - 4, 0xFF0B0E1A, false);
        }

        graphics.pose().popPose();
    }

    private NodePos findNode(String id) {
        for (NodePos np : nodePositions) {
            if (np.def().id().equals(id)) {
                return np;
            }
        }
        return null;
    }
}
