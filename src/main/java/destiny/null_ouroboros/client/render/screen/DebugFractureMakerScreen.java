package destiny.null_ouroboros.client.render.screen;

import com.google.common.collect.ImmutableList;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.block.block_entity.DebugFractureMakerBlockEntity;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.network.ServerBoundFractureCreatePacket;
import destiny.null_ouroboros.server.network.ServerBoundFractureMakerHeightmappingPacket;
import destiny.null_ouroboros.server.network.ServerBoundFractureMakerSetPacket;
import destiny.null_ouroboros.server.network.ServerBoundFractureRemovePacket;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.registry.BlockRegistry;
import destiny.null_ouroboros.server.util.ColorConventions;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

@OnlyIn(Dist.CLIENT)
public class DebugFractureMakerScreen extends Screen {
    private final ImmutableList<DebugFractureMakerBlockEntity.MakerMode> ALL_MODES = ImmutableList.copyOf(DebugFractureMakerBlockEntity.MakerMode.values());

    private final BlockPos makerPosition;
    private final Direction facing;
    private DebugFractureMakerBlockEntity.MakerMode makerMode;
    private final BlockPos relativePosition;
    private final ResourceKey<Level> destinationLevel;
    private final BlockPos destinationPosition;

    private Button saveButton;
    private Button cancelButton;
    private CycleButton<DebugFractureMakerBlockEntity.MakerMode> modeButton;
    private Button centerDestinationPositionButton;
    private Button heightmappingButton;
    private Button createButton;
    private Button removeButton;
    private Button detectFractureButton;

    private EditBox relativePosXEdit;
    private EditBox relativePosYEdit;
    private EditBox relativePosZEdit;
    private EditBox destinationPosXEdit;
    private EditBox destinationPosYEdit;
    private EditBox destinationPosZEdit;
    private EditBox destinationLevelModIdEdit;
    private EditBox destinationLevelDimensionEdit;

    public DebugFractureMakerScreen(DebugFractureMakerBlockEntity fractureMaker) {
        super(Component.translatable(BlockRegistry.DEBUG_FRACTURE_MAKER.get().getDescriptionId()));
        this.makerPosition = fractureMaker.getBlockPos();
        this.facing = fractureMaker.getBlockState().getValue(FACING);
        this.makerMode = fractureMaker.makerMode;
        this.relativePosition = fractureMaker.relativePosition;
        this.destinationLevel = fractureMaker.destinationLevel;
        this.destinationPosition = fractureMaker.destinationPosition;
    }

