package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.EditResultPayload;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import sun.misc.Unsafe;

/** Checks who may change a rule. */
public class EditPermissionTest {
    private static int operatorLevel;
    private static MinecraftServer server;
    private static ServerPlayer player;

    @TempDir
    Path folder;

    private ConfigRegistry registry;

    @BeforeAll
    static void standIns() throws ReflectiveOperationException {
        GameBoot.start();
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        server = (MinecraftServer) unsafe.allocateInstance(DedicatedServer.class);
        player = (ServerPlayer) unsafe.allocateInstance(playerWithChosenRights());
        UUID id = UUID.randomUUID();
        fill(Player.class, GameProfile.class, new GameProfile(id, "someone"));
        fill(Entity.class, UUID.class, id);
    }

    private static void fill(Class<?> owner, Class<?> type, Object value) throws ReflectiveOperationException {
        Field field = Arrays.stream(owner.getDeclaredFields())
            .filter(found -> found.getType() == type && !Modifier.isStatic(found.getModifiers())).findFirst().orElseThrow();
        field.setAccessible(true);
        field.set(player, value);
    }

    @BeforeEach
    void openRegistry() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void theDefaultLevelIsTheOneOfGamerule() {
        register("calm");

        assertEquals(List.of(false, false, true, true, true), whoEdits("calm"));
        assertEquals(List.of(false, false, true, true, true), whoEdits("unknown"));
    }

    @Test
    void aModThatAsksForMoreRefusesTheOperatorsUnderItsLevel() {
        register("calm");
        register("strict", 3);
        register("owner", 4);

        assertEquals(List.of(false, false, false, true, true), whoEdits("strict"));
        assertEquals(List.of(false, false, false, false, true), whoEdits("owner"));
        assertEquals(List.of(false, false, true, true, true), whoEdits("calm"));
    }

    @Test
    void anEditByPacketIsRefusedUnderTheLevelOfItsModOnly() {
        BoolOption strict = register("strict", 4);
        BoolOption calm = register("calm");
        operatorLevel = 2;

        EditResultPayload refused = edit("strict");
        EditResultPayload accepted = edit("calm");

        assertEquals(List.of("NOT_ALLOWED", "true"), List.of(refused.reason(), refused.currentText()));
        assertEquals(List.of("", "false"), List.of(accepted.reason(), accepted.currentText()));
        assertEquals(List.of(true, false), List.of(strict.get(), calm.get()));
    }

    @Test
    void anOperatorUnderEveryLevelGetsAnEmptyScreen() {
        register("strict", 3);
        operatorLevel = 2;

        assertEquals(new RulesSchemaPayload(false, List.of()),
            RuleEdits.schemaFor(server, player, registry, TestTexts.NONE));
    }

    @Test
    void aLevelOutOfBoundsOrSetTooLateIsRefused() {
        for (int level : new int[] {Integer.MIN_VALUE, -1, 0, 1, 5, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> new ModSettings("strict").rulesLevel(level));
        }
        register("calm");
        assertThrows(IllegalStateException.class, () -> registry.find("calm").orElseThrow().rulesLevel(3));
    }

    private BoolOption register(String modId) {
        BoolOption enabled = TestOptions.wrap(registry.define(modId)).rules("general").bool("enabled", true);
        registry.register(modId);
        return enabled;
    }

    private BoolOption register(String modId, int level) {
        BoolOption enabled = TestOptions.wrap(registry.define(modId)).rulesLevel(level).rules("general").bool("enabled", true);
        registry.register(modId);
        return enabled;
    }

    private List<Boolean> whoEdits(String modId) {
        return IntStream.rangeClosed(0, 4).mapToObj(level -> {
            operatorLevel = level;
            return EditPermission.canEdit(server, player, EditPermission.level(registry, modId));
        }).toList();
    }

    private EditResultPayload edit(String modId) {
        return RuleEdits.handle(server, player, new EditRulePayload(modId, "enabled", "false"), registry).orElseThrow();
    }

    public static boolean hasLevel(int level) {
        return operatorLevel >= level;
    }

    public static Object permissions() throws ReflectiveOperationException {
        String set = "net.minecraft.server.permissions.LevelBasedPermissionSet";
        Class<?> levels = Class.forName("net.minecraft.server.permissions.PermissionLevel");
        Object level = levels.getMethod("byId", int.class).invoke(null, operatorLevel);
        return Class.forName(set).getMethod("forLevel", levels).invoke(null, level);
    }

    private static Class<?> playerWithChosenRights() throws IllegalAccessException {
        String parent = Type.getInternalName(ServerPlayer.class);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, Type.getInternalName(EditPermissionTest.class) + "Player",
            null, parent, null);
        for (Method method : ServerPlayer.class.getMethods()) {
            if (method.getName().equals("permissions") || method.getName().equals("hasPermissions")) {
                answerWithChosenRights(writer, method);
            }
        }
        writer.visitEnd();
        return MethodHandles.lookup().defineClass(writer.toByteArray());
    }

    private static void answerWithChosenRights(ClassWriter writer, Method method) {
        Class<?> type = method.getReturnType();
        MethodVisitor code = writer.visitMethod(Opcodes.ACC_PUBLIC, method.getName(),
            Type.getMethodDescriptor(method), null, null);
        code.visitCode();
        String test = Type.getInternalName(EditPermissionTest.class);
        if (type == boolean.class) {
            code.visitVarInsn(Opcodes.ILOAD, 1);
            code.visitMethodInsn(Opcodes.INVOKESTATIC, test, "hasLevel", "(I)Z", false);
            code.visitInsn(Opcodes.IRETURN);
        } else {
            code.visitMethodInsn(Opcodes.INVOKESTATIC, test, "permissions", "()Ljava/lang/Object;", false);
            code.visitTypeInsn(Opcodes.CHECKCAST, Type.getInternalName(type));
            code.visitInsn(Opcodes.ARETURN);
        }
        code.visitMaxs(0, 0);
        code.visitEnd();
    }
}