    @Override
    protected void init() {
        //Save button
        this.saveButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save"),
                (button) -> this.saveData()).bounds(this.width / 2 - 4 - 150, 330, 150, 20).build());

        //Cancel button
        this.cancelButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.cancel"),
                (button) -> this.cancelEdit()).bounds(this.width / 2 + 4, 330, 150, 20).build());

        //Mode cycle button
        this.modeButton = this.addRenderableWidget(CycleButton.<DebugFractureMakerBlockEntity.MakerMode>builder((object) ->
                        Component.translatable("screen.null_ouroboros.debug_fracture_maker.mode." + object.getSerializedName())).withValues(ALL_MODES, ALL_MODES).displayOnlyValue()
                .withInitialValue(makerMode).create(this.width / 2 + 4 + 100, 305, 50, 20,
                        Component.translatable("screen.null_ouroboros.debug_fracture_maker.mode"), (cycleButton, makerMode) -> switchMode()));

        //Center destination position button
        this.centerDestinationPositionButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.center_destination_position"),
                (button) -> this.resetDestinationPosition()).bounds(this.width / 2 + 4 + 100, 200, 50, 20).build());

        //Heightmapping button
        this.heightmappingButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.heightmap"),
                (button) -> this.heightmapDestinationPosition()).bounds(this.width / 2 - 4 - 150, 240, 60, 20).build());

        //Create button
        this.createButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create"),
                (button) -> this.createFracture()).bounds(this.width / 2 - 4 - 150, 305, 50, 20).build());

        //Remove button
        this.removeButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.remove"),
                (button) -> this.removeFracture()).bounds(this.width / 2 - 4 - 150, 305, 50, 20).build());

        //Detect fracture button
        this.detectFractureButton = this.addRenderableWidget(Button.builder(Component.translatable("screen.null_ouroboros.debug_fracture_maker.detect_fracture.detect"),
                (button) -> this.detectFractureNearby()).bounds(this.width / 2 - 4 - 150, 160, 50, 20).build());

        //Relative position X
        this.relativePosXEdit = new EditBox(this.font, this.width / 2 - 40 - 80 - 33, 120, 80, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position.x"));
        this.relativePosXEdit.setMaxLength(15);
        this.relativePosXEdit.setValue(Integer.toString(relativePosition.getX()));
        this.relativePosXEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position.x"));
        this.addWidget(this.relativePosXEdit);

        //Relative position Y
        this.relativePosYEdit = new EditBox(this.font, this.width / 2 - 40 - 33, 120, 80, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position.y"));
        this.relativePosYEdit.setMaxLength(15);
        this.relativePosYEdit.setValue(Integer.toString(relativePosition.getY()));
        this.relativePosYEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position.y"));
        this.addWidget(this.relativePosYEdit);

        //Relative position Z
        this.relativePosZEdit = new EditBox(this.font, this.width / 2 + 7, 120, 80, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position.z"));
        this.relativePosZEdit.setMaxLength(15);
        this.relativePosZEdit.setValue(Integer.toString(relativePosition.getZ()));
        this.relativePosZEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position.z"));
        this.addWidget(this.relativePosZEdit);

        //Destination level mod id
        this.destinationLevelModIdEdit = new EditBox(this.font, this.width / 2 - 153, 160, 140, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_level.modid"));
        this.destinationLevelModIdEdit.setValue(destinationLevel.location().getNamespace());
        this.destinationLevelModIdEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_level.modid"));
        this.addWidget(this.destinationLevelModIdEdit);

        //Destination level dimension
        this.destinationLevelDimensionEdit = new EditBox(this.font, this.width / 2 - 3, 160, 140, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_level.dimension"));
        this.destinationLevelDimensionEdit.setValue(destinationLevel.location().getPath());
        this.destinationLevelDimensionEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_level.dimension"));
        this.addWidget(this.destinationLevelDimensionEdit);

        //Destination position X
        this.destinationPosXEdit = new EditBox(this.font, this.width / 2 - 40 - 80 - 33, 200, 80, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position.x"));
        this.destinationPosXEdit.setMaxLength(15);
        this.destinationPosXEdit.setValue(Integer.toString(destinationPosition.getX()));
        this.destinationPosXEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position.x"));
        this.addWidget(this.destinationPosXEdit);

        //Destination position Y
        this.destinationPosYEdit = new EditBox(this.font, this.width / 2 - 40 - 33, 200, 80, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position.y"));
        this.destinationPosYEdit.setMaxLength(15);
        this.destinationPosYEdit.setValue(Integer.toString(destinationPosition.getY()));
        this.destinationPosYEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position.y"));
        this.addWidget(this.destinationPosYEdit);

        //Destination position Z
        this.destinationPosZEdit = new EditBox(this.font, this.width / 2 + 7, 200, 80, 20,
                Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position.z"));
        this.destinationPosZEdit.setMaxLength(15);
        this.destinationPosZEdit.setValue(Integer.toString(destinationPosition.getZ()));
        this.destinationPosZEdit.setHint(Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position.z"));
        this.addWidget(this.destinationPosZEdit);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        this.cancelButton.render(guiGraphics, mouseX, mouseY, partialTick);
        this.saveButton.render(guiGraphics, mouseX, mouseY, partialTick);
        this.modeButton.render(guiGraphics, mouseX, mouseY, partialTick);

        //Mode label
        guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.mode"),
                this.width / 2 + 130, 295, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

        //Relative position label
        guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.relative_position"),
                this.width / 2 - 153, 110, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

        this.relativePosXEdit.render(guiGraphics, mouseX, mouseY, partialTick);
        this.relativePosYEdit.render(guiGraphics, mouseX, mouseY, partialTick);
        this.relativePosZEdit.render(guiGraphics, mouseX, mouseY, partialTick);

        if (makerMode == DebugFractureMakerBlockEntity.MakerMode.CREATE) {
            if (this.removeButton.active) {
                this.removeButton.active = false;
            }
            if (!this.createButton.active) {
                this.createButton.active = true;
            }

            this.heightmappingButton.render(guiGraphics, mouseX, mouseY, partialTick);
            this.createButton.render(guiGraphics, mouseX, mouseY, partialTick);
            this.centerDestinationPositionButton.render(guiGraphics, mouseX, mouseY, partialTick);

            //Create label
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.full"),
                    this.width / 2 - 153, 295, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

            //Destination level label
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_level"),
                    this.width / 2 - 153, 150, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

            //Destination level separator
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_level.separator"),
                    this.width / 2 - 9, 165, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

            //Destination position label
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.destination_position"),
                    this.width / 2 - 153, 190, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

            //Heightmapping label
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping"),
                    this.width / 2 - 153, 230, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

            this.destinationPosXEdit.render(guiGraphics, mouseX, mouseY, partialTick);
            this.destinationPosYEdit.render(guiGraphics, mouseX, mouseY, partialTick);
            this.destinationPosZEdit.render(guiGraphics, mouseX, mouseY, partialTick);
            this.destinationLevelModIdEdit.render(guiGraphics, mouseX, mouseY, partialTick);
            this.destinationLevelDimensionEdit.render(guiGraphics, mouseX, mouseY, partialTick);
        } else if (makerMode == DebugFractureMakerBlockEntity.MakerMode.REMOVE) {
            if (!this.removeButton.active) {
                this.removeButton.active = true;
            }
            if (this.createButton.active) {
                this.createButton.active = false;
            }

            this.removeButton.render(guiGraphics, mouseX, mouseY, partialTick);

            this.detectFractureButton.render(guiGraphics, mouseX, mouseY, partialTick);

            //Remove label
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.remove.full"),
                    this.width / 2 - 153, 295, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));

            //Detect fracture label
            guiGraphics.drawString(this.font, Component.translatable("screen.null_ouroboros.debug_fracture_maker.detect_fracture"),
                    this.width / 2 - 153, 150, ColorConventions.packARGB(1f, 0.75f, 0.75f, 0.75f));
        }
    }

    private void saveData() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        String relativePosXString = this.relativePosXEdit.getValue();
        int relativeX;
        try {
            relativeX = Integer.parseInt(relativePosXString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.relative_position_x"), false);
            relativeX = this.relativePosition.getX();
        }

        String relativePosYString = this.relativePosYEdit.getValue();
        int relativeY;
        try {
            relativeY = Integer.parseInt(relativePosYString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.relative_position_y"), false);
            relativeY = this.relativePosition.getY();
        }

        String relativePosZString = this.relativePosZEdit.getValue();
        int relativeZ;
        try {
            relativeZ = Integer.parseInt(relativePosZString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.relative_position_z"), false);
            relativeZ = this.relativePosition.getZ();
        }

        BlockPos relativePosition = new BlockPos(Math.clamp(relativeX, -16, 16), Math.clamp(relativeY, -16, 16), Math.clamp(relativeZ, -16, 16));

        String destinationLevelModid = this.destinationLevelModIdEdit.getValue();
        String destinationLevelDimension = this.destinationLevelDimensionEdit.getValue();
        String destinationLevelMerged = destinationLevelModid + ":" + destinationLevelDimension;
        ResourceKey<Level> destinationLevel = ModUtil.levelKeyFromString(destinationLevelMerged);

        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener == null) return;

        if (!listener.levels().contains(destinationLevel)) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.destination_level"), false);
            destinationLevel = this.destinationLevel;
        }

        String destinationPositionXString = this.destinationPosXEdit.getValue();
        int destinationX;
        try {
            destinationX = Integer.parseInt(destinationPositionXString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.destination_position_x"), false);
            destinationX = this.destinationPosition.getX();
        }

        String destinationPositionYString = this.destinationPosYEdit.getValue();
        int destinationY;
        try {
            destinationY = Integer.parseInt(destinationPositionYString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.destination_position_y"), false);
            destinationY = this.destinationPosition.getY();
        }

        String destinationPositionZString = this.destinationPosZEdit.getValue();
        int destinationZ;
        try {
            destinationZ = Integer.parseInt(destinationPositionZString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.save.malformed.destination_position_z"), false);
            destinationZ = this.destinationPosition.getZ();
        }

        BlockPos destinationPosition = new BlockPos(destinationX, destinationY, destinationZ);

        PacketDistributor.sendToServer(new ServerBoundFractureMakerSetPacket(makerPosition, makerMode.toString(), relativePosition, destinationLevel, destinationPosition));

        minecraft.setScreen(null);
    }

    private void cancelEdit() {
        this.minecraft.setScreen(null);
    }

    private void switchMode() {
        this.makerMode = makerMode == DebugFractureMakerBlockEntity.MakerMode.CREATE ? DebugFractureMakerBlockEntity.MakerMode.REMOVE
                : DebugFractureMakerBlockEntity.MakerMode.CREATE;
    }

    private void resetDestinationPosition() {
        this.destinationPosXEdit.setValue(Integer.toString(destinationPosition.getX()));
        this.destinationPosYEdit.setValue(Integer.toString(destinationPosition.getY()));
        this.destinationPosZEdit.setValue(Integer.toString(destinationPosition.getZ()));
    }

    private void heightmapDestinationPosition() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        String destinationLevelModid = this.destinationLevelModIdEdit.getValue();
        String destinationLevelDimension = this.destinationLevelDimensionEdit.getValue();
        String destinationLevelMerged = destinationLevelModid + ":" + destinationLevelDimension;
        ResourceKey<Level> destinationLevel = ModUtil.levelKeyFromString(destinationLevelMerged);

        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener == null) return;

        if (!listener.levels().contains(destinationLevel)) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.malformed.destination_level"), false);
            minecraft.setScreen(null);
            return;
        }

        String destinationPositionXString = this.destinationPosXEdit.getValue();
        int destinationX;
        try {
            destinationX = Integer.parseInt(destinationPositionXString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.malformed.destination_position_x"), false);
            minecraft.setScreen(null);
            return;
        }

        String destinationPositionYString = this.destinationPosYEdit.getValue();
        int destinationY;
        try {
            destinationY = Integer.parseInt(destinationPositionYString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.malformed.destination_position_y"), false);
            minecraft.setScreen(null);
            return;
        }

        String destinationPositionZString = this.destinationPosZEdit.getValue();
        int destinationZ;
        try {
            destinationZ = Integer.parseInt(destinationPositionZString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.malformed.destination_position_z"), false);
            minecraft.setScreen(null);
            return;
        }

        BlockPos destinationPosition = new BlockPos(destinationX, destinationY, destinationZ);

        PacketDistributor.sendToServer(new ServerBoundFractureMakerHeightmappingPacket(Minecraft.getInstance().player.getStringUUID(), destinationPosition,
                destinationLevel));

        this.heightmappingButton.setMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.waiting"));
    }

    public void setHeightmappedPosition(BlockPos heightmappedPosition) {
        this.destinationPosXEdit.setValue(Integer.toString(heightmappedPosition.getX()));
        this.destinationPosYEdit.setValue(Integer.toString(heightmappedPosition.getY()));
        this.destinationPosZEdit.setValue(Integer.toString(heightmappedPosition.getZ()));

        this.heightmappingButton.setMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.heightmapping.heightmap"));
    }

    private void detectFractureNearby() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        if (minecraft == null || minecraft.level == null) return;

        CausalityFractureAttachment attachment = minecraft.level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        BlockPos fracturePos = null;

        for (int x = -16; x < 16; x++) {
            if (fracturePos != null) break;

            for (int y = -16; y < 16; y++) {
                if (fracturePos != null) break;

                for (int z = -16; z < 16; z++) {
                    BlockPos currentPos = makerPosition.offset(x, y, z);

                    if (attachment.causalityFractures.get(currentPos) != null) {
                        fracturePos = currentPos;
                        break;
                    }
                }
            }
        }

        if (fracturePos == null) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.detect_nearby_fracture.missing"), false);

            saveData();

            minecraft.setScreen(null);
            return;
        }

        BlockPos relativePos = new BlockPos(fracturePos.getX() - makerPosition.getX(),
                fracturePos.getY() - makerPosition.getY(), fracturePos.getZ() - makerPosition.getZ());

        this.relativePosXEdit.setValue(Integer.toString(relativePos.getX()));
        this.relativePosYEdit.setValue(Integer.toString(relativePos.getY()));
        this.relativePosZEdit.setValue(Integer.toString(relativePos.getZ()));
    }

    private void createFracture() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        if (minecraft == null || minecraft.level == null) return;

        String relativePosXString = this.relativePosXEdit.getValue();
        int relativeX;
        try {
            relativeX = Integer.parseInt(relativePosXString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.relative_position_x"), false);
            minecraft.setScreen(null);
            return;
        }

        String relativePosYString = this.relativePosYEdit.getValue();
        int relativeY;
        try {
            relativeY = Integer.parseInt(relativePosYString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.relative_position_y"), false);
            minecraft.setScreen(null);
            return;
        }

        String relativePosZString = this.relativePosZEdit.getValue();
        int relativeZ;
        try {
            relativeZ = Integer.parseInt(relativePosZString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.relative_position_z"), false);
            minecraft.setScreen(null);
            return;
        }

        BlockPos relativePosition = new BlockPos(Math.clamp(relativeX, -16, 16), Math.clamp(relativeY, -16, 16), Math.clamp(relativeZ, -16, 16));

        String destinationLevelModid = this.destinationLevelModIdEdit.getValue();
        String destinationLevelDimension = this.destinationLevelDimensionEdit.getValue();
        String destinationLevelMerged = destinationLevelModid + ":" + destinationLevelDimension;
        ResourceKey<Level> destinationLevel = ModUtil.levelKeyFromString(destinationLevelMerged);

        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener == null) return;

        if (!listener.levels().contains(destinationLevel)) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.destination_level"), false);
            minecraft.setScreen(null);
            return;
        }

        String destinationPositionXString = this.destinationPosXEdit.getValue();
        int destinationX;
        try {
            destinationX = Integer.parseInt(destinationPositionXString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.destination_position_x"), false);
            minecraft.setScreen(null);
            return;
        }

        String destinationPositionYString = this.destinationPosYEdit.getValue();
        int destinationY;
        try {
            destinationY = Integer.parseInt(destinationPositionYString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.destination_position_y"), false);
            minecraft.setScreen(null);
            return;
        }

        String destinationPositionZString = this.destinationPosZEdit.getValue();
        int destinationZ;
        try {
            destinationZ = Integer.parseInt(destinationPositionZString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.malformed.destination_position_z"), false);
            minecraft.setScreen(null);
            return;
        }

        BlockPos originPosition = getTruePosFromRelative(makerPosition, relativePosition);
        BlockPos destinationPosition = new BlockPos(destinationX, destinationY, destinationZ);

        CausalityFractureAttachment attachment = minecraft.level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        if (attachment.causalityFractures.get(originPosition) != null) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.create.occupied"), false);
            minecraft.setScreen(null);
            return;
        }

        PacketDistributor.sendToServer(new ServerBoundFractureCreatePacket(originPosition, minecraft.level.dimension(), destinationPosition, destinationLevel,
                facing.toYRot()));
        saveData();

        minecraft.setScreen(null);
    }

    private void removeFracture() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        if (minecraft == null || minecraft.level == null) return;

        String relativePosXString = this.relativePosXEdit.getValue();
        int relativeX;
        try {
            relativeX = Integer.parseInt(relativePosXString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.remove.malformed.relative_position_x"), false);
            minecraft.setScreen(null);
            return;
        }

        String relativePosYString = this.relativePosYEdit.getValue();
        int relativeY;
        try {
            relativeY = Integer.parseInt(relativePosYString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.remove.malformed.relative_position_y"), false);
            minecraft.setScreen(null);
            return;
        }

        String relativePosZString = this.relativePosZEdit.getValue();
        int relativeZ;
        try {
            relativeZ = Integer.parseInt(relativePosZString);
        } catch (NumberFormatException exception) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.remove.malformed.relative_position_z"), false);
            minecraft.setScreen(null);
            return;
        }

        BlockPos relativePosition = new BlockPos(Math.clamp(relativeX, -16, 16), Math.clamp(relativeY, -16, 16), Math.clamp(relativeZ, -16, 16));
        BlockPos originPosition = getTruePosFromRelative(makerPosition, relativePosition);

        CausalityFractureAttachment attachment = minecraft.level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        if (attachment.causalityFractures.get(originPosition) == null) {
            player.displayClientMessage(Component.translatable("screen.null_ouroboros.debug_fracture_maker.remove.missing"), false);
            minecraft.setScreen(null);
            return;
        }

        PacketDistributor.sendToServer(new ServerBoundFractureRemovePacket(originPosition, minecraft.level.dimension()));
        saveData();

        minecraft.setScreen(null);
    }

    private BlockPos getTruePosFromRelative(BlockPos originPos, BlockPos relativePos) {
        return new BlockPos(originPos.getX() + relativePos.getX(), originPos.getY() + relativePos.getY() ,originPos.getZ() + relativePos.getZ());
    }
}
